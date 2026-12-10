package com.gymflow.app.data

import android.content.Context
import androidx.room.withTransaction
import org.json.JSONArray
import org.json.JSONObject

object NutritionSeeder {

    suspend fun seedIfNeeded(context: Context, db: GymFlowDatabase) {
        if (db.foodDao().count() > 0) return
        val json = context.assets.open("nutrition/foods.json").bufferedReader().use { it.readText() }
        val array = JSONArray(json)
        val foods = buildList {
            for (i in 0 until array.length()) {
                runCatching { parse(array.getJSONObject(i)) }.getOrNull()?.let { add(it) }
            }
        }
        if (foods.isEmpty()) return
        db.withTransaction { db.foodDao().upsertAll(foods) }
    }

    private fun parse(o: JSONObject): FoodEntity = FoodEntity(
        id = o.getString("id"),
        nameTr = o.getString("nameTr"),
        nameEn = o.getString("nameEn"),
        category = FoodCategory.entries.firstOrNull { it.name == o.optString("category") }
            ?: FoodCategory.OTHER,
        kcalPer100 = o.optDouble("kcal", 0.0),
        proteinPer100 = o.optDouble("protein", 0.0),
        carbsPer100 = o.optDouble("carbs", 0.0),
        fatPer100 = o.optDouble("fat", 0.0),
        fiberPer100 = o.optDouble("fiber", 0.0),
        servingGrams = o.optDouble("serving", 100.0).takeIf { it > 0 } ?: 100.0
    )
}
