package com.gymflow.app.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.gymflow.app.data.database.entity.Exercise
import com.gymflow.app.data.database.entity.MuscleGroup
import kotlinx.coroutines.flow.Flow

@Dao
interface ExerciseDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(exercises: List<Exercise>): List<Long>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(exercise: Exercise): Long

    @Update
    suspend fun update(exercise: Exercise): Int

    @Query("SELECT * FROM exercises WHERE id = :id")
    fun getById(id: String): Flow<Exercise?>

    @Query("SELECT * FROM exercises WHERE id = :id")
    suspend fun getByIdSync(id: String): Exercise?

    @Query("SELECT * FROM exercises ORDER BY nameTr ASC")
    fun getAll(): Flow<List<Exercise>>

    @Query("SELECT * FROM exercises ORDER BY nameTr ASC")
    suspend fun getAllSync(): List<Exercise>

    @Query("SELECT * FROM exercises WHERE muscleGroup = :muscleGroup ORDER BY nameTr ASC")
    fun getByMuscleGroup(muscleGroup: MuscleGroup): Flow<List<Exercise>>

    @Query("SELECT * FROM exercises WHERE equipment = :equipment ORDER BY nameTr ASC")
    fun getByEquipment(equipment: com.gymflow.app.data.database.entity.Equipment): Flow<List<Exercise>>

    @Query("SELECT * FROM exercises WHERE difficulty = :difficulty ORDER BY nameTr ASC")
    fun getByDifficulty(difficulty: com.gymflow.app.data.database.entity.Difficulty): Flow<List<Exercise>>

    @Query("SELECT * FROM exercises WHERE isFavorite = 1 ORDER BY nameTr ASC")
    fun getFavorites(): Flow<List<Exercise>>

    @Query("SELECT * FROM exercises WHERE isCustom = 1 ORDER BY nameTr ASC")
    fun getCustomExercises(): Flow<List<Exercise>>

    @Query("SELECT * FROM exercises WHERE (nameTr LIKE '%' || :query || '%' OR nameEn LIKE '%' || :query || '%') ORDER BY nameTr ASC")
    fun searchByName(query: String): Flow<List<Exercise>>

    @Query("""
        SELECT * FROM exercises
        WHERE (:muscleGroup IS NULL OR muscleGroup = :muscleGroup)
        AND (:equipment IS NULL OR equipment = :equipment)
        AND (:difficulty IS NULL OR difficulty = :difficulty)
        AND (:isHomeOnly = 0 OR equipment IN (com.gymflow.app.data.database.entity.Equipment.BODYWEIGHT, com.gymflow.app.data.database.entity.Equipment.RESISTANCE_BAND, com.gymflow.app.data.database.entity.Equipment.NONE))
        AND (:isGymOnly = 0 OR equipment NOT IN (com.gymflow.app.data.database.entity.Equipment.BODYWEIGHT, com.gymflow.app.data.database.entity.Equipment.RESISTANCE_BAND, com.gymflow.app.data.database.entity.Equipment.NONE))
        AND (:favoritesOnly = 0 OR isFavorite = 1)
        ORDER BY nameTr ASC
    """)
    fun getFiltered(
        muscleGroup: MuscleGroup?,
        equipment: com.gymflow.app.data.database.entity.Equipment?,
        difficulty: com.gymflow.app.data.database.entity.Difficulty?,
        isHomeOnly: Boolean,
        isGymOnly: Boolean,
        favoritesOnly: Boolean
    ): Flow<List<Exercise>>

    @Query("SELECT COUNT(*) FROM exercises")
    suspend fun getCount(): Int

    @Query("DELETE FROM exercises WHERE isCustom = 1 AND id = :id")
    suspend fun deleteCustomExercise(id: String): Int
}