package com.gymflow.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gymflow.app.AppContainer
import com.gymflow.app.data.AgeRange
import com.gymflow.app.data.AppLanguage
import com.gymflow.app.data.AppTheme
import com.gymflow.app.data.Equipment
import com.gymflow.app.data.ExerciseEntity
import com.gymflow.app.data.ExperienceLevel
import com.gymflow.app.data.Goal
import com.gymflow.app.data.ProfileEntity
import com.gymflow.app.data.WeightUnit
import com.gymflow.app.data.WorkoutLocation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class OnboardingUiState(
    val step: Int = 0,
    val totalSteps: Int = 14,
    val name: String = "",
    val ageRange: AgeRange? = null,
    val location: WorkoutLocation = WorkoutLocation.GYM,
    val experience: ExperienceLevel = ExperienceLevel.BEGINNER,
    val goals: Set<Goal> = emptySet(),
    val frequency: Int = 3,
    val days: Set<Int> = setOf(1, 3, 5),
    val sessionMinutes: Int = 45,
    val equipment: Set<Equipment> = setOf(
        Equipment.BARBELL, Equipment.DUMBBELL, Equipment.MACHINE,
        Equipment.CABLE, Equipment.BODYWEIGHT
    ),
    val preferred: Set<String> = emptySet(),
    val disliked: Set<String> = emptySet(),
    val hasLimitations: Boolean = false,
    val limitations: String = "",
    val exercises: List<ExerciseEntity> = emptyList(),
    val loadingExercises: Boolean = true,
    val saving: Boolean = false,
    val done: Boolean = false,
    val error: String? = null
) {
    val isMinor: Boolean get() = ageRange == AgeRange.UNDER_18
    val canContinue: Boolean
        get() = when (step) {
            2 -> ageRange != null
            5 -> goals.isNotEmpty()
            7 -> days.size == frequency
            9 -> equipment.isNotEmpty()
            else -> true
        }
}

class OnboardingViewModel(private val container: AppContainer) : ViewModel() {

    private val repo = container.repository
    private val _state = MutableStateFlow(OnboardingUiState())
    val state: StateFlow<OnboardingUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            container.awaitSeeded()
            val items = repo.allExercisesOnce()
            _state.update { it.copy(exercises = items, loadingExercises = false) }
        }
    }

    fun next() {
        _state.update { current ->
            if (!current.canContinue) current
            else current.copy(step = (current.step + 1).coerceAtMost(current.totalSteps - 1), error = null)
        }
    }

    fun back() = _state.update { it.copy(step = (it.step - 1).coerceAtLeast(0), error = null) }

    fun jumpTo(step: Int) = _state.update { it.copy(step = step.coerceIn(0, it.totalSteps - 1)) }

    fun setName(value: String) = _state.update { it.copy(name = value.take(40)) }

    fun setAge(value: AgeRange) = _state.update {
        it.copy(
            ageRange = value,
            goals = if (value == AgeRange.UNDER_18) {
                it.goals - Goal.WEIGHT_MANAGEMENT
            } else {
                it.goals
            }
        )
    }

    fun setLocation(value: WorkoutLocation) = _state.update {
        it.copy(
            location = value,
            equipment = when (value) {
                WorkoutLocation.GYM -> setOf(
                    Equipment.BARBELL, Equipment.DUMBBELL, Equipment.MACHINE,
                    Equipment.CABLE, Equipment.BODYWEIGHT
                )
                WorkoutLocation.HOME -> setOf(
                    Equipment.DUMBBELL, Equipment.BODYWEIGHT, Equipment.RESISTANCE_BAND
                )
                WorkoutLocation.BOTH -> setOf(
                    Equipment.BARBELL, Equipment.DUMBBELL, Equipment.MACHINE,
                    Equipment.CABLE, Equipment.KETTLEBELL, Equipment.BODYWEIGHT,
                    Equipment.RESISTANCE_BAND
                )
            }
        )
    }

    fun setExperience(value: ExperienceLevel) = _state.update { it.copy(experience = value) }

    fun toggleGoal(goal: Goal) = _state.update {
        if (goal == Goal.WEIGHT_MANAGEMENT && it.isMinor) return@update it
        val updated = if (goal in it.goals) it.goals - goal else it.goals + goal
        it.copy(goals = updated)
    }

    fun setFrequency(value: Int) = _state.update {
        val frequency = value.coerceIn(2, 6)
        val defaults = when (frequency) {
            2 -> listOf(2, 5)
            3 -> listOf(1, 3, 5)
            4 -> listOf(1, 2, 4, 5)
            5 -> listOf(1, 2, 3, 4, 5)
            else -> listOf(1, 2, 3, 4, 5, 6)
        }
        it.copy(frequency = frequency, days = defaults.toSet())
    }

    fun toggleDay(day: Int) = _state.update {
        val updated = if (day in it.days) it.days - day else it.days + day
        if (updated.size > it.frequency) it else it.copy(days = updated)
    }

    fun setSessionMinutes(value: Int) = _state.update { it.copy(sessionMinutes = value) }

    fun toggleEquipment(equipment: Equipment) = _state.update {
        val updated = if (equipment in it.equipment) it.equipment - equipment else it.equipment + equipment
        it.copy(equipment = updated)
    }

    fun togglePreferred(exerciseId: String) = _state.update {
        val preferred = if (exerciseId in it.preferred) it.preferred - exerciseId else it.preferred + exerciseId
        it.copy(preferred = preferred, disliked = it.disliked - exerciseId)
    }

    fun toggleDisliked(exerciseId: String) = _state.update {
        val disliked = if (exerciseId in it.disliked) it.disliked - exerciseId else it.disliked + exerciseId
        it.copy(disliked = disliked, preferred = it.preferred - exerciseId)
    }

    fun setLimitations(enabled: Boolean) = _state.update { it.copy(hasLimitations = enabled) }

    fun setLimitationsText(value: String) = _state.update { it.copy(limitations = value.take(240)) }

    fun setLanguage(value: AppLanguage) {
        viewModelScope.launch { repo.settingsStore.setLanguage(value) }
    }

    fun save(language: AppLanguage = AppLanguage.TR) {
        val current = _state.value
        if (current.saving) return
        _state.update { it.copy(saving = true, error = null) }
        viewModelScope.launch {
            runCatching {
                container.awaitSeeded()
                val profile = ProfileEntity(
                    name = current.name.trim(),
                    ageRange = current.ageRange ?: AgeRange.AGE_18_25,
                    location = current.location,
                    experience = current.experience,
                    goals = current.goals.toList().ifEmpty { listOf(Goal.HEALTHY_HABITS) },
                    weeklyFrequency = current.frequency,
                    workoutDays = current.days.sorted(),
                    sessionMinutes = current.sessionMinutes,
                    equipment = current.equipment.toList(),
                    preferredExerciseIds = current.preferred.toList(),
                    dislikedExerciseIds = current.disliked.toList(),
                    hasLimitations = current.hasLimitations,
                    limitations = current.limitations.trim(),
                    language = language,
                    theme = AppTheme.SYSTEM,
                    weightUnit = WeightUnit.KG,
                    onboardingDone = true
                )
                repo.saveProfile(profile)
                val exercises = repo.allExercisesOnce()
                val generated = container.generator.generate(profile, exercises)
                if (generated != null) {
                    repo.saveGeneratedProgram(generated.program, generated.days, generated.exercisesByDay)
                }
                _state.update { it.copy(saving = false, done = true) }
            }.onFailure { error ->
                _state.update {
                    it.copy(
                        saving = false,
                        error = error.message ?: "Program oluşturulamadı / Could not create the plan"
                    )
                }
            }
        }
    }
}
