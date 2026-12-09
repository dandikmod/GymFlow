package com.gymflow.app.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.gymflow.app.data.database.entity.WorkoutExercise
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutExerciseDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(exercise: WorkoutExercise): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(exercises: List<WorkoutExercise>): List<Long>

    @Update
    suspend fun update(exercise: WorkoutExercise): Int

    @Query("SELECT * FROM workout_exercises WHERE id = :id")
    fun getById(id: Long): Flow<WorkoutExercise?>

    @Query("SELECT * FROM workout_exercises WHERE workoutId = :workoutId ORDER BY orderIndex ASC")
    fun getByWorkoutId(workoutId: Long): Flow<List<WorkoutExercise>>

    @Query("SELECT * FROM workout_exercises WHERE workoutId = :workoutId ORDER BY orderIndex ASC")
    suspend fun getByWorkoutIdSync(workoutId: Long): List<WorkoutExercise>

    @Query("UPDATE workout_exercises SET completedSets = :completedSets WHERE id = :id")
    suspend fun updateCompletedSets(id: Long, completedSets: Int): Int

    @Query("UPDATE workout_exercises SET isCompleted = :isCompleted WHERE id = :id")
    suspend fun setCompleted(id: Long, isCompleted: Boolean): Int

    @Query("UPDATE workout_exercises SET difficultyRating = :rating WHERE id = :id")
    suspend fun setDifficultyRating(id: Long, rating: Int): Int

    @Query("UPDATE workout_exercises SET notes = :notes WHERE id = :id")
    suspend fun setNotes(id: Long, notes: String): Int

    @Query("DELETE FROM workout_exercises WHERE workoutId = :workoutId")
    suspend fun deleteByWorkoutId(workoutId: Long): Int

    @Query("DELETE FROM workout_exercises WHERE id = :id")
    suspend fun delete(id: Long): Int
}