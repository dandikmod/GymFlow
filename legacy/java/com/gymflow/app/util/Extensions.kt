package com.gymflow.app.util

import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gymflow.app.presentation.ui.common.GymFlowTheme
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

// Date formatting extensions
fun Long.formatDate(pattern: String = "dd MMM yyyy", locale: Locale = Locale.getDefault()): String {
    return java.text.SimpleDateFormat(pattern, locale).format(java.util.Date(this))
}

fun Long.formatTime(pattern: String = "HH:mm", locale: Locale = Locale.getDefault()): String {
    return java.text.SimpleDateFormat(pattern, locale).format(java.util.Date(this))
}

fun Long.formatDuration(): String {
    val hours = this / (1000 * 60 * 60)
    val minutes = (this % (1000 * 60 * 60)) / (1000 * 60)
    val seconds = (this % (1000 * 60)) / 1000
    return when {
        hours > 0 -> String.format(Locale.getDefault(), "%02d:%02d:%02d", hours, minutes, seconds)
        minutes > 0 -> String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)
        else -> String.format(Locale.getDefault(), "%02d sn", seconds)
    }
}

fun LocalDate.formatForDisplay(locale: Locale = Locale.getDefault()): String {
    return this.format(DateTimeFormatter.ofPattern("d MMMM yyyy", locale))
}

fun LocalDate.getDayNameShort(locale: Locale = Locale.getDefault()): String {
    return this.dayOfWeek.getDisplayName(java.time.format.TextStyle.SHORT, locale)
}

// Number formatting
fun Double.formatWeight(unit: String = "kg"): String {
    return if (this == this.toLong()) "${this.toLong()} $unit" else String.format(Locale.getDefault(), "%.1f $unit", this)
}

fun Int.formatReps(): String = "$this tek"

// Compose modifiers
val Modifier.matchParentSize: Modifier
    get() = this.fillMaxWidth().fillMaxHeight()

@Composable
fun BoxWithConstraints(
    modifier: Modifier = Modifier,
    content: @Composable (constraints: androidx.compose.ui.unit.Constraints) -> Unit
) {
    androidx.compose.foundation.layout.BoxWithConstraints(modifier) { constraints ->
        content(constraints)
    }
}

// Color helpers
fun Color.withAlpha(alpha: Float): Color = this.copy(alpha = alpha.coerceIn(0f, 1f))

// String helpers
fun String.capitalizeFirst(): String {
    return if (isEmpty()) this else this[0].uppercase() + substring(1)
}

// List helpers
fun <T> List<T>.chunked(size: Int): List<List<T>> {
    return windowed(size, size, false)
}

// Safe nullable helpers
inline fun <T> T?.letNotNull(block: (T) -> Unit): T? {
    this?.let(block)
    return this
}

// Theme color accessors
@Composable
fun primaryColor(): Color = GymFlowTheme.colorScheme.primary
@Composable
fun onPrimaryColor(): Color = GymFlowTheme.colorScheme.onPrimary
@Composable
fun surfaceColor(): Color = GymFlowTheme.colorScheme.surface
@Composable
fun onSurfaceColor(): Color = GymFlowTheme.colorScheme.onSurface
@Composable
fun errorColor(): Color = GymFlowTheme.colorScheme.error