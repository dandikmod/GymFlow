package com.gymflow.app.data.repository

import com.gymflow.app.data.database.dao.ProgramDao
import com.gymflow.app.data.database.dao.ProgramDayDao
import com.gymflow.app.data.database.dao.ProgramExerciseDao
import com.gymflow.app.data.database.entity.Program
import com.gymflow.app.data.database.entity.ProgramDay
import com.gymflow.app.data.database.entity.ProgramExercise
import kotlinx.coroutines.flow.Flow

class ProgramRepositoryImpl(
    private val programDao: ProgramDao,
    private val programDayDao: ProgramDayDao,
    private val programExerciseDao: ProgramExerciseDao
) : ProgramRepository {

    // Program
    override suspend fun insert(program: Program): Long = programDao.insert(program)

    override suspend fun update(program: Program): Int = programDao.update(program)

    override fun getById(id: Long): Flow<Program?> = programDao.getById(id)

    override suspend fun getByIdSync(id: Long): Program? = programDao.getByIdSync(id)

    override fun getActiveProgram(): Flow<Program?> = programDao.getActiveProgram()

    override suspend fun getActiveProgramSync(): Program? = programDao.getActiveProgramSync()

    override fun getAll(): Flow<List<Program>> = programDao.getAll()

    override fun getTemplates(): Flow<List<Program>> = programDao.getTemplates()

    override fun getByType(type: com.gymflow.app.data.database.entity.ProgramType): Flow<List<Program>> =
        programDao.getByType(type)

    override suspend fun setActive(id: Long, isActive: Boolean): Int {
        if (isActive) {
            programDao.deactivateAll()
        }
        return programDao.setActive(id, isActive)
    }

    override suspend fun deactivateAll(): Int = programDao.deactivateAll()

    override suspend fun delete(id: Long): Int = programDao.delete(id)

    // ProgramDay
    override suspend fun insertDay(day: ProgramDay): Long = programDayDao.insert(day)

    override suspend fun insertDays(days: List<ProgramDay>): List<Long> = programDayDao.insertAll(days)

    override suspend fun updateDay(day: ProgramDay): Int = programDayDao.update(day)

    override fun getDaysByProgramId(programId: Long): Flow<List<ProgramDay>> = programDayDao.getByProgramId(programId)

    override suspend fun getDaysByProgramIdSync(programId: Long): List<ProgramDay> = programDayDao.getByProgramIdSync(programId)

    override suspend fun getDayByProgramIdAndDayOfWeek(programId: Long, dayOfWeek: Int): ProgramDay? =
        programDayDao.getByProgramIdAndDayOfWeek(programId, dayOfWeek)

    override suspend fun deleteDaysByProgramId(programId: Long): Int = programDayDao.deleteByProgramId(programId)

    override suspend fun deleteDay(id: Long): Int = programDayDao.delete(id)

    // ProgramExercise
    override suspend fun insertExercise(exercise: ProgramExercise): Long = programExerciseDao.insert(exercise)

    override suspend fun insertExercises(exercises: List<ProgramExercise>): List<Long> = programExerciseDao.insertAll(exercises)

    override suspend fun updateExercise(exercise: ProgramExercise): Int = programExerciseDao.update(exercise)

    override fun getExercisesByProgramDayId(programDayId: Long): Flow<List<ProgramExercise>> =
        programExerciseDao.getByProgramDayId(programDayId)

    override suspend fun getExercisesByProgramDayIdSync(programDayId: Long): List<ProgramExercise> =
        programExerciseDao.getByProgramDayIdSync(programDayId)

    override suspend fun deleteExercisesByProgramDayId(programDayId: Long): Int =
        programExerciseDao.deleteByProgramDayId(programDayId)

    override suspend fun deleteExercise(id: Long): Int = programExerciseDao.delete(id)

    override suspend fun updateExerciseOrder(id: Long, orderIndex: Int): Int =
        programExerciseDao.updateOrder(id, orderIndex)
}