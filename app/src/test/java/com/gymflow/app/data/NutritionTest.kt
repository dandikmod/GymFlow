package com.gymflow.app.data

import org.json.JSONArray
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class NutritionTest {

    @Test
    fun macrosScaleWithGrams() {
        val food = FoodEntity(
            id = "test",
            nameTr = "Test",
            nameEn = "Test",
            category = FoodCategory.PROTEIN,
            kcalPer100 = 200.0,
            proteinPer100 = 20.0,
            carbsPer100 = 10.0,
            fatPer100 = 5.0,
            fiberPer100 = 2.0
        )

        val half = food.macrosFor(50.0)
        assertEquals(100.0, half.kcal, 0.001)
        assertEquals(10.0, half.protein, 0.001)
        assertEquals(5.0, half.carbs, 0.001)
        assertEquals(2.5, half.fat, 0.001)
        assertEquals(1.0, half.fiber, 0.001)

        val full = food.macrosFor(100.0)
        assertEquals(200.0, full.kcal, 0.001)

        // Negative amounts must never produce negative macros.
        assertEquals(0.0, food.macrosFor(-40.0).kcal, 0.0)
    }

    @Test
    fun bundledFoodDatabaseIsValid() {
        val file = File("src/main/assets/nutrition/foods.json")
        assertTrue("foods.json is missing", file.exists())

        val array = JSONArray(file.readText())
        assertTrue("expected at least 100 foods, found ${array.length()}", array.length() >= 100)

        val validCategories = FoodCategory.entries.map { it.name }.toSet()
        val ids = mutableSetOf<String>()
        for (i in 0 until array.length()) {
            val item = array.getJSONObject(i)
            val id = item.getString("id")
            assertTrue("duplicate food id: $id", ids.add(id))
            assertTrue("empty Turkish name for $id", item.getString("nameTr").isNotBlank())
            assertTrue("empty English name for $id", item.getString("nameEn").isNotBlank())
            assertTrue(
                "unknown category for $id: ${item.getString("category")}",
                item.getString("category") in validCategories
            )
            assertTrue("invalid kcal for $id", item.getDouble("kcal") >= 0.0)
            assertTrue("invalid serving for $id", item.getDouble("serving") > 0.0)
        }
    }
}
