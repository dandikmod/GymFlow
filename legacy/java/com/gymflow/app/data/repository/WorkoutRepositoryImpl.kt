package com.gymflow.app.data.repository

import com.gymflow.app.data.database.dao.SetDao
import com.gymflow.app.data.database.dao.WorkoutDao
import com.gymflow.app.data.database.dao.WorkoutExerciseDao
import com.gymflow.app.data.database.entity.Set
import com.gymflow.app.data.database.entity.Workout
import com.gymflow.app.data.database.entity.WorkoutExercise
import kotlinx.coroutines.flow.Flow

class WorkoutRepositoryImpl(
    private val workoutDao: WorkoutDao,
    private val workoutExerciseDao: WorkoutExerciseDao,
    private val setDao: SetDao
) : WorkoutRepository {

    // Workout
    override suspend fun insert(workout: Workout): Long = workoutDao.insert(workout)

    override suspend fun update(workout: Workout): Int = workoutDao.update(workout)

    override fun getById(id: Long): Flow<Workout?> = workoutDao.getById(id)

    override suspend fun getByIdSync(id: Long): Workout? = workoutDao.getByIdSync(id)

    override fun getAll(): Flow<List<Workout>> = workoutDao.getAll()

    override suspend fun getRecent(limit: Int): List<Workout> = workoutDao.getRecent(limit)

    override fun getByDate(date: Long): Flow<List<Workout>> = workoutDao.getByDate(date)

    override fun getByDateRange(startTime: Long, endTime: Long): Flow<List<Workout>> =
        workoutDao.getByDateRange(startTime, endTime)

    override suspend fun getCompletedCount(): Int = workoutDao.getCompletedCount()

    override suspend fun getTotalDuration(): Long = workoutDao.getTotalDuration()

    override suspend fun getActiveWorkout(): Workout? = workoutDao.getActiveWorkout()

    override suspend fun delete(id: Long): Int = workoutDao.delete(id)

    // WorkoutExercise
    override suspend fun insertExercise(exercise: WorkoutExercise): Long = workoutExerciseDao.insert(exercise)

    override suspend fun insertExercises(exercises: List<WorkoutExercise>): List<Long> = workoutExerciseDao.insertAll(exercises)

    override suspend fun updateExercise(exercise: WorkoutExercise): Int = workoutExerciseDao.update(exercise)

    override fun getExercisesByWorkoutId(workoutId: Long): Flow<List<WorkoutExercise>> = workoutExerciseDao.getByWorkoutId(workoutId)

    override suspend fun getExercisesByWorkoutIdSync(workoutId: Long): List<WorkoutExercise> = workoutExerciseDao.getByWorkoutIdSync(workoutId)

    override suspend fun updateExerciseCompletedSets(id: Long, completedSets: Int): Int =
        workoutExerciseDao.updateCompletedSets(id, completedSets)

    override suspend fun setExerciseCompleted(id: Long, isCompleted: Boolean): Int =
        workoutExerciseDao.setCompleted(id, isCompleted)

    override suspend fun setExerciseDifficultyRating(id: Long, rating: Int): Int =
        workoutExerciseDao.setDifficultyRating(id, rating)

    override suspend fun setExerciseNotes(id: Long, notes: String): Int =
        workoutExerciseDao.setNotes(id, notes)

    override suspend fun deleteExercisesByWorkoutId(workoutId: Long): Int =
        workoutExerciseDao.deleteByWorkoutId(workoutId)

    override suspend fun deleteExercise(id: Long): Int = workoutExerciseDao.delete(id)

    // Sets
    override suspend fun insertSet(set: Set): Long = setDao.insert(set)

    override suspend fun insertSets(sets: List<Set>): List<Long> = setDao.insertAll(sets)

    override suspend fun updateSet(set: Set): Int = setDao.update(set)

    override fun getSetsByWorkoutExerciseId(workoutExerciseId: Long): Flow<List<Set>> =
        setDao.getByWorkoutExerciseId(workoutExerciseId)

    override suspend fun getSetsByWorkoutExerciseIdSync(workoutExerciseId: Long): List<Set> =
        setDao.getByWorkoutExerciseIdSync(workoutExerciseId)

    override suspend fun getSetByWorkoutExerciseAndNumber(workoutExerciseId: Long, setNumber: Int): Set? =
        setDao.getByWorkoutExerciseAndNumber(workoutExerciseId, setNumber)

    override suspend fun updateSetDetails(
        id: Long,
        reps: Int,
        weight: Double,
        isCompleted: Boolean,
        rpe: Double,
        restTimeSeconds: Int,
        completedAt: Long
    ): Int = setDao.updateSet(id, reps, weight, isCompleted, rpe, restTimeSeconds, completedAt)

    override suspend fun completeSet(id: Long, isCompleted: Boolean, completedAt: Long): Int =
        setDao.completeSet(id, isCompleted, completedAt)

    override suspend fun deleteSetsByWorkoutExerciseId(workoutExerciseId: Long): Int =
        setDao.deleteByWorkoutExerciseId(workoutExerciseId)

    override suspend fun deleteSet(id: Long): Int = setDao.delete(id)

    override suspend fun getMaxSetNumber(workoutExerciseId: Long): Int? =
        setDao.getMaxSetNumber(workoutExerciseId)

    // History
    override fun getExerciseHistory(exerciseId: String): Flow<List<Set>> = setDao.getExerciseHistory(exerciseId)

    override suspend fun getExerciseHistoryLimited(exerciseId: String, limit: Int): List<Set> =
        setDao.getExerciseHistoryLimited(exerciseId, limit)
}