package com.gymflow.app.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.gymflow.app.data.database.entity.Set
import kotlinx.coroutines.flow.Flow

@Dao
interface SetDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(set: Set): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(sets: List<Set>): List<Long>

    @Update
    suspend fun update(set: Set): Int

    @Query("SELECT * FROM sets WHERE id = :id")
    fun getById(id: Long): Flow<Set?>

    @Query("SELECT * FROM sets WHERE workoutExerciseId = :workoutExerciseId ORDER BY setNumber ASC")
    fun getByWorkoutExerciseId(workoutExerciseId: Long): Flow<List<Set>>

    @Query("SELECT * FROM sets WHERE workoutExerciseId = :workoutExerciseId ORDER BY setNumber ASC")
    suspend fun getByWorkoutExerciseIdSync(workoutExerciseId: Long): List<Set>

    @Query("SELECT * FROM sets WHERE workoutExerciseId = :workoutExerciseId AND setNumber = :setNumber")
    suspend fun getByWorkoutExerciseAndNumber(workoutExerciseId: Long, setNumber: Int): Set?

    @Query("UPDATE sets SET reps = :reps, weight = :weight, isCompleted = :isCompleted, rpe = :rpe, restTimeSeconds = :restTimeSeconds, completedAt = :completedAt WHERE id = :id")
    suspend fun updateSet(
        id: Long,
        reps: Int,
        weight: Double,
        isCompleted: Boolean,
        rpe: Double,
        restTimeSeconds: Int,
        completedAt: Long
    ): Int

    @Query("UPDATE sets SET isCompleted = :isCompleted, completedAt = :completedAt WHERE id = :id")
    suspend fun completeSet(id: Long, isCompleted: Boolean, completedAt: Long): Int

    @Query("DELETE FROM sets WHERE workoutExerciseId = :workoutExerciseId")
    suspend fun deleteByWorkoutExerciseId(workoutExerciseId: Long): Int

    @Query("DELETE FROM sets WHERE id = :id")
    suspend fun delete(id: Long): Int

    @Query("SELECT MAX(setNumber) FROM sets WHERE workoutExerciseId = :workoutExerciseId")
    suspend fun getMaxSetNumber(workoutExerciseId: Long): Int?

    // For exercise history
    @Query("""
        SELECT s.* FROM sets s
        JOIN workout_exercises we ON s.workoutExerciseId = we.id
        JOIN workouts w ON we.workoutId = w.id
        WHERE we.exerciseId = :exerciseId AND w.status = 'COMPLETED'
        ORDER BY w.startTime DESC
    """)
    fun getExerciseHistory(exerciseId: String): Flow<List<Set>>

    @Query("""
        SELECT s.* FROM sets s
        JOIN workout_exercises we ON s.workoutExerciseId = we.id
        JOIN workouts w ON we.workoutId = w.id
        WHERE we.exerciseId = :exerciseId AND w.status = 'COMPLETED'
        ORDER BY w.startTime DESC LIMIT :limit
    """)
    suspend fun getExerciseHistoryLimited(exerciseId: String, limit: Int): List<Set>
}