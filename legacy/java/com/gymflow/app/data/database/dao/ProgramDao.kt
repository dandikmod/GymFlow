package com.gymflow.app.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.gymflow.app.data.database.entity.Program
import kotlinx.coroutines.flow.Flow

@Dao
interface ProgramDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(program: Program): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(programs: List<Program>): List<Long>

    @Update
    suspend fun update(program: Program): Int

    @Query("SELECT * FROM programs WHERE id = :id")
    fun getById(id: Long): Flow<Program?>

    @Query("SELECT * FROM programs WHERE id = :id")
    suspend fun getByIdSync(id: Long): Program?

    @Query("SELECT * FROM programs WHERE isActive = 1")
    fun getActiveProgram(): Flow<Program?>

    @Query("SELECT * FROM programs WHERE isActive = 1")
    suspend fun getActiveProgramSync(): Program?

    @Query("SELECT * FROM programs ORDER BY createdAt DESC")
    fun getAll(): Flow<List<Program>>

    @Query("SELECT * FROM programs WHERE isTemplate = 1 ORDER BY name ASC")
    fun getTemplates(): Flow<List<Program>>

    @Query("SELECT * FROM programs WHERE type = :type ORDER BY createdAt DESC")
    fun getByType(type: com.gymflow.app.data.database.entity.ProgramType): Flow<List<Program>>

    @Query("UPDATE programs SET isActive = 0 WHERE isActive = 1")
    suspend fun deactivateAll(): Int

    @Query("UPDATE programs SET isActive = :isActive WHERE id = :id")
    suspend fun setActive(id: Long, isActive: Boolean): Int

    @Query("DELETE FROM programs WHERE id = :id")
    suspend fun delete(id: Long): Int
}