package com.gymflow.app.data.repository

import com.gymflow.app.data.database.entity.Exercise
import com.gymflow.app.data.database.entity.MuscleGroup
import kotlinx.coroutines.flow.Flow

interface ExerciseRepository {

    fun getAll(): Flow<List<Exercise>>

    suspend fun getAllSync(): List<Exercise>

    fun getById(id: String): Flow<Exercise?>

    suspend fun getByIdSync(id: String): Exercise?

    fun getByMuscleGroup(muscleGroup: MuscleGroup): Flow<List<Exercise>>

    fun getByEquipment(equipment: com.gymflow.app.data.database.entity.Equipment): Flow<List<Exercise>>

    fun getByDifficulty(difficulty: com.gymflow.app.data.database.entity.Difficulty): Flow<List<Exercise>>

    fun getFavorites(): Flow<List<Exercise>>

    fun getCustomExercises(): Flow<List<Exercise>>

    fun searchByName(query: String): Flow<List<Exercise>>

    fun getFiltered(
        muscleGroup: MuscleGroup?,
        equipment: com.gymflow.app.data.database.entity.Equipment?,
        difficulty: com.gymflow.app.data.database.entity.Difficulty?,
        isHomeOnly: Boolean,
        isGymOnly: Boolean,
        favoritesOnly: Boolean
    ): Flow<List<Exercise>>

    suspend fun insert(exercise: Exercise): Long

    suspend fun insertAll(exercises: List<Exercise>): List<Long>

    suspend fun update(exercise: Exercise): Int

    suspend fun deleteCustomExercise(id: String): Int

    suspend fun getCount(): Int
}