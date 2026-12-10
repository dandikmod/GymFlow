package com.gymflow.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FoodDao {
    @Query("SELECT * FROM foods ORDER BY isCustom DESC, nameTr COLLATE NOCASE ASC")
    fun observeAll(): Flow<List<FoodEntity>>

    @Query("SELECT * FROM foods ORDER BY isCustom DESC, nameTr COLLATE NOCASE ASC")
    suspend fun getAll(): List<FoodEntity>

    @Query("SELECT * FROM foods WHERE id = :id")
    suspend fun getById(id: String): FoodEntity?

    @Query("SELECT COUNT(*) FROM foods")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: FoodEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<FoodEntity>)
}

@Dao
interface NutritionDao {
    @Query("SELECT * FROM nutrition_logs WHERE date = :date ORDER BY createdAt ASC")
    fun observeLogs(date: Long): Flow<List<NutritionLogEntity>>

    @Query("SELECT * FROM nutrition_logs WHERE date = :date ORDER BY createdAt ASC")
    suspend fun getLogs(date: Long): List<NutritionLogEntity>

    @Insert
    suspend fun insertLog(item: NutritionLogEntity): Long

    @Delete
    suspend fun deleteLog(item: NutritionLogEntity)

    @Query("SELECT * FROM nutrition_days WHERE date = :date")
    fun observeDay(date: Long): Flow<NutritionDayEntity?>

    @Query("SELECT * FROM nutrition_days WHERE date = :date")
    suspend fun getDay(date: Long): NutritionDayEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDay(item: NutritionDayEntity)

    @Query("DELETE FROM nutrition_logs")
    suspend fun clearLogs()

    @Query("DELETE FROM nutrition_days")
    suspend fun clearDays()
}
