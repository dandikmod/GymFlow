package com.gymflow.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class MealType(val tr: String, val en: String) {
    BREAKFAST("Kahvaltı", "Breakfast"),
    LUNCH("Öğle", "Lunch"),
    DINNER("Akşam", "Dinner"),
    SNACK("Ara Öğün", "Snack")
}

enum class FoodCategory(val tr: String, val en: String) {
    PROTEIN("Protein", "Protein"),
    CARB("Karbonhidrat", "Carbs"),
    VEGETABLE("Sebze", "Vegetables"),
    FRUIT("Meyve", "Fruit"),
    DAIRY("Süt Ürünleri", "Dairy"),
    FAT("Sağlıklı Yağ", "Healthy fats"),
    DRINK("İçecek", "Drinks"),
    SNACK("Atıştırmalık", "Snacks"),
    OTHER("Diğer", "Other")
}

data class NutritionGoals(
    val calories: Int = 2200,
    val proteinGrams: Int = 140,
    val carbsGrams: Int = 240,
    val fatGrams: Int = 73,
    val waterMl: Int = 2500
)

@Entity(tableName = "foods")
data class FoodEntity(
    @PrimaryKey val id: String,
    val nameTr: String,
    val nameEn: String,
    val category: FoodCategory,
    val kcalPer100: Double,
    val proteinPer100: Double,
    val carbsPer100: Double,
    val fatPer100: Double,
    val fiberPer100: Double = 0.0,
    val servingGrams: Double = 100.0,
    val isCustom: Boolean = false
)

@Entity(tableName = "nutrition_logs")
data class NutritionLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: Long,
    val meal: MealType,
    val foodId: String? = null,
    val nameTr: String,
    val nameEn: String,
    val grams: Double,
    val kcal: Double,
    val protein: Double,
    val carbs: Double,
    val fat: Double,
    val fiber: Double = 0.0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "nutrition_days")
data class NutritionDayEntity(
    @PrimaryKey val date: Long,
    val waterMl: Int = 0
)

data class MacroSnapshot(
    val kcal: Double,
    val protein: Double,
    val carbs: Double,
    val fat: Double,
    val fiber: Double
)

fun FoodEntity.macrosFor(grams: Double): MacroSnapshot {
    val factor = grams.coerceAtLeast(0.0) / 100.0
    return MacroSnapshot(
        kcal = kcalPer100 * factor,
        protein = proteinPer100 * factor,
        carbs = carbsPer100 * factor,
        fat = fatPer100 * factor,
        fiber = fiberPer100 * factor
    )
}
