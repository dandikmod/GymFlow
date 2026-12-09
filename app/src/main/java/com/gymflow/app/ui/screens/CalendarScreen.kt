package com.gymflow.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gymflow.app.ui.LocalLanguage
import com.gymflow.app.ui.components.EmptyState
import com.gymflow.app.ui.components.ScreenTitle
import com.gymflow.app.ui.components.SoftCard
import com.gymflow.app.ui.components.StatTile
import com.gymflow.app.ui.components.unitString
import com.gymflow.app.ui.dayShortLabel
import com.gymflow.app.ui.formatDate
import com.gymflow.app.ui.formatDurationSeconds
import com.gymflow.app.ui.formatVolume
import com.gymflow.app.ui.langText
import com.gymflow.app.ui.viewmodel.CalendarDay
import com.gymflow.app.ui.viewmodel.CalendarViewModel

@Composable
fun CalendarScreen(
    viewModel: CalendarViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val language = LocalLanguage.current

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        ScreenTitle(
            title = langText(language, "Takvim", "Calendar"),
            subtitle = langText(language, "Tamamlanan antrenmanlar", "Completed workouts"),
            onBack = onBack
        )

        Column(Modifier.padding(horizontal = 20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = viewModel::previousMonth) {
                    Icon(Icons.Rounded.ChevronLeft, contentDescription = "Previous month")
                }
                Text(
                    state.title.replaceFirstChar { it.uppercase() },
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center
                )
                IconButton(onClick = viewModel::nextMonth) {
                    Icon(Icons.Rounded.ChevronRight, contentDescription = "Next month")
                }
            }
            TextButton(
                onClick = viewModel::today,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text(langText(language, "Bugüne dön", "Back to today"))
            }

            SoftCard(Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth()) {
                    (1..7).forEach { day ->
                        Text(
                            dayShortLabel(day, language),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                val padded = List<CalendarDay?>(state.leadingBlanks) { null } + state.days
                padded.chunked(7).forEach { week ->
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        week.forEach { day ->
                            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                                if (day != null) {
                                    DayCell(
                                        day = day,
                                        selected = day.epoch == state.selectedDay?.epoch,
                                        onClick = { viewModel.select(day.epoch) }
                                    )
                                } else {
                                    Spacer(Modifier.height(44.dp))
                                }
                            }
                        }
                        repeat(7 - week.size) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            if (state.selectedDay != null) {
                Text(
                    formatDate(state.selectedDay!!.epoch, language),
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(Modifier.height(8.dp))
                if (state.selectedWorkouts.isEmpty()) {
                    SoftCard(Modifier.fillMaxWidth()) {
                        Text(
                            langText(language, "Bu gün antrenman yok.", "No workouts on this day."),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    state.selectedWorkouts.forEach { workout ->
                        SoftCard(Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                            Text(
                                workout.name,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(4.dp))
                            Row {
                                StatTile(
                                    "${workout.completedSets}",
                                    langText(language, "Set", "Sets"),
                                    Modifier.weight(1f)
                                )
                                Spacer(Modifier.width(8.dp))
                                StatTile(
                                    formatDurationSeconds(workout.durationSeconds),
                                    langText(language, "Süre", "Length"),
                                    Modifier.weight(1f)
                                )
                                Spacer(Modifier.width(8.dp))
                                StatTile(
                                    "${formatVolume(workout.totalVolume, state.unit)} ${unitString(state.unit)}",
                                    langText(language, "Hacim", "Volume"),
                                    Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatTile(
                    "${state.days.count { it.workouts.isNotEmpty() }}",
                    langText(language, "Antrenman günü", "Workout days"),
                    Modifier.weight(1f)
                )
                StatTile(
                    "${state.days.sumOf { it.workouts.size }}",
                    langText(language, "Toplam seans", "Total sessions"),
                    Modifier.weight(1f)
                )
            }
            if (state.days.none { it.workouts.isNotEmpty() }) {
                EmptyState(
                    title = langText(language, "Bu ay antrenman yok", "No workouts this month"),
                    message = langText(
                        language,
                        "Antrenman tamamladıkça takvimde işaretlenecek.",
                        "Completed workouts will be marked on the calendar."
                    )
                )
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun DayCell(day: CalendarDay, selected: Boolean, onClick: () -> Unit) {
    val background = when {
        selected -> MaterialTheme.colorScheme.primary
        day.workouts.isNotEmpty() -> MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(2.dp)) {
        Box(
            Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(background)
                .then(
                    if (day.isToday) Modifier.border(1.5.dp, MaterialTheme.colorScheme.tertiary, CircleShape)
                    else Modifier
                )
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "${day.dayOfMonth}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (day.workouts.isNotEmpty() || day.isToday) FontWeight.SemiBold else FontWeight.Normal,
                color = when {
                    selected -> MaterialTheme.colorScheme.onPrimary
                    day.workouts.isNotEmpty() -> MaterialTheme.colorScheme.onPrimaryContainer
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
        }
        Spacer(Modifier.height(3.dp))
        Box(
            Modifier
                .size(4.dp)
                .clip(CircleShape)
                .background(
                    if (day.workouts.isNotEmpty()) MaterialTheme.colorScheme.primary
                    else androidx.compose.ui.graphics.Color.Transparent
                )
        )
    }
}
