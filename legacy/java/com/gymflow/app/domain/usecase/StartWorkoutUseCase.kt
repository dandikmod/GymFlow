package com.gymflow.app.domain.usecase

import com.gymflow.app.data.database.entity.*
import com.gymflow.app.data.repository.ProgramRepository
import com.gymflow.app.data.repository.WorkoutRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class StartWorkoutUseCase(
    private val workoutRepository: WorkoutRepository,
    private val programRepository: ProgramRepository
) {

    operator fun invoke(programId: Long? = null, programDayId: Long? = null): WorkoutStartResult = withContext(Dispatchers.IO) {
        // Check for active workout
        val activeWorkout = workoutRepository.getActiveWorkout()
        if (activeWorkout != null) {
            return@withContext WorkoutStartResult.Resume(activeWorkout)
        }

        var workoutName = "Antrenman"
        var workoutExercises = mutableListOf<WorkoutExercise>()

        if (programId != null && programDayId != null) {
            // Start from program
            val program = programRepository.getByIdSync(programId)
            val day = programRepository.getDaysByProgramIdSync(programId)
                .find { it.id == programDayId }

            if (program != null && day != null) {
                workoutName = "${program.name} - ${day.name}"
                val exercises = programRepository.getExercisesByProgramDayIdSync(day.id!!)
                workoutExercises = exercises.mapIndexed { index, ex ->
                    WorkoutExercise(
                        workoutId = 0, // Will be set after workout insert
                        exerciseId = ex.exerciseId,
                        exerciseNameTr = ex.exerciseNameTr,
                        exerciseNameEn = ex.exerciseNameEn,
                        orderIndex = ex.orderIndex,
                        targetSets = ex.targetSets,
                        restTimeSeconds = ex.restTimeSeconds,
                        notes = ex.notes,
                        muscleGroup = getMuscleGroupForExercise(ex.exerciseId)
                    )
                }.toMutableList()
            }
        } else {
            // Quick start - create a basic workout
            workoutName = "Hızlı Antrenman"
        }

        val workout = Workout(
            programId = programId,
            programDayId = programDayId,
            name = workoutName,
            startTime = System.currentTimeMillis(),
            status = WorkoutStatus.IN_PROGRESS,
            totalSets = workoutExercises.sumOf { it.targetSets }
        )

        val workoutId = workoutRepository.insert(workout)

        // Update workout exercises with workoutId
        workoutExercises = workoutExercises.map { it.copy(workoutId = workoutId) }.toMutableList()
        workoutRepository.insertExercises(workoutExercises)

        // Create empty sets for each exercise
        for (exercise in workoutExercises) {
            val sets = (1..exercise.targetSets).map { setNumber ->
                Set(
                    workoutExerciseId = exercise.id!!,
                    setNumber = setNumber,
                    restTimeSeconds = exercise.restTimeSeconds
                )
            }
            workoutRepository.insertSets(sets)
        }

        val startedWorkout = workoutRepository.getByIdSync(workoutId)!!
        WorkoutStartResult.Started(startedWorkout, workoutExercises)
    }

    private fun getMuscleGroupForExercise(exerciseId: String): MuscleGroup {
        // This would ideally come from exercise repository
        // For now, return a default
        return MuscleGroup.CHEST
    }

    sealed class WorkoutStartResult {
        data class Started(val workout: Workout, val exercises: List<WorkoutExercise>) : WorkoutStartResult()
        data class Resume(val workout: Workout) : WorkoutStartResult()
        data class Error(val message: String) : WorkoutStartResult()
    }
}