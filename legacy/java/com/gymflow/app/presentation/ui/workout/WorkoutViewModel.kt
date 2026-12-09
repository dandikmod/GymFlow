package com.gymflow.app.presentation.ui.workout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gymflow.app.data.database.entity.Set
import com.gymflow.app.data.database.entity.Workout
import com.gymflow.app.data.database.entity.WorkoutExercise
import com.gymflow.app.data.database.entity.WorkoutStatus
import com.gymflow.app.data.repository.WorkoutRepository
import com.gymflow.app.domain.usecase.CompleteWorkoutUseCase
import com.gymflow.app.domain.usecase.StartWorkoutUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WorkoutViewModel @Inject constructor(
    private val workoutRepository: WorkoutRepository,
    private val startWorkoutUseCase: StartWorkoutUseCase,
    private val completeWorkoutUseCase: CompleteWorkoutUseCase
) : ViewModel() {

    private val _workout = MutableStateFlow<Workout?>(null)
    val workout: StateFlow<Workout?> = _workout

    private val _exercises = MutableStateFlow<List<WorkoutExercise>>(emptyList())
    val exercises: StateFlow<List<WorkoutExercise>> = _exercises

    private val _setsMap = MutableStateFlow<Map<Long, List<Set>>>(emptyMap())
    val setsMap: StateFlow<Map<Long, List<Set>>> = _setsMap

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _showExerciseDetail = MutableStateFlow<String?>(null)
    val showExerciseDetail: StateFlow<String?> = _showExerciseDetail

    private var startTime = System.currentTimeMillis()

    fun startWorkout(programId: Long? = null, programDayId: Long? = null) {
        viewModelScope.launch {
            _isLoading.value = true
            startTime = System.currentTimeMillis()

            val result = startWorkoutUseCase(programId, programDayId)
            when (result) {
                is StartWorkoutUseCase.WorkoutStartResult.Started -> {
                    _workout.value = result.workout
                    _exercises.value = result.exercises
                    loadSetsForExercises(result.exercises)
                }
                is StartWorkoutUseCase.WorkoutStartResult.Resume -> {
                    _workout.value = result.workout
                    _exercises.value = workoutRepository.getExercisesByWorkoutIdSync(result.workout.id!!)
                    loadSetsForExercises(_exercises.value)
                }
                is StartWorkoutUseCase.WorkoutStartResult.Error -> {
                    _error.value = result.message
                }
            }
            _isLoading.value = false
        }
    }

    private fun loadSetsForExercises(exercises: List<WorkoutExercise>) {
        val setsMap = mutableMapOf<Long, List<Set>>()
        for (exercise in exercises) {
            val sets = workoutRepository.getSetsByWorkoutExerciseIdSync(exercise.id!!)
            setsMap[exercise.id!!] = sets
        }
        _setsMap.value = setsMap.toMap()
    }

    fun getSets(exerciseId: Long): List<Set> {
        return _setsMap.value[exerciseId] ?: emptyList()
    }

    fun completeSet(exerciseId: Long, setNumber: Int, reps: Int, weight: Double, rpe: Double = 0.0) {
        val sets = getSets(exerciseId)
        val set = sets.find { it.setNumber == setNumber } ?: return

        val updatedSet = set.copy(
            reps = reps,
            weight = weight,
            isCompleted = true,
            rpe = rpe,
            completedAt = System.currentTimeMillis()
        )

        workoutRepository.updateSet(updatedSet)
        loadSetsForExercises(_exercises.value)

        // Update exercise completed sets
        val completedSets = getSets(exerciseId).count { it.isCompleted }
        val exercise = _exercises.value.find { it.id == exerciseId }?.copy(completedSets = completedSets)
        exercise?.let {
            workoutRepository.updateExercise(it)
            _exercises.value = _exercises.value.map { if (it.id == exerciseId) it else it }
        }
    }

    fun addSet(exerciseId: Long) {
        val sets = getSets(exerciseId)
        val newSetNumber = sets.size + 1
        val exercise = _exercises.value.find { it.id == exerciseId } ?: return

        val newSet = Set(
            workoutExerciseId = exerciseId,
            setNumber = newSetNumber,
            restTimeSeconds = exercise.restTimeSeconds
        )

        workoutRepository.insertSet(newSet)
        loadSetsForExercises(_exercises.value)

        // Update exercise target sets
        val updatedExercise = exercise.copy(targetSets = newSetNumber)
        workoutRepository.updateExercise(updatedExercise)
        _exercises.value = _exercises.value.map { if (it.id == exerciseId) updatedExercise else it }
    }

    fun removeSet(exerciseId: Long, setNumber: Int) {
        val sets = getSets(exerciseId)
        val setToRemove = sets.find { it.setNumber == setNumber } ?: return

        workoutRepository.deleteSet(setToRemove.id!!)

        // Renumber remaining sets
        val remainingSets = sets.filter { it.setNumber > setNumber }
        for (set in remainingSets) {
            workoutRepository.updateSet(set.copy(setNumber = set.setNumber - 1))
        }

        loadSetsForExercises(_exercises.value)

        // Update exercise target sets
        val exercise = _exercises.value.find { it.id == exerciseId }?.copy(targetSets = sets.size - 1)
        exercise?.let {
            workoutRepository.updateExercise(it)
            _exercises.value = _exercises.value.map { if (it.id == exerciseId) it else it }
        }
    }

    fun updateExerciseNotes(exerciseId: Long, notes: String) {
        val exercise = _exercises.value.find { it.id == exerciseId }?.copy(notes = notes)
        exercise?.let {
            workoutRepository.setExerciseNotes(exerciseId, notes)
            _exercises.value = _exercises.value.map { if (it.id == exerciseId) it else it }
        }
    }

    fun updateExerciseDifficultyRating(exerciseId: Long, rating: Int) {
        val exercise = _exercises.value.find { it.id == exerciseId }?.copy(difficultyRating = rating)
        exercise?.let {
            workoutRepository.setExerciseDifficultyRating(exerciseId, rating)
            _exercises.value = _exercises.value.map { if (it.id == exerciseId) it else it }
        }
    }

    fun reorderExercises(fromIndex: Int, toIndex: Int) {
        val exercises = _exercises.value.toMutableList()
        val item = exercises.removeAt(fromIndex)
        exercises.add(toIndex, item)

        // Update order indices
        for (i in exercises.indices) {
            val updated = exercises[i].copy(orderIndex = i)
            workoutRepository.updateExercise(updated)
            exercises[i] = updated
        }
        _exercises.value = exercises
    }

    fun showExerciseDetail(exerciseId: String) {
        _showExerciseDetail.value = exerciseId
    }

    fun hideExerciseDetail() {
        _showExerciseDetail.value = null
    }

    fun completeWorkout(rating: Int = 0, notes: String = "") {
        viewModelScope.launch {
            _isLoading.value = true
            val workout = _workout.value ?: return@launch
            val duration = System.currentTimeMillis() - startTime

            val result = completeWorkoutUseCase(workout.id!!, duration, rating, notes)
            when (result) {
                is CompleteWorkoutUseCase.WorkoutCompletionResult.Success -> {
                    _workout.value = result.workout
                    // Navigate to summary
                }
                is CompleteWorkoutUseCase.WorkoutCompletionResult.Error -> {
                    _error.value = result.message
                }
            }
            _isLoading.value = false
        }
    }

    val elapsedTime: StateFlow<Long> = androidx.lifecycle.liveData {
        while (true) {
            val workout = _workout.value
            if (workout != null && workout.status == WorkoutStatus.IN_PROGRESS) {
                emit(System.currentTimeMillis() - startTime)
            }
            kotlinx.coroutines.delay(1000)
        }
    }.asStateFlow()
}