package com.gymflow.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gymflow.app.AppContainer
import com.gymflow.app.data.AppLanguage
import com.gymflow.app.data.AppSettings
import com.gymflow.app.data.ProfileEntity
import com.gymflow.app.data.ProgramDayEntity
import com.gymflow.app.data.ProgramEntity
import com.gymflow.app.data.ProgramExerciseEntity
import com.gymflow.app.data.WeightUnit
import com.gymflow.app.data.WorkoutEntity
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

data class HomeUiState(
    val profile: ProfileEntity? = null,
    val program: ProgramEntity? = null,
    val days: List<ProgramDayEntity> = emptyList(),
    val dayExercises: Map<Long, List<ProgramExerciseEntity>> = emptyMap(),
    val exerciseMap: Map<String, com.gymflow.app.data.ExerciseEntity> = emptyMap(),
    val todayDay: ProgramDayEntity? = null,
    val nextDay: ProgramDayEntity? = null,
    val activeWorkout: WorkoutEntity? = null,
    val weekWorkouts: List<WorkoutEntity> = emptyList(),
    val recent: List<WorkoutEntity> = emptyList(),
    val streak: Int = 0,
    val weekVolume: Double = 0.0,
    val unit: WeightUnit = WeightUnit.KG,
    val language: AppLanguage = AppLanguage.TR,
    val loading: Boolean = true
) {
    val weeklyTarget: Int get() = profile?.weeklyFrequency ?: 3
    val weeklyDone: Int get() = weekWorkouts.size
}

private data class HomeBase(
    val profile: ProfileEntity?,
    val program: ProgramEntity?,
    val workouts: List<WorkoutEntity>,
    val active: WorkoutEntity?,
    val settings: AppSettings
)

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModel(private val container: AppContainer) : ViewModel() {

    private val repo = container.repository
    private val _events = Channel<Long>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val daysFlow = repo.activeProgram.flatMapLatest { program ->
        if (program == null) flowOf(emptyList()) else repo.programDays(program.id)
    }

    private val dayExercisesFlow = daysFlow.flatMapLatest { days ->
        if (days.isEmpty()) {
            flowOf(emptyMap())
        } else {
            combine(days.map { day -> repo.dayExercises(day.id) }) { lists ->
                days.mapIndexed { index, day -> day.id to lists[index] }.toMap()
            }
        }
    }

    private val baseFlow = combine(
        repo.profile,
        repo.activeProgram,
        repo.completedWorkouts,
        repo.activeWorkoutFlow,
        repo.settings
    ) { profile, program, workouts, active, settings ->
        HomeBase(profile, program, workouts, active, settings)
    }

    val state: StateFlow<HomeUiState> = combine(baseFlow, daysFlow, dayExercisesFlow, repo.exercises) { base, days, exercises, library ->
        val weekStart = startOfWeek(System.currentTimeMillis())
        val weekWorkouts = base.workouts.filter { it.endTime >= weekStart }
        val today = todayWeekday()
        val ordered = days.sortedBy { it.orderIndex }
        val todayDay = ordered.firstOrNull { it.dayOfWeek == today }
        val nextDay = todayDay ?: nextDayFrom(ordered, today)
        HomeUiState(
            profile = base.profile,
            program = base.program,
            days = ordered,
            dayExercises = exercises,
            exerciseMap = library.associateBy { it.id },
            todayDay = todayDay,
            nextDay = nextDay,
            activeWorkout = base.active,
            weekWorkouts = weekWorkouts,
            recent = base.workouts.take(4),
            streak = computeStreak(base.workouts),
            weekVolume = weekWorkouts.sumOf { it.totalVolume },
            unit = base.settings.weightUnit,
            language = base.settings.language,
            loading = false
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    fun startToday() {
        val current = state.value
        val day = current.todayDay ?: current.nextDay ?: return
        val program = current.program ?: return
        startDay(program, day)
    }

    fun startDay(program: ProgramEntity, day: ProgramDayEntity) {
        viewModelScope.launch {
            runCatching {
                container.awaitSeeded()
                val id = repo.createWorkoutFromDay(program, day, state.value.unit)
                if (id > 0) _events.send(id) else _error.value = "Bu gün için egzersiz yok / No exercises for this day"
            }.onFailure {
                _error.value = it.message ?: "Antrenman başlatılamadı / Could not start workout"
            }
        }
    }

    fun quickWorkout() {
        viewModelScope.launch {
            runCatching {
                container.awaitSeeded()
                val profile = repo.profileOnce() ?: ProfileEntity()
                val exercises = repo.allExercisesOnce()
                val id = repo.createQuickWorkout(profile, exercises, state.value.unit)
                if (id > 0) _events.send(id) else _error.value = "Egzersiz bulunamadı / No exercises found"
            }.onFailure {
                _error.value = it.message ?: "Antrenman başlatılamadı / Could not start workout"
            }
        }
    }

    fun clearError() {
        _error.value = null
    }
}

internal fun startOfWeek(time: Long): Long {
    val calendar = Calendar.getInstance().apply {
        timeInMillis = time
        firstDayOfWeek = Calendar.MONDAY
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
        // Calendar.MONDAY = 2, so shift to the Monday of this week.
        val diff = (get(Calendar.DAY_OF_WEEK) + 5) % 7
        add(Calendar.DAY_OF_YEAR, -diff)
    }
    return calendar.timeInMillis
}

internal fun todayWeekday(): Int {
    val day = Calendar.getInstance().get(Calendar.DAY_OF_WEEK)
    return ((day + 5) % 7) + 1
}

internal fun nextDayFrom(days: List<ProgramDayEntity>, today: Int): ProgramDayEntity? {
    if (days.isEmpty()) return null
    for (offset in 0..6) {
        val target = ((today - 1 + offset) % 7) + 1
        days.firstOrNull { it.dayOfWeek == target }?.let { return it }
    }
    return days.firstOrNull()
}

internal fun computeStreak(workouts: List<WorkoutEntity>): Int {
    if (workouts.isEmpty()) return 0
    val days = workouts.map { workout ->
        Calendar.getInstance().apply {
            timeInMillis = workout.endTime
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }.distinct().sortedDescending()

    val today = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
    val dayMillis = 24 * 60 * 60 * 1000L

    var streak = 0
    var cursor = if (days.first() == today) today else today - dayMillis
    if (days.first() != today && days.first() != cursor) return 0
    for (day in days) {
        if (day == cursor) {
            streak++
            cursor -= dayMillis
        } else if (day < cursor) {
            break
        }
    }
    return streak
}
