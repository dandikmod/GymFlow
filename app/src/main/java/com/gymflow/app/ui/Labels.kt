package com.gymflow.app.ui

import androidx.compose.runtime.staticCompositionLocalOf
import com.gymflow.app.data.AgeRange
import com.gymflow.app.data.AppLanguage
import com.gymflow.app.data.AppTheme
import com.gymflow.app.data.Difficulty
import com.gymflow.app.data.Equipment
import com.gymflow.app.data.ExerciseEntity
import com.gymflow.app.data.ExperienceLevel
import com.gymflow.app.data.Goal
import com.gymflow.app.data.HistorySet
import com.gymflow.app.data.MealType
import com.gymflow.app.data.MuscleGroup
import com.gymflow.app.data.FoodCategory
import com.gymflow.app.data.SplitType
import com.gymflow.app.data.WeightUnit
import com.gymflow.app.data.WorkoutLocation
import com.gymflow.app.data.WorkoutStatus
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

val LocalLanguage = staticCompositionLocalOf { AppLanguage.TR }

fun langText(language: AppLanguage, tr: String, en: String): String =
    if (language == AppLanguage.EN) en else tr

fun ExerciseEntity.displayName(language: AppLanguage): String =
    if (language == AppLanguage.EN) nameEn.ifBlank { nameTr } else nameTr.ifBlank { nameEn }

fun ExerciseEntity.description(language: AppLanguage): String =
    if (language == AppLanguage.EN) descriptionEn.ifBlank { descriptionTr } else descriptionTr.ifBlank { descriptionEn }

fun ExerciseEntity.instructions(language: AppLanguage): List<String> =
    if (language == AppLanguage.EN) instructionsEn.ifNotEmpty { instructionsTr } else instructionsTr.ifNotEmpty { instructionsEn }

fun ExerciseEntity.breathing(language: AppLanguage): String =
    if (language == AppLanguage.EN) breathingEn.ifBlank { breathingTr } else breathingTr.ifBlank { breathingEn }

fun ExerciseEntity.mistakes(language: AppLanguage): List<String> =
    if (language == AppLanguage.EN) mistakesEn.ifNotEmpty { mistakesTr } else mistakesTr.ifNotEmpty { mistakesEn }

fun ExerciseEntity.safety(language: AppLanguage): List<String> =
    if (language == AppLanguage.EN) safetyEn.ifNotEmpty { safetyTr } else safetyTr.ifNotEmpty { safetyEn }

private fun List<String>.ifNotEmpty(fallback: () -> List<String>): List<String> =
    if (isEmpty()) fallback() else this

fun MuscleGroup.label(language: AppLanguage): String =
    if (language == AppLanguage.EN) en else tr

fun Equipment.label(language: AppLanguage): String =
    if (language == AppLanguage.EN) en else tr

fun Difficulty.label(language: AppLanguage): String =
    if (language == AppLanguage.EN) en else tr

fun Goal.label(language: AppLanguage): String =
    if (language == AppLanguage.EN) en else tr

fun ExperienceLevel.label(language: AppLanguage): String =
    if (language == AppLanguage.EN) en else tr

fun WorkoutLocation.label(language: AppLanguage): String =
    if (language == AppLanguage.EN) en else tr

fun AgeRange.label(language: AppLanguage): String =
    if (language == AppLanguage.EN) en else tr

fun AppTheme.label(language: AppLanguage): String =
    if (language == AppLanguage.EN) en else tr

fun SplitType.label(language: AppLanguage): String =
    if (language == AppLanguage.EN) en else tr

fun WorkoutStatus.label(language: AppLanguage): String =
    if (language == AppLanguage.EN) en else tr

fun MealType.label(language: AppLanguage): String =
    if (language == AppLanguage.EN) en else tr

fun FoodCategory.label(language: AppLanguage): String =
    if (language == AppLanguage.EN) en else tr

fun dayLabel(index: Int, language: AppLanguage): String {
    val tr = listOf("Pazartesi", "Salı", "Çarşamba", "Perşembe", "Cuma", "Cumartesi", "Pazar")
    val en = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")
    val shortTr = listOf("Pzt", "Sal", "Çar", "Per", "Cum", "Cmt", "Paz")
    val shortEn = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    val i = (index - 1).coerceIn(0, 6)
    return if (language == AppLanguage.EN) en[i] else tr[i]
}

fun dayShortLabel(index: Int, language: AppLanguage): String {
    val shortTr = listOf("Pzt", "Sal", "Çar", "Per", "Cum", "Cmt", "Paz")
    val shortEn = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    val i = (index - 1).coerceIn(0, 6)
    return if (language == AppLanguage.EN) shortEn[i] else shortTr[i]
}

/** Converts a stored weight into the display unit. */
fun convertWeight(value: Double, from: WeightUnit, to: WeightUnit): Double =
    if (from == to) value
    else if (from == WeightUnit.KG) value * com.gymflow.app.data.POUNDS_PER_KILOGRAM
    else value / com.gymflow.app.data.POUNDS_PER_KILOGRAM

fun formatWeight(value: Double, unit: WeightUnit): String {
    val rounded = if (unit == WeightUnit.LB) value.roundToInt().toDouble() else (value * 2).roundToInt() / 2.0
    return if (rounded % 1.0 == 0.0) rounded.toInt().toString() else String.format(Locale.US, "%.1f", rounded)
}

fun formatVolume(value: Double, unit: WeightUnit): String {
    val converted = if (unit == WeightUnit.LB) value * 2.2046226218 else value
    return when {
        converted >= 1_000_000 -> String.format(Locale.US, "%.1fM", converted / 1_000_000)
        converted >= 10_000 -> String.format(Locale.US, "%.0fk", converted / 1000)
        else -> String.format(Locale.US, "%.0f", converted)
    }
}

fun formatDurationSeconds(seconds: Long, language: AppLanguage = AppLanguage.TR): String {
    if (seconds <= 0) return if (language == AppLanguage.EN) "0 min" else "0 dk"
    val totalMinutes = seconds / 60
    return when {
        totalMinutes >= 60 -> {
            val h = totalMinutes / 60
            val m = totalMinutes % 60
            if (language == AppLanguage.EN) "${h}h ${m}min" else "$h sa $m dk"
        }
        else -> if (language == AppLanguage.EN) "$totalMinutes min" else "$totalMinutes dk"
    }
}

fun formatClock(seconds: Long): String {
    val safe = seconds.coerceAtLeast(0)
    val m = safe / 60
    val s = safe % 60
    return String.format(Locale.US, "%02d:%02d", m, s)
}

fun formatDate(epochMillis: Long, language: AppLanguage): String {
    if (epochMillis <= 0) return ""
    val locale = if (language == AppLanguage.EN) Locale.US else Locale("tr", "TR")
    return SimpleDateFormat("d MMM yyyy", locale).format(Date(epochMillis))
}

fun formatShortDate(epochMillis: Long, language: AppLanguage): String {
    if (epochMillis <= 0) return ""
    val locale = if (language == AppLanguage.EN) Locale.US else Locale("tr", "TR")
    return SimpleDateFormat("d MMM", locale).format(Date(epochMillis))
}

fun HistorySet.volumeIn(unit: WeightUnit): Double =
    convertWeight(weight, this.unit, unit) * reps

/** Converts Monday=1..Sunday=7 from java.time.DayOfWeek. */
fun isoWeekday(dayOfWeek: Int): Int = dayOfWeek
