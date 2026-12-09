package com.gymflow.app.ui.viewmodel

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gymflow.app.AppContainer
import com.gymflow.app.data.Equipment
import com.gymflow.app.data.AppSettings
import com.gymflow.app.data.ExerciseEntity
import com.gymflow.app.data.HistorySet
import com.gymflow.app.data.SetEntity
import com.gymflow.app.data.WorkoutEntity
import com.gymflow.app.data.WorkoutExerciseEntity
import com.gymflow.app.data.toKilograms
import com.gymflow.app.timer.RestTimerService
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

data class WorkoutUiState(
    val workout: WorkoutEntity? = null,
    val items: List<WorkoutExerciseEntity> = emptyList(),
    val sets: Map<Long, List<SetEntity>> = emptyMap(),
    val previous: Map<String, HistorySet> = emptyMap(),
    val exercises: Map<String, ExerciseEntity> = emptyMap(),
    val settings: AppSettings = AppSettings(),
    val loading: Boolean = true
) {
    val totalSets: Int get() = sets.values.sumOf { it.size }
    val completedSets: Int get() = sets.values.sumOf { sets -> sets.count { it.isCompleted } }
    val progress: Float
        get() = if (totalSets == 0) 0f else completedSets.toFloat() / totalSets
    val volume: Double
        get() = sets.values.flatten().filter { it.isCompleted }
            .sumOf { it.unit.toKilograms(it.weight) * it.reps }
}

sealed interface WorkoutEvent {
    data class Finished(val workoutId: Long) : WorkoutEvent
    data object Discarded : WorkoutEvent
    data class Message(val text: String) : WorkoutEvent
}

private data class WorkoutDetails(
    val workout: WorkoutEntity?,
    val items: List<WorkoutExerciseEntity>,
    val sets: Map<Long, List<SetEntity>>
)

@OptIn(ExperimentalCoroutinesApi::class)
class WorkoutViewModel(
    private val app: Application,
    private val container: AppContainer
) : ViewModel() {

    private val repo = container.repository
    private val workoutId = MutableStateFlow(0L)
    private val _events = Channel<WorkoutEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private val details = workoutId.flatMapLatest { id ->
        if (id <= 0L) {
            flowOf(WorkoutDetails(null, emptyList(), emptyMap()))
        } else {
            repo.workout(id).flatMapLatest { workout ->
                if (workout == null) {
                    flowOf(WorkoutDetails(null, emptyList(), emptyMap()))
                } else {
                    repo.workoutExercises(id).flatMapLatest { items ->
                        if (items.isEmpty()) {
                            flowOf(WorkoutDetails(workout, items, emptyMap()))
                        } else {
                            combine(items.map { repo.sets(it.id) }) { arrays ->
                                WorkoutDetails(
                                    workout = workout,
                                    items = items,
                                    sets = items.mapIndexed { index, item -> item.id to arrays[index] }.toMap()
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    private val previous = repo.allHistory.map { history ->
        history.groupBy { it.exerciseId }.mapValues { (_, sets) ->
            sets.maxByOrNull { it.completedAt }!!
        }
    }

    val state: StateFlow<WorkoutUiState> = combine(details, repo.settings, previous, repo.exercises) { details, settings, previous, library ->
        WorkoutUiState(
            workout = details.workout,
            items = details.items,
            sets = details.sets,
            previous = previous,
            exercises = library.associateBy { it.id },
            settings = settings,
            loading = false
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), WorkoutUiState())

    init {
        viewModelScope.launch {
            val active = repo.activeWorkout()
            workoutId.value = active?.id ?: 0L
        }
    }

    /* ------------------------------------------------------------------ */
    /* Sets                                                                */
    /* ------------------------------------------------------------------ */

    fun toggleSet(
        item: WorkoutExerciseEntity,
        set: SetEntity,
        reps: Int? = null,
        weight: Double? = null
    ) {
        viewModelScope.launch {
            val displayUnit = state.value.settings.weightUnit
            val storedWeight = weight?.let { com.gymflow.app.ui.convertWeight(it, displayUnit, set.unit) }
            val base = set.copy(
                reps = reps ?: set.reps,
                weight = storedWeight ?: set.weight
            )
            val updated = if (base.isCompleted) {
                base.copy(isCompleted = false, completedAt = 0)
            } else {
                base.copy(
                    isCompleted = true,
                    completedAt = System.currentTimeMillis(),
                    restSeconds = item.restSeconds
                )
            }
            repo.updateSet(updated)
            if (updated.isCompleted) {
                if (state.value.settings.autoStartRest && item.restSeconds > 0) {
                    startRest(item.restSeconds)
                }
                val remaining = state.value.sets[item.id].orEmpty().count { !it.isCompleted }
                if (remaining == 0) {
                    repo.updateWorkoutExercise(item.copy(isCompleted = true))
                }
            }
        }
    }

    fun setReps(set: SetEntity, reps: Int) {
        viewModelScope.launch { repo.updateSet(set.copy(reps = reps.coerceIn(0, 500))) }
    }

    fun setWeight(set: SetEntity, weight: Double) {
        viewModelScope.launch { repo.updateSet(set.copy(weight = weight.coerceIn(0.0, 1000.0))) }
    }

    fun addSet(item: WorkoutExerciseEntity) {
        viewModelScope.launch {
            repo.addSet(item.id, state.value.settings.weightUnit)
        }
    }

    fun removeSet(set: SetEntity) {
        viewModelScope.launch { repo.removeSet(set.workoutExerciseId, set.id) }
    }

    fun toggleExerciseCompleted(item: WorkoutExerciseEntity) {
        viewModelScope.launch {
            repo.updateWorkoutExercise(item.copy(isCompleted = !item.isCompleted))
        }
    }

    fun move(item: WorkoutExerciseEntity, delta: Int) {
        viewModelScope.launch {
            repo.moveWorkoutExercise(item.workoutId, item.id, delta)
        }
    }

    fun remove(item: WorkoutExerciseEntity) {
        viewModelScope.launch {
            repo.removeWorkoutExercise(item)
            _events.send(WorkoutEvent.Message("Egzersiz çıkarıldı / Exercise removed"))
        }
    }

    fun addExercise(exercise: ExerciseEntity) {
        val id = state.value.workout?.id ?: return
        viewModelScope.launch {
            repo.addExerciseToWorkout(id, exercise, state.value.settings.weightUnit)
            _events.send(WorkoutEvent.Message("Egzersiz eklendi / Exercise added"))
        }
    }

    fun replaceExercise(item: WorkoutExerciseEntity, exercise: ExerciseEntity) {
        viewModelScope.launch {
            repo.replaceExercise(item.id, exercise, state.value.settings.weightUnit)
            _events.send(WorkoutEvent.Message("Egzersiz değiştirildi / Exercise replaced"))
        }
    }

    fun updateNotes(item: WorkoutExerciseEntity, notes: String) {
        viewModelScope.launch {
            repo.updateWorkoutExercise(item.copy(notes = notes.take(300)))
        }
    }

    fun setPainFlag(item: WorkoutExerciseEntity, stopped: Boolean) {
        viewModelScope.launch {
            repo.updateWorkoutExercise(item.copy(stoppedForPain = stopped))
        }
    }

    /* ------------------------------------------------------------------ */
    /* Rest timer                                                          */
    /* ------------------------------------------------------------------ */

    fun startRest(seconds: Int) {
        val duration = seconds.coerceIn(10, 900)
        val endAt = System.currentTimeMillis() + duration * 1000L
        viewModelScope.launch {
            repo.settingsStore.setRestTimer(endAt, duration)
            RestTimerService.start(app, endAt, duration, state.value.settings.restVibration)
        }
    }

    fun extendRest(deltaSeconds: Int) {
        val current = state.value.settings
        if (current.restEndAt <= System.currentTimeMillis()) {
            startRest(current.defaultRestSeconds)
            return
        }
        val newEnd = current.restEndAt + deltaSeconds * 1000L
        val newDuration = (current.restDuration + deltaSeconds).coerceAtLeast(10)
        viewModelScope.launch {
            repo.settingsStore.setRestTimer(newEnd, newDuration)
            RestTimerService.start(app, newEnd, newDuration, state.value.settings.restVibration)
        }
    }

    fun cancelRest() {
        viewModelScope.launch {
            repo.settingsStore.clearRestTimer()
            RestTimerService.stop(app)
        }
    }

    /* ------------------------------------------------------------------ */
    /* Completion                                                          */
    /* ------------------------------------------------------------------ */

    fun finish(rating: Int, notes: String) {
        val workout = state.value.workout ?: return
        if (state.value.completedSets == 0) {
            viewModelScope.launch {
                _events.send(
                    WorkoutEvent.Message(
                        "En az bir set tamamlayın / Complete at least one set"
                    )
                )
            }
            return
        }
        viewModelScope.launch {
            repo.completeWorkout(workout, rating, notes.take(500))
            cancelRest()
            _events.send(WorkoutEvent.Finished(workout.id))
        }
    }

    fun discard() {
        val workout = state.value.workout ?: return
        viewModelScope.launch {
            repo.discardWorkout(workout.id)
            RestTimerService.stop(app)
            _events.send(WorkoutEvent.Discarded)
        }
    }
}

internal fun dayStart(time: Long): Long = Calendar.getInstance().apply {
    timeInMillis = time
    set(Calendar.HOUR_OF_DAY, 0)
    set(Calendar.MINUTE, 0)
    set(Calendar.SECOND, 0)
    set(Calendar.MILLISECOND, 0)
}.timeInMillis
