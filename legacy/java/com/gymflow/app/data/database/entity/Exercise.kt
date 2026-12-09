package com.gymflow.app.data.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Entity(tableName = "exercises")
@Serializable
data class Exercise(
    @PrimaryKey val id: String,
    val nameTr: String,
    val nameEn: String,
    val muscleGroup: MuscleGroup,
    val secondaryMuscleGroups: List<MuscleGroup> = emptyList(),
    val equipment: Equipment,
    val difficulty: Difficulty,
    val descriptionTr: String,
    val descriptionEn: String,
    val instructionsTr: List<String>,
    val instructionsEn: List<String>,
    val breathingTr: String,
    val breathingEn: String,
    val commonMistakesTr: List<String>,
    val commonMistakesEn: List<String>,
    val safetyWarningsTr: List<String>,
    val safetyWarningsEn: List<String>,
    val startImageUrl: String = "",
    val endImageUrl: String = "",
    val gifUrl: String = "",
    val anatomyImageUrl: String = "",
    val alternativeExerciseIds: List<String> = emptyList(),
    val isFavorite: Boolean = false,
    val isCustom: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

enum class MuscleGroup(val displayNameTr: String, val displayNameEn: String, val color: Int) {
    CHEST("Göğüs", "Chest", 0xFFE57373),
    BACK("Sırt", "Back", 0xFF64B5F6),
    SHOULDERS("Omuz", "Shoulders", 0xFF81C784),
    BICEPS("Biceps", "Biceps", 0xFFFFB74D),
    TRICEPS("Triceps", "Triceps", 0xFFBA68C8),
    FOREARMS("Ön Kol", "Forearms", 0xFFD4E157),
    QUADRICEPS("Ön Bacak", "Quadriceps", 0xFF4DB6AC),
    HAMSTRINGS("Arka Bacak", "Hamstrings", 0xFFF06292),
    CALVES("Baldır", "Calves", 0xFF7986CB),
    GLUTES("Kalça", "Glutes", 0xFFAED581),
    ABS("Karın", "Abs", 0xFFFF8A65),
    CARDIO("Kardiyo", "Cardio", 0xFF4DD0E1),
    STRETCHING("Esneme", "Stretching", 0xFFB39DDB),
    FULL_BODY("Tüm Vücut", "Full Body", 0xFF90A4AE)
}

enum class Difficulty(val level: Int, val displayNameTr: String, val displayNameEn: String) {
    BEGINNER(1, "Başlangıç", "Beginner"),
    INTERMEDIATE(2, "Orta", "Intermediate"),
    ADVANCED(3, "İleri", "Advanced")
}

// Extension functions for display names
fun MuscleGroup.getDisplayName(language: Language): String = when (language) {
    Language.TURKISH -> displayNameTr
    Language.ENGLISH -> displayNameEn
}

fun Goal.getDisplayName(language: Language): String = when (language) {
    Language.TURKISH -> displayNameTr
    Language.ENGLISH -> displayNameEn
}

fun Equipment.getDisplayName(language: Language): String = when (language) {
    Language.TURKISH -> displayNameTr
    Language.ENGLISH -> displayNameEn
}

fun ExperienceLevel.getDisplayName(language: Language): String = when (language) {
    Language.TURKISH -> displayNameTr
    Language.ENGLISH -> displayNameEn
}

fun ExperienceLevel.getDescription(language: Language): String = when (language) {
    Language.TURKISH -> descriptionTr
    Language.ENGLISH -> descriptionEn
}

fun SessionDuration.getDisplayName(language: Language): String = when (language) {
    Language.TURKISH -> displayNameTr
    Language.ENGLISH -> displayNameEn
}

fun WorkoutLocation.getDisplayName(language: Language): String = when (language) {
    Language.TURKISH -> displayNameTr
    Language.ENGLISH -> displayNameEn
}

fun Difficulty.getDisplayName(language: Language): String = when (language) {
    Language.TURKISH -> displayNameTr
    Language.ENGLISH -> displayNameEn
}

fun AgeRange.getDisplayName(language: Language): String = when (language) {
    Language.TURKISH -> displayNameTr
    Language.ENGLISH -> displayNameEn
}

fun Theme.getDisplayName(language: Language): String = when (language) {
    Language.TURKISH -> displayNameTr
    Language.ENGLISH -> displayNameEn
}