package com.gymflow.app.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.gymflow.app.data.database.entity.Workout
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(workout: Workout): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(workouts: List<Workout>): List<Long>

    @Update
    suspend fun update(workout: Workout): Int

    @Query("SELECT * FROM workouts WHERE id = :id")
    fun getById(id: Long): Flow<Workout?>

    @Query("SELECT * FROM workouts WHERE id = :id")
    suspend fun getByIdSync(id: Long): Workout?

    @Query("SELECT * FROM workouts ORDER BY startTime DESC")
    fun getAll(): Flow<List<Workout>>

    @Query("SELECT * FROM workouts ORDER BY startTime DESC LIMIT :limit")
    suspend fun getRecent(limit: Int): List<Workout>

    @Query("SELECT * FROM workouts WHERE status = :status ORDER BY startTime DESC")
    fun getByStatus(status: com.gymflow.app.data.database.entity.WorkoutStatus): Flow<List<Workout>>

    @Query("SELECT * FROM workouts WHERE programId = :programId ORDER BY startTime DESC")
    fun getByProgramId(programId: Long): Flow<List<Workout>>

    @Query("SELECT * FROM workouts WHERE date(startTime/1000, 'unixepoch') = date(:date/1000, 'unixepoch') ORDER BY startTime DESC")
    fun getByDate(date: Long): Flow<List<Workout>>

    @Query("SELECT * FROM workouts WHERE startTime >= :startTime AND startTime <= :endTime ORDER BY startTime DESC")
    fun getByDateRange(startTime: Long, endTime: Long): Flow<List<Workout>>

    @Query("SELECT COUNT(*) FROM workouts WHERE status = 'COMPLETED'")
    suspend fun getCompletedCount(): Int

    @Query("SELECT SUM(duration) FROM workouts WHERE status = 'COMPLETED'")
    suspend fun getTotalDuration(): Long

    @Query("SELECT * FROM workouts WHERE status = 'IN_PROGRESS' ORDER BY startTime DESC LIMIT 1")
    suspend fun getActiveWorkout(): Workout?

    @Query("DELETE FROM workouts WHERE id = :id")
    suspend fun delete(id: Long): Int
}