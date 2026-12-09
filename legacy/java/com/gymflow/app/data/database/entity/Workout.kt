package com.gymflow.app.data.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Entity(tableName = "workouts")
@Serializable
data class Workout(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val programId: Long? = null,
    val programDayId: Long? = null,
    val name: String = "",
    val startTime: Long = System.currentTimeMillis(),
    val endTime: Long = 0,
    val duration: Long = 0, // in seconds
    val status: WorkoutStatus = WorkoutStatus.IN_PROGRESS,
    val totalSets: Int = 0,
    val completedSets: Int = 0,
    val totalVolume: Double = 0.0, // weight * reps
    val musclesWorked: List<MuscleGroup> = emptyList(),
    val notes: String = "",
    val rating: Int = 0, // 1-5
    val createdAt: Long = System.currentTimeMillis()
)

enum class WorkoutStatus(val displayNameTr: String, val displayNameEn: String) {
    IN_PROGRESS("Devam Ediyor", "In Progress"),
    COMPLETED("Tamamlandı", "Completed"),
    PAUSED("Duraklatıldı", "Paused"),
    CANCELLED("İptal Edildi", "Cancelled")
}

@Entity(tableName = "workout_exercises")
@Serializable
data class WorkoutExercise(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val workoutId: Long,
    val exerciseId: String,
    val exerciseNameTr: String,
    val exerciseNameEn: String,
    val orderIndex: Int,
    val targetSets: Int,
    val completedSets: Int = 0,
    val restTimeSeconds: Int = 90,
    val notes: String = "",
    val difficultyRating: Int = 0, // 1-10 RPE
    val muscleGroup: MuscleGroup,
    val isCompleted: Boolean = false
)

@Entity(tableName = "sets")
@Serializable
data class Set(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val workoutExerciseId: Long,
    val setNumber: Int,
    val reps: Int = 0,
    val weight: Double = 0.0,
    val weightUnit: WeightUnit = WeightUnit.KG,
    val isCompleted: Boolean = false,
    val isWarmup: Boolean = false,
    val rpe: Double = 0.0, // Rate of Perceived Exertion
    val restTimeSeconds: Int = 0,
    val completedAt: Long = 0
)

@Entity(tableName = "programs")
@Serializable
data class Program(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String = "",
    val description: String = "",
    val type: ProgramType = ProgramType.CUSTOM,
    val split: ProgramSplit = ProgramSplit.FULL_BODY,
    val daysPerWeek: Int = 3,
    val isActive: Boolean = false,
    val isTemplate: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

enum class ProgramType(val displayNameTr: String, val displayNameEn: String) {
    CUSTOM("Özel Program", "Custom Program"),
    GENERATED("Oluşturulan Program", "Generated Program"),
    TEMPLATE("Hazır Şablon", "Template")
}

enum class ProgramSplit(val displayNameTr: String, val displayNameEn: String, val descriptionTr: String, val descriptionEn: String) {
    FULL_BODY("Full Body", "Full Body", "Tüm vücut her seans", "Full body every session"),
    UPPER_LOWER("Upper/Lower", "Upper/Lower", "Üst/Alt vücut ayrımı", "Upper/Lower split"),
    PUSH_PULL_LEGS("Push/Pull/Legs", "Push/Pull/Legs", "İtme/Çekme/Bacak", "Push/Pull/Legs split"),
    UPPER_BODY("Üst Vücut", "Upper Body", "Sadece üst vücut", "Upper body only"),
    LOWER_BODY("Alt Vücut", "Lower Body", "Sadece alt vücut", "Lower body only"),
    HOME_BODYWEIGHT("Evde Vücut Ağırlığı", "Home Bodyweight", "Ekipmansız ev antrenmanı", "Bodyweight home workout"),
    HOME_DUMBBELL("Evde Dumbbell", "Home Dumbbell", "Dumbbell ile ev antrenmanı", "Dumbbell home workout"),
    CONDITIONING("Kondisyon", "Conditioning", "Kardiyo ve dayanıklılık", "Cardio and endurance"),
    MOBILITY("Hareketlilik", "Mobility", "Esneme ve mobilite", "Stretching and mobility")
}

@Entity(tableName = "program_days")
@Serializable
data class ProgramDay(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val programId: Long,
    val name: String = "",
    val dayOfWeek: Int = 1, // 1-7
    val orderIndex: Int,
    val isRestDay: Boolean = false,
    val notes: String = ""
)

@Entity(tableName = "program_exercises")
@Serializable
data class ProgramExercise(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val programDayId: Long,
    val exerciseId: String,
    val exerciseNameTr: String,
    val exerciseNameEn: String,
    val orderIndex: Int,
    val targetSets: Int,
    val targetReps: String = "8-12", // e.g., "8-12", "5x5"
    val restTimeSeconds: Int = 90,
    val notes: String = "",
    val isSuperset: Boolean = false,
    val supersetGroup: Int = 0
)

// Type converters for Room
class Converters {
    @androidx.room.TypeConverter
    fun fromMuscleGroupList(value: List<MuscleGroup>?): String? {
        return value?.joinToString(",") { it.name }
    }

    @androidx.room.TypeConverter
    fun toMuscleGroupList(value: String?): List<MuscleGroup> {
        return value?.split(",")?.map { MuscleGroup.valueOf(it.trim()) } ?: emptyList()
    }

    @androidx.room.TypeConverter
    fun fromStringList(value: List<String>?): String? {
        return value?.joinToString(",")
    }

    @androidx.room.TypeConverter
    fun toStringList(value: String?): List<String> {
        return value?.split(",")?.map { it.trim() } ?: emptyList()
    }

    @androidx.room.TypeConverter
    fun fromGoalList(value: List<Goal>?): String? {
        return value?.joinToString(",") { it.name }
    }

    @androidx.room.TypeConverter
    fun toGoalList(value: String?): List<Goal> {
        return value?.split(",")?.map { Goal.valueOf(it.trim()) } ?: emptyList()
    }

    @androidx.room.TypeConverter
    fun fromEquipmentList(value: List<Equipment>?): String? {
        return value?.joinToString(",") { it.name }
    }

    @androidx.room.TypeConverter
    fun toEquipmentList(value: String?): List<Equipment> {
        return value?.split(",")?.map { Equipment.valueOf(it.trim()) } ?: emptyList()
    }

    @androidx.room.TypeConverter
    fun fromIntList(value: List<Int>?): String? {
        return value?.joinToString(",")
    }

    @androidx.room.TypeConverter
    fun toIntList(value: String?): List<Int> {
        return value?.split(",")?.map { it.trim().toInt() } ?: emptyList()
    }
}