package com.gymflow.app.data.repository

import com.gymflow.app.data.database.entity.Program
import com.gymflow.app.data.database.entity.ProgramDay
import com.gymflow.app.data.database.entity.ProgramExercise
import kotlinx.coroutines.flow.Flow

interface ProgramRepository {

    // Program
    suspend fun insert(program: Program): Long

    suspend fun update(program: Program): Int

    fun getById(id: Long): Flow<Program?>

    suspend fun getByIdSync(id: Long): Program?

    fun getActiveProgram(): Flow<Program?>

    suspend fun getActiveProgramSync(): Program?

    fun getAll(): Flow<List<Program>>

    fun getTemplates(): Flow<List<Program>>

    fun getByType(type: com.gymflow.app.data.database.entity.ProgramType): Flow<List<Program>>

    suspend fun setActive(id: Long, isActive: Boolean): Int

    suspend fun deactivateAll(): Int

    suspend fun delete(id: Long): Int

    // ProgramDay
    suspend fun insertDay(day: ProgramDay): Long

    suspend fun insertDays(days: List<ProgramDay>): List<Long>

    suspend fun updateDay(day: ProgramDay): Int

    fun getDaysByProgramId(programId: Long): Flow<List<ProgramDay>>

    suspend fun getDaysByProgramIdSync(programId: Long): List<ProgramDay>

    suspend fun getDayByProgramIdAndDayOfWeek(programId: Long, dayOfWeek: Int): ProgramDay?

    suspend fun deleteDaysByProgramId(programId: Long): Int

    suspend fun deleteDay(id: Long): Int

    // ProgramExercise
    suspend fun insertExercise(exercise: ProgramExercise): Long

    suspend fun insertExercises(exercises: List<ProgramExercise>): List<Long>

    suspend fun updateExercise(exercise: ProgramExercise): Int

    fun getExercisesByProgramDayId(programDayId: Long): Flow<List<ProgramExercise>>

    suspend fun getExercisesByProgramDayIdSync(programDayId: Long): List<ProgramExercise>

    suspend fun deleteExercisesByProgramDayId(programDayId: Long): Int

    suspend fun deleteExercise(id: Long): Int

    suspend fun updateExerciseOrder(id: Long, orderIndex: Int): Int
}