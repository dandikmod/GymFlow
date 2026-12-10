package com.gymflow.app.data

import kotlinx.coroutines.flow.Flow

/** All nutrition data stays inside the local Room database. */
class NutritionRepository(private val db: GymFlowDatabase) {

    val foods: Flow<List<FoodEntity>> = db.foodDao().observeAll()

    fun logs(date: Long): Flow<List<NutritionLogEntity>> = db.nutritionDao().observeLogs(date)
    fun day(date: Long): Flow<NutritionDayEntity?> = db.nutritionDao().observeDay(date)

    suspend fun logsOnce(date: Long): List<NutritionLogEntity> = db.nutritionDao().getLogs(date)
    suspend fun foodsOnce(): List<FoodEntity> = db.foodDao().getAll()

    suspend fun addLog(item: NutritionLogEntity): Long = db.nutritionDao().insertLog(item)

    suspend fun deleteLog(item: NutritionLogEntity) = db.nutritionDao().deleteLog(item)

    suspend fun setWater(date: Long, waterMl: Int) {
        db.nutritionDao().upsertDay(
            NutritionDayEntity(date = date, waterMl = waterMl.coerceIn(0, 10_000))
        )
    }

    suspend fun addCustomFood(food: FoodEntity) = db.foodDao().upsert(food)
}
