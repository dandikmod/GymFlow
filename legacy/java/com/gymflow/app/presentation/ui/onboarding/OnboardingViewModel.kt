package com.gymflow.app.presentation.ui.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gymflow.app.data.database.entity.*
import com.gymflow.app.data.preferences.PreferencesRepository
import com.gymflow.app.data.repository.UserProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val userProfileRepository: UserProfileRepository,
    private val preferencesRepository: PreferencesRepository
) : ViewModel() {

    // Current step (0-12 for 13 questions)
    private val _currentStep = MutableStateFlow(0)
    val currentStep: StateFlow<Int> = _currentStep

    // Total steps
    val totalSteps = 13

    // Form data
    private val _name = MutableStateFlow("")
    val name: StateFlow<String> = _name

    private val _ageRange = MutableStateFlow<AgeRange?>(null)
    val ageRange: StateFlow<AgeRange?> = _ageRange

    private val _workoutLocation = MutableStateFlow<WorkoutLocation?>(null)
    val workoutLocation: StateFlow<WorkoutLocation?> = _workoutLocation

    private val _experienceLevel = MutableStateFlow<ExperienceLevel?>(null)
    val experienceLevel: StateFlow<ExperienceLevel?> = _experienceLevel

    private val _goals = MutableStateFlow<MutableList<Goal>>(mutableListOf())
    val goals: StateFlow<List<Goal>> = _goals

    private val _weeklyFrequency = MutableStateFlow(3)
    val weeklyFrequency: StateFlow<Int> = _weeklyFrequency

    private val _workoutDays = MutableStateFlow<MutableList<Int>>(mutableListOf())
    val workoutDays: StateFlow<List<Int>> = _workoutDays

    private val _sessionDuration = MutableStateFlow<SessionDuration?>(null)
    val sessionDuration: StateFlow<SessionDuration?> = _sessionDuration

    private val _availableEquipment = MutableStateFlow<MutableList<Equipment>>(mutableListOf())
    val availableEquipment: StateFlow<List<Equipment>> = _availableEquipment

    private val _currentExercises = MutableStateFlow<MutableList<String>>(mutableListOf())
    val currentExercises: StateFlow<List<String>> = _currentExercises

    private val _preferredExercises = MutableStateFlow<MutableList<String>>(mutableListOf())
    val preferredExercises: StateFlow<List<String>> = _preferredExercises

    private val _dislikedExercises = MutableStateFlow<MutableList<String>>(mutableListOf())
    val dislikedExercises: StateFlow<List<String>> = _dislikedExercises

    private val _hasLimitations = MutableStateFlow(false)
    val hasLimitations: StateFlow<Boolean> = _hasLimitations

    private val _limitationsDescription = MutableStateFlow("")
    val limitationsDescription: StateFlow<String> = _limitationsDescription

    // Validation
    val isCurrentStepValid: StateFlow<Boolean> = combine(
        currentStep,
        name, ageRange, workoutLocation, experienceLevel, goals,
        weeklyFrequency, workoutDays, sessionDuration, availableEquipment,
        hasLimitations, limitationsDescription
    ) { step, name, ageRange, workoutLocation, experienceLevel, goals,
        weeklyFrequency, workoutDays, sessionDuration, availableEquipment,
        hasLimitations, limitationsDescription ->
        when (step) {
            0 -> name.isNotBlank()
            1 -> ageRange != null
            2 -> workoutLocation != null
            3 -> experienceLevel != null
            4 -> goals.isNotEmpty()
            5 -> weeklyFrequency > 0
            6 -> workoutDays.isNotEmpty()
            7 -> sessionDuration != null
            8 -> availableEquipment.isNotEmpty()
            9 -> true // Current exercises optional
            10 -> true // Preferred exercises optional
            11 -> true // Disliked exercises optional
            12 -> !hasLimitations || limitationsDescription.isNotBlank()
            else -> false
        }
    }.distinctUntilChanged()

    // Progress (0.0 to 1.0)
    val progress: StateFlow<Float> = currentStep.map { (it + 1).toFloat() / totalSteps }.distinctUntilChanged()

    // Navigation
    fun nextStep() {
        if (_currentStep.value < totalSteps - 1 && isCurrentStepValid.value) {
            _currentStep.value++
        }
    }

    fun previousStep() {
        if (_currentStep.value > 0) {
            _currentStep.value--
        }
    }

    fun goToStep(step: Int) {
        if (step in 0 until totalSteps) {
            _currentStep.value = step
        }
    }

    // Setters
    fun setName(value: String) { _name.value = value }
    fun setAgeRange(value: AgeRange) { _ageRange.value = value }
    fun setWorkoutLocation(value: WorkoutLocation) { _workoutLocation.value = value }
    fun setExperienceLevel(value: ExperienceLevel) { _experienceLevel.value = value }
    fun toggleGoal(goal: Goal) {
        val list = _goals.value.toMutableList()
        if (goal in list) list.remove(goal) else list.add(goal)
        _goals.value = list
    }
    fun setWeeklyFrequency(value: Int) { _weeklyFrequency.value = value.coerceIn(1, 7) }
    fun toggleWorkoutDay(day: Int) {
        val list = _workoutDays.value.toMutableList()
        if (day in list) list.remove(day) else list.add(day)
        _workoutDays.value = list.sorted()
    }
    fun setSessionDuration(value: SessionDuration) { _sessionDuration.value = value }
    fun toggleEquipment(equipment: Equipment) {
        val list = _availableEquipment.value.toMutableList()
        if (equipment in list) list.remove(equipment) else list.add(equipment)
        _availableEquipment.value = list
    }
    fun toggleCurrentExercise(exerciseId: String) {
        val list = _currentExercises.value.toMutableList()
        if (exerciseId in list) list.remove(exerciseId) else list.add(exerciseId)
        _currentExercises.value = list
    }
    fun togglePreferredExercise(exerciseId: String) {
        val list = _preferredExercises.value.toMutableList()
        if (exerciseId in list) list.remove(exerciseId) else list.add(exerciseId)
        _preferredExercises.value = list
    }
    fun toggleDislikedExercise(exerciseId: String) {
        val list = _dislikedExercises.value.toMutableList()
        if (exerciseId in list) list.remove(exerciseId) else list.add(exerciseId)
        _dislikedExercises.value = list
    }
    fun setHasLimitations(value: Boolean) { _hasLimitations.value = value }
    fun setLimitationsDescription(value: String) { _limitationsDescription.value = value }

    // Save profile
    suspend fun saveProfile() {
        val profile = UserProfile(
            name = _name.value,
            ageRange = _ageRange.value!!,
            workoutLocation = _workoutLocation.value!!,
            experienceLevel = _experienceLevel.value!!,
            goals = _goals.value.toList(),
            weeklyFrequency = _weeklyFrequency.value,
            workoutDays = _workoutDays.value.toList(),
            sessionDuration = _sessionDuration.value!!,
            availableEquipment = _availableEquipment.value.toList(),
            currentExercises = _currentExercises.value.toList(),
            preferredExercises = _preferredExercises.value.toList(),
            dislikedExercises = _dislikedExercises.value.toList(),
            hasLimitations = _hasLimitations.value,
            limitationsDescription = _limitationsDescription.value,
            onboardingCompleted = true,
            onboardingStep = totalSteps
        )

        userProfileRepository.saveProfile(profile)
        preferencesRepository.setOnboardingCompleted(true)
        preferencesRepository.setOnboardingStep(totalSteps)
    }

    // Load existing profile for editing
    fun loadProfile(profile: UserProfile) {
        _name.value = profile.name
        _ageRange.value = profile.ageRange
        _workoutLocation.value = profile.workoutLocation
        _experienceLevel.value = profile.experienceLevel
        _goals.value = profile.goals.toMutableList()
        _weeklyFrequency.value = profile.weeklyFrequency
        _workoutDays.value = profile.workoutDays.toMutableList()
        _sessionDuration.value = profile.sessionDuration
        _availableEquipment.value = profile.availableEquipment.toMutableList()
        _currentExercises.value = profile.currentExercises.toMutableList()
        _preferredExercises.value = profile.preferredExercises.toMutableList()
        _dislikedExercises.value = profile.dislikedExercises.toMutableList()
        _hasLimitations.value = profile.hasLimitations
        _limitationsDescription.value = profile.limitationsDescription
    }
}