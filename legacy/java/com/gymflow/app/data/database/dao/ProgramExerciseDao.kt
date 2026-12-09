package com.gymflow.app.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.gymflow.app.data.database.entity.ProgramExercise
import kotlinx.coroutines.flow.Flow

@Dao
interface ProgramExerciseDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(exercise: ProgramExercise): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(exercises: List<ProgramExercise>): List<Long>

    @Update
    suspend fun update(exercise: ProgramExercise): Int

    @Query("SELECT * FROM program_exercises WHERE id = :id")
    fun getById(id: Long): Flow<ProgramExercise?>

    @Query("SELECT * FROM program_exercises WHERE programDayId = :programDayId ORDER BY orderIndex ASC")
    fun getByProgramDayId(programDayId: Long): Flow<List<ProgramExercise>>

    @Query("SELECT * FROM program_exercises WHERE programDayId = :programDayId ORDER BY orderIndex ASC")
    suspend fun getByProgramDayIdSync(programDayId: Long): List<ProgramExercise>

    @Query("DELETE FROM program_exercises WHERE programDayId = :programDayId")
    suspend fun deleteByProgramDayId(programDayId: Long): Int

    @Query("DELETE FROM program_exercises WHERE id = :id")
    suspend fun delete(id: Long): Int

    @Query("UPDATE program_exercises SET orderIndex = :orderIndex WHERE id = :id")
    suspend fun updateOrder(id: Long, orderIndex: Int): Int
}