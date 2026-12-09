package com.gymflow.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gymflow.app.AppContainer
import com.gymflow.app.data.ExerciseEntity
import com.gymflow.app.data.ExperienceLevel
import com.gymflow.app.data.ProfileEntity
import com.gymflow.app.data.ProgramDayEntity
import com.gymflow.app.data.ProgramEntity
import com.gymflow.app.data.ProgramExerciseEntity
import com.gymflow.app.data.SplitType
import com.gymflow.app.data.WorkoutEntity
import com.gymflow.app.data.WorkoutLocation
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ProgramDayUi(
    val day: ProgramDayEntity,
    val exercises: List<ProgramExerciseEntity>
)

data class ProgramUiState(
    val active: ProgramEntity? = null,
    val programs: List<ProgramEntity> = emptyList(),
    val days: List<ProgramDayUi> = emptyList(),
    val exerciseMap: Map<String, ExerciseEntity> = emptyMap(),
    val generating: Boolean = false,
    val loading: Boolean = true
) {
    val totalExercises: Int get() = days.sumOf { it.exercises.size }
    val totalSets: Int get() = days.sumOf { day -> day.exercises.sumOf { it.targetSets } }
}

class ProgramViewModel(private val container: AppContainer) : ViewModel() {

    private val repo = container.repository
    private val _generating = MutableStateFlow(false)
    private val _message = MutableStateFlow<String?>(null)
    private val _events = Channel<Long>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()
    val message: StateFlow<String?> = _message
    private val settings = repo.settings.stateIn(
        viewModelScope,
        SharingStarted.Eagerly,
        com.gymflow.app.data.AppSettings()
    )

    private val core = combine(repo.programs, repo.activeProgram, repo.settings) { programs, active, settings ->
        Triple(programs, active, settings)
    }

    val state: StateFlow<ProgramUiState> = combine(core, _generating, repo.exercises) { (programs, active, _), generating, library ->
        val days = active?.let { program ->
            repo.programDaysOnce(program.id).map { day ->
                ProgramDayUi(day, repo.dayExercisesOnce(day.id))
            }
        } ?: emptyList()
        ProgramUiState(
            active = active,
            programs = programs,
            days = days,
            exerciseMap = library.associateBy { it.id },
            generating = generating,
            loading = false
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProgramUiState())

    fun regenerate() {
        generateWith(null)
    }

    fun createPreset(preset: Preset) {
        generateWith(preset)
    }

    private fun generateWith(preset: Preset?) {
        if (_generating.value) return
        viewModelScope.launch {
            _generating.value = true
            runCatching {
                container.awaitSeeded()
                val profile = (repo.profileOnce() ?: ProfileEntity()).let { base ->
                    when (preset) {
                        Preset.FULL_BODY -> base.copy(
                            weeklyFrequency = 3,
                            workoutDays = listOf(1, 3, 5),
                            experience = ExperienceLevel.BEGINNER,
                            location = WorkoutLocation.GYM,
                            sessionMinutes = 45
                        )
                        Preset.UPPER_LOWER -> base.copy(
                            weeklyFrequency = 4,
                            workoutDays = listOf(1, 2, 4, 5),
                            experience = ExperienceLevel.INTERMEDIATE,
                            sessionMinutes = 50
                        )
                        Preset.PUSH_PULL_LEGS -> base.copy(
                            weeklyFrequency = 6,
                            workoutDays = listOf(1, 2, 3, 4, 5, 6),
                            experience = ExperienceLevel.INTERMEDIATE,
                            sessionMinutes = 55
                        )
                        Preset.HOME -> base.copy(
                            weeklyFrequency = 3,
                            workoutDays = listOf(1, 3, 5),
                            location = WorkoutLocation.HOME,
                            equipment = base.equipment.filter {
                                it == com.gymflow.app.data.Equipment.DUMBBELL ||
                                    it == com.gymflow.app.data.Equipment.BODYWEIGHT ||
                                    it == com.gymflow.app.data.Equipment.RESISTANCE_BAND
                            },
                            sessionMinutes = 35
                        )
                        null -> base
                    }
                }
                val exercises = repo.allExercisesOnce()
                val recent = repo.completedWorkoutsOnce()
                val generated = container.generator.generate(profile, exercises, recent)
                    ?: error("Uygun egzersiz bulunamadı / No suitable exercises found")
                repo.saveGeneratedProgram(generated.program, generated.days, generated.exercisesByDay)
                _message.value = "Program oluşturuldu / Plan created"
            }.onFailure {
                _message.value = it.message ?: "Program oluşturulamadı / Could not create the plan"
            }
            _generating.value = false
        }
    }

    fun activate(program: ProgramEntity) {
        viewModelScope.launch {
            repo.activateProgram(program.id)
            _message.value = "Aktif program değiştirildi / Active plan changed"
        }
    }

    fun duplicate(program: ProgramEntity) {
        viewModelScope.launch {
            runCatching {
                val newId = repo.duplicateProgram(program.id, "${program.name} (2)")
                if (newId > 0) _message.value = "Program kopyalandı / Plan duplicated"
            }.onFailure {
                _message.value = it.message ?: "Could not duplicate"
            }
        }
    }

    fun delete(program: ProgramEntity) {
        viewModelScope.launch {
            repo.deleteProgram(program.id)
            _message.value = "Program silindi / Plan deleted"
        }
    }

    fun startDay(day: ProgramDayEntity) {
        val program = state.value.active ?: return
        viewModelScope.launch {
            runCatching {
                val id = repo.createWorkoutFromDay(program, day, settings.value.weightUnit)
                if (id > 0) _events.send(id)
            }.onFailure {
                _message.value = it.message ?: "Could not start workout"
            }
        }
    }

    fun clearMessage() {
        _message.value = null
    }

    enum class Preset(val tr: String, val en: String) {
        FULL_BODY("Full Body", "Full Body"),
        UPPER_LOWER("Upper / Lower", "Upper / Lower"),
        PUSH_PULL_LEGS("Push / Pull / Legs", "Push / Pull / Legs"),
        HOME("Evde", "At home")
    }
}

/* Keep the exercise cache warm for program editing screens. */
internal fun ProgramExerciseEntity.toExercise(exercises: Map<String, ExerciseEntity>): ExerciseEntity? =
    exercises[exerciseId]
