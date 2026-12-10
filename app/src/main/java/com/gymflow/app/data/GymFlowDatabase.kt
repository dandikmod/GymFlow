package com.gymflow.app.data

import android.content.Context
import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.withTransaction
import org.json.JSONArray
import org.json.JSONObject

@Database(
    entities = [
        ProfileEntity::class,
        ExerciseEntity::class,
        WorkoutEntity::class,
        WorkoutExerciseEntity::class,
        SetEntity::class,
        ProgramEntity::class,
        ProgramDayEntity::class,
        ProgramExerciseEntity::class,
        FoodEntity::class,
        NutritionLogEntity::class,
        NutritionDayEntity::class
    ],
    version = 2,
    autoMigrations = [AutoMigration(from = 1, to = 2)],
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class GymFlowDatabase : RoomDatabase() {
    abstract fun profileDao(): ProfileDao
    abstract fun exerciseDao(): ExerciseDao
    abstract fun workoutDao(): WorkoutDao
    abstract fun workoutExerciseDao(): WorkoutExerciseDao
    abstract fun setDao(): SetDao
    abstract fun programDao(): ProgramDao
    abstract fun programDayDao(): ProgramDayDao
    abstract fun programExerciseDao(): ProgramExerciseDao
    abstract fun foodDao(): FoodDao
    abstract fun nutritionDao(): NutritionDao

    companion object {
        fun create(context: Context): GymFlowDatabase =
            Room.databaseBuilder(context, GymFlowDatabase::class.java, "gymflow.db")
                .fallbackToDestructiveMigration()
                .build()
    }
}

object ExerciseSeeder {

    suspend fun seedIfNeeded(context: Context, db: GymFlowDatabase) {
        if (db.exerciseDao().count() > 0) return
        val json = context.assets.open("seed/exercises.json").bufferedReader().use { it.readText() }
        val array = JSONArray(json)
        val items = buildList {
            for (i in 0 until array.length()) {
                runCatching { parse(array.getJSONObject(i)) }.getOrNull()?.let { add(it) }
            }
        }
        db.withTransaction {
            db.exerciseDao().upsertAll(items)
        }
    }

    private fun parse(o: JSONObject): ExerciseEntity = ExerciseEntity(
        id = o.getString("id"),
        nameTr = o.getString("nameTr"),
        nameEn = o.getString("nameEn"),
        muscle = MuscleGroup.valueOf(o.getString("muscle")),
        secondaryMuscles = o.optJSONArray("secondary")?.toStringList()?.mapNotNull {
            runCatching { MuscleGroup.valueOf(it) }.getOrNull()
        } ?: emptyList(),
        equipment = Equipment.valueOf(o.getString("equipment")),
        difficulty = Difficulty.valueOf(o.getString("difficulty")),
        descriptionTr = o.optString("descriptionTr"),
        descriptionEn = o.optString("descriptionEn"),
        instructionsTr = o.optJSONArray("instructionsTr")?.toStringList() ?: emptyList(),
        instructionsEn = o.optJSONArray("instructionsEn")?.toStringList() ?: emptyList(),
        breathingTr = o.optString("breathingTr"),
        breathingEn = o.optString("breathingEn"),
        mistakesTr = o.optJSONArray("mistakesTr")?.toStringList() ?: emptyList(),
        mistakesEn = o.optJSONArray("mistakesEn")?.toStringList() ?: emptyList(),
        safetyTr = o.optJSONArray("safetyTr")?.toStringList() ?: emptyList(),
        safetyEn = o.optJSONArray("safetyEn")?.toStringList() ?: emptyList(),
        startImage = o.optString("startImage"),
        endImage = o.optString("endImage"),
        alternativeIds = o.optJSONArray("alternatives")?.toStringList() ?: emptyList()
    )

    private fun JSONArray.toStringList(): List<String> =
        (0 until length()).mapNotNull { i -> optString(i).takeIf { it.isNotBlank() } }
}
