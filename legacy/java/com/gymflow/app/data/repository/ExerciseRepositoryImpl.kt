package com.gymflow.app.data.repository

import com.gymflow.app.data.database.dao.ExerciseDao
import com.gymflow.app.data.database.entity.Exercise
import com.gymflow.app.data.database.entity.MuscleGroup
import kotlinx.coroutines.flow.Flow

class ExerciseRepositoryImpl(
    private val exerciseDao: ExerciseDao
) : ExerciseRepository {

    override fun getAll(): Flow<List<Exercise>> = exerciseDao.getAll()

    override suspend fun getAllSync(): List<Exercise> = exerciseDao.getAllSync()

    override fun getById(id: String): Flow<Exercise?> = exerciseDao.getById(id)

    override suspend fun getByIdSync(id: String): Exercise? = exerciseDao.getByIdSync(id)

    override fun getByMuscleGroup(muscleGroup: MuscleGroup): Flow<List<Exercise>> =
        exerciseDao.getByMuscleGroup(muscleGroup)

    override fun getByEquipment(equipment: com.gymflow.app.data.database.entity.Equipment): Flow<List<Exercise>> =
        exerciseDao.getByEquipment(equipment)

    override fun getByDifficulty(difficulty: com.gymflow.app.data.database.entity.Difficulty): Flow<List<Exercise>> =
        exerciseDao.getByDifficulty(difficulty)

    override fun getFavorites(): Flow<List<Exercise>> = exerciseDao.getFavorites()

    override fun getCustomExercises(): Flow<List<Exercise>> = exerciseDao.getCustomExercises()

    override fun searchByName(query: String): Flow<List<Exercise>> = exerciseDao.searchByName(query)

    override fun getFiltered(
        muscleGroup: MuscleGroup?,
        equipment: com.gymflow.app.data.database.entity.Equipment?,
        difficulty: com.gymflow.app.data.database.entity.Difficulty?,
        isHomeOnly: Boolean,
        isGymOnly: Boolean,
        favoritesOnly: Boolean
    ): Flow<List<Exercise>> = exerciseDao.getFiltered(
        muscleGroup, equipment, difficulty, isHomeOnly, isGymOnly, favoritesOnly
    )

    override suspend fun insert(exercise: Exercise): Long = exerciseDao.insert(exercise)

    override suspend fun insertAll(exercises: List<Exercise>): List<Long> = exerciseDao.insertAll(exercises)

    override suspend fun update(exercise: Exercise): Int = exerciseDao.update(exercise)

    override suspend fun deleteCustomExercise(id: String): Int = exerciseDao.deleteCustomExercise(id)

    override suspend fun getCount(): Int = exerciseDao.getCount()
}