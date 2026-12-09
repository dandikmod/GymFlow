package com.gymflow.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/* ------------------------------------------------------------------ */
/* Enums shared by the database, the domain layer and the UI.          */
/* ------------------------------------------------------------------ */

enum class MuscleGroup(val tr: String, val en: String) {
    CHEST("Göğüs", "Chest"),
    BACK("Sırt", "Back"),
    SHOULDERS("Omuz", "Shoulders"),
    BICEPS("Biceps", "Biceps"),
    TRICEPS("Triceps", "Triceps"),
    FOREARMS("Ön Kol", "Forearms"),
    QUADRICEPS("Ön Bacak", "Quadriceps"),
    HAMSTRINGS("Arka Bacak", "Hamstrings"),
    CALVES("Baldır", "Calves"),
    GLUTES("Kalça", "Glutes"),
    ABS("Karın", "Abs"),
    CARDIO("Kardiyo", "Cardio"),
    STRETCHING("Esneme", "Stretching"),
    FULL_BODY("Tüm Vücut", "Full Body")
}

enum class Equipment(val tr: String, val en: String) {
    DUMBBELL("Dumbbell", "Dumbbell"),
    BARBELL("Barbell", "Barbell"),
    CABLE("Cable", "Cable"),
    MACHINE("Makine", "Machine"),
    BODYWEIGHT("Vücut Ağırlığı", "Bodyweight"),
    RESISTANCE_BAND("Direnç Bandı", "Resistance Band"),
    KETTLEBELL("Kettlebell", "Kettlebell"),
    NONE("Ekipmansız", "No Equipment")
}

enum class Difficulty(val tr: String, val en: String) {
    BEGINNER("Başlangıç", "Beginner"),
    INTERMEDIATE("Orta", "Intermediate"),
    ADVANCED("İleri", "Advanced")
}

enum class Goal(val tr: String, val en: String) {
    BUILD_MUSCLE("Kaslarını güçlendirmek", "Build muscle"),
    WEIGHT_MANAGEMENT("Kilo yönetimi", "Weight management"),
    IMPROVE_CARDIO("Kondisyon artırmak", "Improve cardio"),
    IMPROVE_ENDURANCE("Dayanıklılık geliştirmek", "Improve endurance"),
    IMPROVE_FLEXIBILITY("Esneklik kazanmak", "Improve flexibility"),
    HEALTHY_HABITS("Sağlıklı ve düzenli spor", "Healthy, consistent exercise")
}

enum class ExperienceLevel(val tr: String, val en: String) {
    BEGINNER("Yeni başlayan", "Beginner"),
    INTERMEDIATE("Orta seviye", "Intermediate"),
    ADVANCED("İleri seviye", "Advanced")
}

enum class WorkoutLocation(val tr: String, val en: String) {
    GYM("Spor salonunda", "At the gym"),
    HOME("Evde", "At home"),
    BOTH("Her ikisinde", "Both")
}

enum class AgeRange(val tr: String, val en: String, val minor: Boolean = false) {
    UNDER_18("18 yaş altı", "Under 18", true),
    AGE_18_25("18-25", "18-25"),
    AGE_26_35("26-35", "26-35"),
    AGE_36_45("36-45", "36-45"),
    AGE_46_55("46-55", "46-55"),
    AGE_56_65("56-65", "56-65"),
    OVER_65("65+", "65+")
}

enum class WeightUnit(val tr: String, val symbol: String) {
    KG("Kilogram", "kg"),
    LB("Pound", "lb")
}

const val POUNDS_PER_KILOGRAM = 2.2046226218

/** Normalises a stored weight to kilograms, the canonical unit for volume. */
fun WeightUnit.toKilograms(value: Double): Double =
    if (this == WeightUnit.LB) value / POUNDS_PER_KILOGRAM else value

enum class AppLanguage(val code: String, val label: String) {
    TR("tr", "Türkçe"),
    EN("en", "English")
}

enum class AppTheme(val tr: String, val en: String) {
    LIGHT("Açık", "Light"),
    DARK("Koyu", "Dark"),
    SYSTEM("Sistem", "System")
}

enum class SplitType(val tr: String, val en: String) {
    FULL_BODY("Full Body", "Full Body"),
    UPPER_LOWER("Upper / Lower", "Upper / Lower"),
    PUSH_PULL_LEGS("Push / Pull / Legs", "Push / Pull / Legs"),
    HOME_BODYWEIGHT("Evde Vücut Ağırlığı", "Home Bodyweight"),
    HOME_DUMBBELL("Evde Dumbbell", "Home Dumbbell"),
    CONDITIONING("Kondisyon", "Conditioning"),
    MOBILITY("Hareketlilik", "Mobility"),
    CUSTOM("Özel Program", "Custom Program")
}

enum class ProgramKind(val tr: String, val en: String) {
    GENERATED("Oluşturulan", "Generated"),
    CUSTOM("Özel", "Custom"),
    TEMPLATE("Şablon", "Template")
}

enum class WorkoutStatus(val tr: String, val en: String) {
    IN_PROGRESS("Devam ediyor", "In progress"),
    COMPLETED("Tamamlandı", "Completed"),
    CANCELLED("İptal edildi", "Cancelled")
}

/* ------------------------------------------------------------------ */
/* Room entities                                                      */
/* ------------------------------------------------------------------ */

@Entity(tableName = "profile")
data class ProfileEntity(
    @PrimaryKey val id: Int = 1,
    val name: String = "",
    val ageRange: AgeRange = AgeRange.AGE_18_25,
    val location: WorkoutLocation = WorkoutLocation.GYM,
    val experience: ExperienceLevel = ExperienceLevel.BEGINNER,
    val goals: List<Goal> = emptyList(),
    val weeklyFrequency: Int = 3,
    val workoutDays: List<Int> = emptyList(), // 1 = Monday ... 7 = Sunday
    val sessionMinutes: Int = 45,
    val equipment: List<Equipment> = emptyList(),
    val preferredExerciseIds: List<String> = emptyList(),
    val dislikedExerciseIds: List<String> = emptyList(),
    val hasLimitations: Boolean = false,
    val limitations: String = "",
    val language: AppLanguage = AppLanguage.TR,
    val theme: AppTheme = AppTheme.SYSTEM,
    val weightUnit: WeightUnit = WeightUnit.KG,
    val notificationsEnabled: Boolean = true,
    val reminderHour: Int = 19,
    val reminderMinute: Int = 0,
    val onboardingDone: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
) {
    val isMinor: Boolean get() = ageRange.minor
}

@Entity(tableName = "exercises")
data class ExerciseEntity(
    @PrimaryKey val id: String,
    val nameTr: String,
    val nameEn: String,
    val muscle: MuscleGroup,
    val secondaryMuscles: List<MuscleGroup> = emptyList(),
    val equipment: Equipment,
    val difficulty: Difficulty,
    val descriptionTr: String = "",
    val descriptionEn: String = "",
    val instructionsTr: List<String> = emptyList(),
    val instructionsEn: List<String> = emptyList(),
    val breathingTr: String = "",
    val breathingEn: String = "",
    val mistakesTr: List<String> = emptyList(),
    val mistakesEn: List<String> = emptyList(),
    val safetyTr: List<String> = emptyList(),
    val safetyEn: List<String> = emptyList(),
    val startImage: String = "",
    val endImage: String = "",
    val alternativeIds: List<String> = emptyList(),
    val isFavorite: Boolean = false,
    val isCustom: Boolean = false,
    val personalNote: String = "",
    val customImageUri: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "workouts")
data class WorkoutEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val programId: Long? = null,
    val programDayId: Long? = null,
    val startTime: Long = System.currentTimeMillis(),
    val endTime: Long = 0,
    val durationSeconds: Long = 0,
    val status: WorkoutStatus = WorkoutStatus.IN_PROGRESS,
    val totalSets: Int = 0,
    val completedSets: Int = 0,
    val totalVolume: Double = 0.0,
    val muscles: List<MuscleGroup> = emptyList(),
    val notes: String = "",
    val rating: Int = 0,
    val estimatedMinutes: Int = 45
)

@Entity(tableName = "workout_exercises")
data class WorkoutExerciseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val workoutId: Long,
    val exerciseId: String,
    val nameTr: String,
    val nameEn: String,
    val muscle: MuscleGroup,
    val orderIndex: Int,
    val targetSets: Int,
    val restSeconds: Int = 90,
    val targetReps: String = "8-12",
    val notes: String = "",
    val difficultyRating: Int = 0,
    val isCompleted: Boolean = false,
    val stoppedForPain: Boolean = false
)

@Entity(tableName = "workout_sets")
data class SetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val workoutExerciseId: Long,
    val setNumber: Int,
    val reps: Int = 0,
    val weight: Double = 0.0,
    val unit: WeightUnit = WeightUnit.KG,
    val isCompleted: Boolean = false,
    val rpe: Double = 0.0,
    val restSeconds: Int = 0,
    val completedAt: Long = 0
)

@Entity(tableName = "programs")
data class ProgramEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val description: String = "",
    val kind: ProgramKind = ProgramKind.GENERATED,
    val split: SplitType = SplitType.FULL_BODY,
    val daysPerWeek: Int = 3,
    val isActive: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "program_days")
data class ProgramDayEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val programId: Long,
    val nameTr: String,
    val nameEn: String,
    val dayOfWeek: Int = 1,
    val orderIndex: Int,
    val isRestDay: Boolean = false
)

@Entity(tableName = "program_exercises")
data class ProgramExerciseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val programDayId: Long,
    val exerciseId: String,
    val nameTr: String,
    val nameEn: String,
    val muscle: MuscleGroup,
    val orderIndex: Int,
    val targetSets: Int,
    val targetReps: String = "8-12",
    val restSeconds: Int = 90,
    val notes: String = ""
)
