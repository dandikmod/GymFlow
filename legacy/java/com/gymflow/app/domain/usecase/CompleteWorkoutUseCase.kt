package com.gymflow.app.domain.usecase

import com.gymflow.app.data.database.entity.Workout
import com.gymflow.app.data.database.entity.WorkoutStatus
import com.gymflow.app.data.repository.WorkoutRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class CompleteWorkoutUseCase(
    private val workoutRepository: WorkoutRepository
) {

    operator fun invoke(
        workoutId: Long,
        duration: Long,
        rating: Int = 0,
        notes: String = ""
    ): WorkoutCompletionResult = withContext(Dispatchers.IO) {
        val workout = workoutRepository.getByIdSync(workoutId)
            ?: return@withContext WorkoutCompletionResult.Error("Workout not found")

        val exercises = workoutRepository.getExercisesByWorkoutIdSync(workoutId)
        var completedSets = 0
        var totalVolume = 0.0
        val musclesWorked = mutableSetOf<MuscleGroup>()

        for (exercise in exercises) {
            val sets = workoutRepository.getSetsByWorkoutExerciseIdSync(exercise.id!!)
            for (set in sets) {
                if (set.isCompleted) {
                    completedSets++
                    totalVolume += set.weight * set.reps
                }
            }
            if (exercise.completedSets > 0) {
                musclesWorked.add(exercise.muscleGroup)
            }
        }

        val updatedWorkout = workout.copy(
            endTime = System.currentTimeMillis(),
            duration = duration,
            status = WorkoutStatus.COMPLETED,
            completedSets = completedSets,
            totalVolume = totalVolume,
            musclesWorked = musclesWorked.toList(),
            rating = rating.coerceIn(0, 5),
            notes = notes
        )

        workoutRepository.update(updatedWorkout)

        WorkoutCompletionResult.Success(updatedWorkout)
    }

    sealed class WorkoutCompletionResult {
        data class Success(val workout: Workout) : WorkoutCompletionResult()
        data class Error(val message: String) : WorkoutCompletionResult()
    }
}