package com.gymflow.app.presentation.ui.calendar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.gymflow.app.data.database.entity.Workout
import com.gymflow.app.presentation.ui.common.GymFlowTheme
import kotlinx.coroutines.flow.collectAsStateWithLifecycle
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun CalendarScreen(
    viewModel: CalendarViewModel = hiltViewModel()
) {
    val currentMonth by viewModel.currentMonth.collectAsStateWithLifecycle()
    val selectedDate by viewModel.selectedDate.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Top
        ) {
            TopAppBar(
                title = { Text("Antrenman Takvimi") },
                navigationIcon = {
                    androidx.compose.material3.IconButton(onClick = { viewModel.previousMonth() }) {
                        Icon(imageVector = androidx.compose.material.icons.Icons.Default.ChevronLeft, contentDescription = "Önceki Ay")
                    }
                },
                actions = {
                    androidx.compose.material3.IconButton(onClick = { viewModel.nextMonth() }) {
                        Icon(imageVector = androidx.compose.material.icons.Icons.Default.ChevronRight, contentDescription = "Sonraki Ay")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = GymFlowTheme.colorScheme.surface,
                    titleContentColor = GymFlowTheme.colorScheme.onSurface
                )
            )

            // Month header
            androidx.compose.foundation.layout.Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = viewModel.getMonthName(),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = GymFlowTheme.colorScheme.onSurface
                )
            }

            // Weekday headers
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                items(listOf("Pzt", "Sal", "Çar", "Per", "Cum", "Cmt", "Paz")) { day ->
                    Text(
                        text = day,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = GymFlowTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                            .align(Alignment.CenterHorizontals)
                    )
                }
            }

            // Calendar grid
            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    androidx.compose.material3.CircularProgressIndicator()
                }
            } else {
                CalendarGrid(viewModel = viewModel)
            }

            // Selected date details
            selectedDate?.let { date ->
                DateDetailSection(
                    date = date,
                    workouts = viewModel.getWorkoutsForDate(date),
                    programDay = viewModel.getProgramDayForDate(date),
                    dayStatus = viewModel.getDayStatus(date)
                )
            }
        }
    }
}

@Composable
fun CalendarGrid(viewModel: CalendarViewModel) {
    val days = viewModel.getDaysInMonth()
    val selectedDate by viewModel.selectedDate.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(days.chunked(7)) { week ->
            androidx.compose.foundation.layout.Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                week.forEach { date ->
                    CalendarDayCell(
                        date = date,
                        isSelected = selectedDate == date,
                        dayStatus = viewModel.getDayStatus(date),
                        onClick = { viewModel.selectDate(date) }
                    )
                }
            }
        }
    }
}

@Composable
fun CalendarDayCell(
    date: LocalDate,
    isSelected: Boolean,
    dayStatus: CalendarViewModel.DayStatus,
    onClick: () -> Unit
) {
    val backgroundColor = when {
        isSelected -> GymFlowTheme.colorScheme.primary
        dayStatus == CalendarViewModel.DayStatus.COMPLETED -> GymFlowTheme.colorScheme.primaryContainer
        dayStatus == CalendarViewModel.DayStatus.PLANNED -> GymFlowTheme.colorScheme.tertiaryContainer
        dayStatus == CalendarViewModel.DayStatus.REST_DAY -> GymFlowTheme.colorScheme.secondaryContainer
        else -> GymFlowTheme.colorScheme.surfaceVariant
    }

    val contentColor = when {
        isSelected -> GymFlowTheme.colorScheme.onPrimary
        dayStatus == CalendarViewModel.DayStatus.COMPLETED -> GymFlowTheme.colorScheme.onPrimaryContainer
        dayStatus == CalendarViewModel.DayStatus.PLANNED -> GymFlowTheme.colorScheme.onTertiaryContainer
        dayStatus == CalendarViewModel.DayStatus.REST_DAY -> GymFlowTheme.colorScheme.onSecondaryContainer
        else -> GymFlowTheme.colorScheme.onSurfaceVariant
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .background(backgroundColor, androidx.compose.foundation.shape.RoundedCornerShape(8.dp))
            .padding(8.dp)
            .pointerInput(Unit) {
                androidx.compose.foundation.gestures.detectTapGestures(onTap = onClick)
            },
        contentAlignment = Alignment.TopStart
    ) {
        androidx.compose.foundation.layout.Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = date.dayOfMonth.toString(),
                fontSize = 14.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                color = contentColor
            )

            when (dayStatus) {
                CalendarViewModel.DayStatus.COMPLETED -> {
                    androidx.compose.material3.Icon(
                        imageVector = androidx.compose.material.icons.Icons.Default.CheckCircle,
                        contentDescription = "Tamamlandı",
                        tint = contentColor,
                        modifier = Modifier.size(14.dp)
                    )
                }
                CalendarViewModel.DayStatus.PLANNED -> {
                    androidx.compose.material3.Icon(
                        imageVector = androidx.compose.material.icons.Icons.Default.Event,
                        contentDescription = "Planlı",
                        tint = contentColor,
                        modifier = Modifier.size(14.dp)
                    )
                }
                CalendarViewModel.DayStatus.REST_DAY -> {
                    androidx.compose.material3.Icon(
                        imageVector = androidx.compose.material.icons.Icons.Default.Bedtime,
                        contentDescription = "Dinlenme",
                        tint = contentColor,
                        modifier = Modifier.size(14.dp)
                    )
                }
                CalendarViewModel.DayStatus.EMPTY -> {}
            }
        }
    }
}

@Composable
fun DateDetailSection(
    date: LocalDate,
    workouts: List<Workout>,
    programDay: com.gymflow.app.data.database.entity.ProgramDay?,
    dayStatus: CalendarViewModel.DayStatus
) {
    val dayName = date.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.getDefault())
    val dateString = "${date.dayOfMonth} ${date.month.getDisplayName(TextStyle.FULL, Locale.getDefault())}"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        androidx.compose.foundation.layout.Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            androidx.compose.foundation.layout.Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                androidx.compose.foundation.layout.Column {
                    Text(text = dateString, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = GymFlowTheme.colorScheme.onSurface)
                    Text(text = dayName, fontSize = 14.sp, color = GymFlowTheme.colorScheme.onSurfaceVariant)
                }
                StatusBadge(status = dayStatus)
            }

            if (workouts.isNotEmpty()) {
                androidx.compose.foundation.layout.Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = "Tamamlanan Antrenmanlar", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    workouts.forEach { workout ->
                        androidx.compose.foundation.layout.Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = workout.name, fontSize = 14.sp, color = GymFlowTheme.colorScheme.onSurface)
                            Text(text = "${workout.completedSets}/${workout.totalSets} set • ${formatDuration(workout.duration)}", fontSize = 12.sp, color = GymFlowTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            programDay?.let { day ->
                if (!day.isRestDay) {
                    androidx.compose.foundation.layout.Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(text = "Planlı: ${day.name}", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        Text(text = "Bu gün için antrenman planlı", fontSize = 12.sp, color = GymFlowTheme.colorScheme.onSurfaceVariant)
                    }
                } else {
                    Text(text = "Dinlenme Günü", fontSize = 14.sp, color = GymFlowTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
fun StatusBadge(status: CalendarViewModel.DayStatus) {
    val (color, text) = when (status) {
        CalendarViewModel.DayStatus.COMPLETED -> GymFlowTheme.colorScheme.primary to "✓ Tamamlandı"
        CalendarViewModel.DayStatus.PLANNED -> GymFlowTheme.colorScheme.tertiary to "📋 Planlı"
        CalendarViewModel.DayStatus.REST_DAY -> GymFlowTheme.colorScheme.secondary to "😴 Dinlenme"
        CalendarViewModel.DayStatus.EMPTY -> GymFlowTheme.colorScheme.outline to "Boş"
    }

    Box(
        modifier = Modifier
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .background(color.copy(alpha = 0.15f), androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
            .border(1.dp, color, androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
    ) {
        Text(
            text = text,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = color
        )
    }
}

fun formatDuration(millis: Long): String {
    val hours = millis / (1000 * 60 * 60)
    val minutes = (millis % (1000 * 60 * 60)) / (1000 * 60)
    return if (hours > 0) "${hours}s ${minutes}dk" else "${minutes}dk"
}