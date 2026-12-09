package com.gymflow.app.data.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Entity(tableName = "user_profile")
@Serializable
data class UserProfile(
    @PrimaryKey val id: Int = 1,
    val name: String = "",
    val ageRange: AgeRange = AgeRange.AGE_18_25,
    val workoutLocation: WorkoutLocation = WorkoutLocation.GYM,
    val experienceLevel: ExperienceLevel = ExperienceLevel.BEGINNER,
    val goals: List<Goal> = emptyList(),
    val weeklyFrequency: Int = 3,
    val workoutDays: List<Int> = emptyList(), // 1-7 (Monday-Sunday)
    val sessionDuration: SessionDuration = SessionDuration.MIN_45,
    val availableEquipment: List<Equipment> = emptyList(),
    val currentExercises: List<String> = emptyList(),
    val preferredExercises: List<String> = emptyList(),
    val dislikedExercises: List<String> = emptyList(),
    val hasLimitations: Boolean = false,
    val limitationsDescription: String = "",
    val weightUnit: WeightUnit = WeightUnit.KG,
    val language: Language = Language.TURKISH,
    val theme: Theme = Theme.SYSTEM,
    val notificationsEnabled: Boolean = true,
    val reminderTime: String = "19:00",
    val onboardingCompleted: Boolean = false,
    val onboardingStep: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

enum class AgeRange(val minAge: Int, val maxAge: Int, val displayNameTr: String, val displayNameEn: String) {
    UNDER_18(0, 17, "18 Yaş Altı", "Under 18"),
    AGE_18_25(18, 25, "18-25", "18-25"),
    AGE_26_35(26, 35, "26-35", "26-35"),
    AGE_36_45(36, 45, "36-45", "36-45"),
    AGE_46_55(46, 55, "46-55", "46-55"),
    AGE_56_65(56, 65, "56-65", "56-65"),
    OVER_65(66, 100, "65+", "65+")
}

enum class WorkoutLocation(val displayNameTr: String, val displayNameEn: String) {
    GYM("Spor Salonu", "Gym"),
    HOME("Ev", "Home"),
    BOTH("Her İkisi", "Both")
}

enum class ExperienceLevel(val displayNameTr: String, val displayNameEn: String, val descriptionTr: String, val descriptionEn: String) {
    BEGINNER("Yeni Başlayan", "Beginner", "Spor yapmaya yeni başladım", "New to working out"),
    INTERMEDIATE("Orta Seviye", "Intermediate", "Düzenli spor yapıyorum", "Working out regularly"),
    ADVANCED("İleri Seviye", "Advanced", "Deneyimli sporcu", "Experienced athlete")
}

enum class Goal(val displayNameTr: String, val displayNameEn: String, val iconName: String) {
    BUILD_MUSCLE("Kas Geliştirme", "Build Muscle", "ic_muscle"),
    WEIGHT_MANAGEMENT("Kilo Yönetimi", "Weight Management", "ic_scale"),
    IMPROVE_CARDIO("Kondisyon Artırma", "Improve Cardio", "ic_heart"),
    IMPROVE_ENDURANCE("Dayanıklılık Geliştirme", "Improve Endurance", "ic_timer"),
    IMPROVE_FLEXIBILITY("Esneklik Kazanma", "Improve Flexibility", "ic_flexibility"),
    HEALTHY_HABITS("Sağlıklı Alışkanlıklar", "Healthy Habits", "ic_health")
}

enum class SessionDuration(val minutes: Int, val displayNameTr: String, val displayNameEn: String) {
    MIN_20(20, "20 Dakika", "20 min"),
    MIN_30(30, "30 Dakika", "30 min"),
    MIN_45(45, "45 Dakika", "45 min"),
    MIN_60(60, "60 Dakika", "60 min"),
    MIN_90(90, "90 Dakika", "90 min")
}

enum class Equipment(val displayNameTr: String, val displayNameEn: String, val iconName: String) {
    DUMBBELL("Dumbbell", "Dumbbell", "ic_dumbbell"),
    BARBELL("Barbell", "Barbell", "ic_barbell"),
    CABLE("Cable Makinesi", "Cable Machine", "ic_cable"),
    MACHINE("Makine", "Machine", "ic_machine"),
    BODYWEIGHT("Vücut Ağırlığı", "Bodyweight", "ic_bodyweight"),
    RESISTANCE_BAND("Direnç Bandı", "Resistance Band", "ic_band"),
    KETTLEBELL("Kettlebell", "Kettlebell", "ic_kettlebell"),
    NONE("Ekipmansız", "No Equipment", "ic_none")
}

enum class WeightUnit(val displayName: String, val symbol: String) {
    KG("Kilogram", "kg"),
    LB("Pound", "lb")
}

enum class Language(val code: String, val displayName: String) {
    TURKISH("tr", "Türkçe"),
    ENGLISH("en", "English")
}

enum class Theme(val displayNameTr: String, val displayNameEn: String) {
    LIGHT("Açık", "Light"),
    DARK("Koyu", "Dark"),
    SYSTEM("Sistem", "System")
}