package com.gymflow.app.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.gymflow.app.data.database.entity.ProgramDay
import kotlinx.coroutines.flow.Flow

@Dao
interface ProgramDayDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(day: ProgramDay): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(days: List<ProgramDay>): List<Long>

    @Update
    suspend fun update(day: ProgramDay): Int

    @Query("SELECT * FROM program_days WHERE id = :id")
    fun getById(id: Long): Flow<ProgramDay?>

    @Query("SELECT * FROM program_days WHERE programId = :programId ORDER BY orderIndex ASC")
    fun getByProgramId(programId: Long): Flow<List<ProgramDay>>

    @Query("SELECT * FROM program_days WHERE programId = :programId ORDER BY orderIndex ASC")
    suspend fun getByProgramIdSync(programId: Long): List<ProgramDay>

    @Query("SELECT * FROM program_days WHERE programId = :programId AND dayOfWeek = :dayOfWeek")
    suspend fun getByProgramIdAndDayOfWeek(programId: Long, dayOfWeek: Int): ProgramDay?

    @Query("DELETE FROM program_days WHERE programId = :programId")
    suspend fun deleteByProgramId(programId: Long): Int

    @Query("DELETE FROM program_days WHERE id = :id")
    suspend fun delete(id: Long): Int
}