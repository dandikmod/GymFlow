package com.gymflow.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gymflow.app.data.AppLanguage
import com.gymflow.app.data.ExerciseEntity
import com.gymflow.app.data.ProgramDayEntity
import com.gymflow.app.data.WorkoutEntity
import com.gymflow.app.ui.LocalLanguage
import com.gymflow.app.ui.components.ExerciseImage
import com.gymflow.app.ui.components.GradientCard
import com.gymflow.app.ui.components.SectionHeader
import com.gymflow.app.ui.components.SoftCard
import com.gymflow.app.ui.components.StatTile
import com.gymflow.app.ui.components.ToastMessage
import com.gymflow.app.ui.components.unitString
import com.gymflow.app.ui.dayLabel
import com.gymflow.app.ui.dayShortLabel
import com.gymflow.app.ui.displayName
import com.gymflow.app.ui.formatDate
import com.gymflow.app.ui.formatDurationSeconds
import com.gymflow.app.ui.formatVolume
import com.gymflow.app.ui.label
import com.gymflow.app.ui.langText
import com.gymflow.app.ui.viewmodel.HomeViewModel
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onStartWorkout: (Long) -> Unit,
    onOpenExercise: (String) -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenProgram: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()
    val language = LocalLanguage.current

    LaunchedEffect(Unit) {
        viewModel.events.collect { id -> onStartWorkout(id) }
    }
    ToastMessage(error) { viewModel.clearError() }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            HomeHeader(
                name = state.profile?.name.orEmpty(),
                language = language,
                streak = state.streak
            )
        }

        item {
            if (state.activeWorkout != null) {
                ActiveWorkoutCard(
                    workout = state.activeWorkout!!,
                    totalSets = state.activeWorkout!!.totalSets,
                    completed = state.activeWorkout!!.completedSets,
                    language = language,
                    onContinue = { onStartWorkout(state.activeWorkout!!.id) }
                )
            } else {
                TodayCard(
                    day = state.todayDay,
                    nextDay = state.nextDay,
                    exerciseCount = state.dayExercises[
                        (state.todayDay ?: state.nextDay)?.id ?: -1L
                    ].orEmpty().size,
                    language = language,
                    onStart = viewModel::startToday,
                    onQuick = viewModel::quickWorkout,
                    onOpenProgram = onOpenProgram
                )
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatTile(
                    value = "${state.weeklyDone}/${state.weeklyTarget}",
                    label = langText(language, "Haftalık antrenman", "Weekly workouts"),
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    value = "${state.streak}",
                    label = langText(language, "Günlük seri", "Day streak"),
                    modifier = Modifier.weight(1f),
                    accent = MaterialTheme.colorScheme.tertiary
                )
                StatTile(
                    value = "${formatVolume(state.weekVolume, state.unit)} ${unitString(state.unit)}",
                    label = langText(language, "Haftalık hacim", "Weekly volume"),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            WeeklyStrip(workouts = state.weekWorkouts, language = language)
        }

        val focusDay = state.todayDay ?: state.nextDay
        if (focusDay != null) {
            val planned = state.dayExercises[focusDay.id].orEmpty()
            item {
                SectionHeader(
                    title = if (state.todayDay != null) {
                        langText(language, "Bugünün hareketleri", "Today's exercises")
                    } else {
                        langText(language, "Sıradaki antrenman", "Next workout")
                    },
                    actionLabel = langText(language, "Program", "Plan"),
                    onAction = onOpenProgram
                )
            }
            items(planned.take(4), key = { it.id }) { plannedExercise ->
                val exercise = state.exerciseMap[plannedExercise.exerciseId]
                if (exercise != null) {
                    PlannedExerciseRow(
                        exercise = exercise,
                        targetSets = plannedExercise.targetSets,
                        targetReps = plannedExercise.targetReps,
                        language = language,
                        onClick = { onOpenExercise(exercise.id) }
                    )
                }
            }
        }

        item {
            SectionHeader(
                title = langText(language, "Son antrenmanlar", "Recent workouts"),
                actionLabel = langText(language, "Takvim", "Calendar"),
                onAction = onOpenCalendar
            )
        }
        if (state.recent.isEmpty() && state.profile != null) {
            item {
                SoftCard {
                    Text(
                        langText(
                            language,
                            "İlk antrenmanını tamamladığında burada gerçek verilerin görünecek.",
                            "Once you finish your first workout, your real data shows up here."
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        items(state.recent.take(3), key = { it.id }) { workout ->
            RecentWorkoutRow(workout, language, state.unit)
        }
        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun HomeHeader(name: String, language: AppLanguage, streak: Int) {
    val locale = if (language == AppLanguage.EN) Locale.US else Locale("tr", "TR")
    val date = SimpleDateFormat("EEEE, d MMMM", locale).format(Date())
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(
                if (name.isBlank()) {
                    langText(language, "Hoş geldin", "Welcome")
                } else {
                    langText(language, "Merhaba, $name", "Hello, $name")
                },
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                date.replaceFirstChar { if (it.isLowerCase()) it.titlecase(locale) else it.toString() },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (streak > 0) {
            Row(
                Modifier
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.tertiaryContainer)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Rounded.LocalFireDepartment,
                    null,
                    tint = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.size(17.dp)
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    "$streak",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
            }
        }
    }
}

@Composable
private fun ActiveWorkoutCard(
    workout: WorkoutEntity,
    totalSets: Int,
    completed: Int,
    language: AppLanguage,
    onContinue: () -> Unit
) {
    val elapsed by produceState(initialValue = (System.currentTimeMillis() - workout.startTime) / 1000) {
        while (true) {
            value = (System.currentTimeMillis() - workout.startTime) / 1000
            delay(1000)
        }
    }
    GradientCard(Modifier.fillMaxWidth(), onClick = onContinue) {
        Column(Modifier.padding(22.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.PlayArrow, null, tint = Color.White)
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        langText(language, "Devam eden antrenman", "Workout in progress"),
                        color = Color.White.copy(alpha = 0.85f),
                        style = MaterialTheme.typography.labelLarge
                    )
                    Text(
                        workout.name,
                        color = Color.White,
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(Icons.Rounded.Timer, null, tint = Color.White.copy(alpha = 0.9f))
            }
            Spacer(Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    formatDurationSeconds(elapsed),
                    color = Color.White,
                    style = MaterialTheme.typography.headlineMedium
                )
                Spacer(Modifier.weight(1f))
                Text(
                    "$completed / $totalSets ${langText(language, "set", "sets")}",
                    color = Color.White.copy(alpha = 0.9f),
                    style = MaterialTheme.typography.titleSmall
                )
            }
            Spacer(Modifier.height(14.dp))
            Button(
                onClick = onContinue,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = MaterialTheme.colorScheme.primary
                ),
                shape = CircleShape,
                contentPadding = PaddingValues(horizontal = 22.dp, vertical = 12.dp)
            ) {
                Text(langText(language, "Devam Et", "Continue"), fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun TodayCard(
    day: ProgramDayEntity?,
    nextDay: ProgramDayEntity?,
    exerciseCount: Int,
    language: AppLanguage,
    onStart: () -> Unit,
    onQuick: () -> Unit,
    onOpenProgram: () -> Unit
) {
    val target = day ?: nextDay
    if (target == null) {
        SoftCard(Modifier.fillMaxWidth()) {
            Text(
                langText(language, "Henüz aktif program yok", "No active plan yet"),
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(Modifier.height(6.dp))
            Text(
                langText(
                    language,
                    "Sana uygun bir plan oluştur veya hızlı antrenmanla başla.",
                    "Create a plan that fits you or start a quick workout."
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = onOpenProgram, shape = CircleShape) {
                    Text(langText(language, "Plan Oluştur", "Create plan"))
                }
                OutlinedButton(onClick = onQuick, shape = CircleShape) {
                    Text(langText(language, "Hızlı Antrenman", "Quick workout"))
                }
            }
        }
        return
    }

    val isToday = day != null
    GradientCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(22.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.16f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        if (isToday) langText(language, "BUGÜN", "TODAY")
                        else langText(language, "SIRADAKİ", "UP NEXT"),
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    dayLabel(target.dayOfWeek, language),
                    color = Color.White.copy(alpha = 0.85f),
                    style = MaterialTheme.typography.labelLarge
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(
                if (language == AppLanguage.EN) target.nameEn.ifBlank { target.nameTr } else target.nameTr.ifBlank { target.nameEn },
                color = Color.White,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Bolt, null, tint = Color.White.copy(alpha = 0.85f), modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(
                    "$exerciseCount ${langText(language, "hareket", "exercises")}",
                    color = Color.White.copy(alpha = 0.85f),
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.width(14.dp))
                Icon(Icons.Rounded.Timer, null, tint = Color.White.copy(alpha = 0.85f), modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(
                    langText(language, "~45 dk", "~45 min"),
                    color = Color.White.copy(alpha = 0.85f),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Spacer(Modifier.height(18.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onStart,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = MaterialTheme.colorScheme.primary),
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp)
                ) {
                    Icon(Icons.Rounded.PlayArrow, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(langText(language, "Başla", "Start"), fontWeight = FontWeight.SemiBold)
                }
                OutlinedButton(
                    onClick = onOpenProgram,
                    shape = CircleShape,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.5f))
                ) {
                    Text(langText(language, "Programı Gör", "View plan"))
                }
            }
        }
    }
}

@Composable
private fun WeeklyStrip(workouts: List<WorkoutEntity>, language: AppLanguage) {
    val completedDays = workouts.mapNotNull { workout ->
        val calendar = Calendar.getInstance().apply { timeInMillis = workout.endTime }
        ((calendar.get(Calendar.DAY_OF_WEEK) + 5) % 7) + 1
    }.toSet()
    val todayIndex = ((Calendar.getInstance().get(Calendar.DAY_OF_WEEK) + 5) % 7) + 1

    SoftCard(Modifier.fillMaxWidth()) {
        Text(
            langText(language, "Bu hafta", "This week"),
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            (1..7).forEach { day ->
                val done = day in completedDays
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    done -> MaterialTheme.colorScheme.primary
                                    day == todayIndex -> MaterialTheme.colorScheme.primaryContainer
                                    else -> MaterialTheme.colorScheme.surfaceVariant
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (done) {
                            Icon(
                                Icons.Rounded.CheckCircle,
                                null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        } else {
                            Text(
                                "${day}",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (day == todayIndex) MaterialTheme.colorScheme.onPrimaryContainer
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        dayShortLabel(day, language),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun PlannedExerciseRow(
    exercise: ExerciseEntity,
    targetSets: Int,
    targetReps: String,
    language: AppLanguage,
    onClick: () -> Unit
) {
    SoftCard(Modifier.fillMaxWidth(), onClick = onClick, padding = 10.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ExerciseImage(
                exercise = exercise,
                modifier = Modifier.size(62.dp),
                autoplay = false,
                showHint = false
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    exercise.displayName(language),
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    "$targetSets × $targetReps · ${exercise.equipment.label(language)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(Icons.Rounded.PlayArrow, null, tint = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun RecentWorkoutRow(workout: WorkoutEntity, language: AppLanguage, unit: com.gymflow.app.data.WeightUnit) {
    SoftCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Rounded.EmojiEvents,
                    null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(19.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    workout.name,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    "${formatDate(workout.endTime, language)} · ${formatDurationSeconds(workout.durationSeconds)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    "${formatVolume(workout.totalVolume, unit)} ${unitString(unit)}",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    "${workout.completedSets} ${langText(language, "set", "sets")}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
