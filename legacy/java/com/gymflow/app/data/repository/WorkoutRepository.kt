package com.gymflow.app.data.repository

import com.gymflow.app.data.database.entity.Set
import com.gymflow.app.data.database.entity.Workout
import com.gymflow.app.data.database.entity.WorkoutExercise
import kotlinx.coroutines.flow.Flow

interface WorkoutRepository {

    // Workout
    suspend fun insert(workout: Workout): Long

    suspend fun update(workout: Workout): Int

    fun getById(id: Long): Flow<Workout?>

    suspend fun getByIdSync(id: Long): Workout?

    fun getAll(): Flow<List<Workout>>

    suspend fun getRecent(limit: Int): List<Workout>

    fun getByDate(date: Long): Flow<List<Workout>>

    fun getByDateRange(startTime: Long, endTime: Long): Flow<List<Workout>>

    suspend fun getCompletedCount(): Int

    suspend fun getTotalDuration(): Long

    suspend fun getActiveWorkout(): Workout?

    suspend fun delete(id: Long): Int

    // WorkoutExercise
    suspend fun insertExercise(exercise: WorkoutExercise): Long

    suspend fun insertExercises(exercises: List<WorkoutExercise>): List<Long>

    suspend fun updateExercise(exercise: WorkoutExercise): Int

    fun getExercisesByWorkoutId(workoutId: Long): Flow<List<WorkoutExercise>>

    suspend fun getExercisesByWorkoutIdSync(workoutId: Long): List<WorkoutExercise>

    suspend fun updateExerciseCompletedSets(id: Long, completedSets: Int): Int

    suspend fun setExerciseCompleted(id: Long, isCompleted: Boolean): Int

    suspend fun setExerciseDifficultyRating(id: Long, rating: Int): Int

    suspend fun setExerciseNotes(id: Long, notes: String): Int

    suspend fun deleteExercisesByWorkoutId(workoutId: Long): Int

    suspend fun deleteExercise(id: Long): Int

    // Sets
    suspend fun insertSet(set: Set): Long

    suspend fun insertSets(sets: List<Set>): List<Long>

    suspend fun updateSet(set: Set): Int

    fun getSetsByWorkoutExerciseId(workoutExerciseId: Long): Flow<List<Set>>

    suspend fun getSetsByWorkoutExerciseIdSync(workoutExerciseId: Long): List<Set>

    suspend fun getSetByWorkoutExerciseAndNumber(workoutExerciseId: Long, setNumber: Int): Set?

    suspend fun updateSetDetails(
        id: Long,
        reps: Int,
        weight: Double,
        isCompleted: Boolean,
        rpe: Double,
        restTimeSeconds: Int,
        completedAt: Long
    ): Int

    suspend fun completeSet(id: Long, isCompleted: Boolean, completedAt: Long): Int

    suspend fun deleteSetsByWorkoutExerciseId(workoutExerciseId: Long): Int

    suspend fun deleteSet(id: Long): Int

    suspend fun getMaxSetNumber(workoutExerciseId: Long): Int?

    // History
    fun getExerciseHistory(exerciseId: String): Flow<List<Set>>

    suspend fun getExerciseHistoryLimited(exerciseId: String, limit: Int): List<Set>
}