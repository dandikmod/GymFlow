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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gymflow.app.data.AppLanguage
import com.gymflow.app.data.ProgramDayEntity
import com.gymflow.app.data.ProgramEntity
import com.gymflow.app.ui.LocalLanguage
import com.gymflow.app.ui.components.ExerciseImage
import com.gymflow.app.ui.components.GradientCard
import com.gymflow.app.ui.components.InfoPill
import com.gymflow.app.ui.components.SectionHeader
import com.gymflow.app.ui.components.SelectChip
import com.gymflow.app.ui.components.SoftCard
import com.gymflow.app.ui.components.ToastMessage
import com.gymflow.app.ui.dayLabel
import com.gymflow.app.ui.displayName
import com.gymflow.app.ui.formatDate
import com.gymflow.app.ui.label
import com.gymflow.app.ui.langText
import com.gymflow.app.ui.viewmodel.ProgramDayUi
import com.gymflow.app.ui.viewmodel.ProgramUiState
import com.gymflow.app.ui.viewmodel.ProgramViewModel

@Composable
fun ProgramScreen(
    viewModel: ProgramViewModel,
    onStartWorkout: (Long) -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    val language = LocalLanguage.current
    var expandedDays by remember { mutableStateOf<Set<Long>>(emptySet()) }
    var pendingDelete by remember { mutableStateOf<ProgramEntity?>(null) }

    LaunchedEffect(Unit) {
        viewModel.events.collect { id -> onStartWorkout(id) }
    }
    ToastMessage(message) { viewModel.clearMessage() }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        langText(language, "Program", "Plan"),
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(
                        langText(
                            language,
                            "Hedefine göre otomatik oluşturulan gerçek plan",
                            "A real plan generated around your goal"
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = viewModel::regenerate,
                    enabled = !state.generating
                ) {
                    if (state.generating) {
                        CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.5.dp)
                    } else {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Regenerate")
                    }
                }
            }
        }

        item {
            if (state.active == null) {
                SoftCard(Modifier.fillMaxWidth()) {
                    Text(
                        langText(language, "Aktif program yok", "No active plan"),
                        style = MaterialTheme.typography.titleLarge
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        langText(
                            language,
                            "Aşağıdaki hazır şablonlardan birini seç veya profil bilgilerine göre plan oluştur.",
                            "Choose a template below or generate a plan from your profile."
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(14.dp))
                    Button(onClick = viewModel::regenerate, shape = CircleShape) {
                        Text(langText(language, "Plan Oluştur", "Generate plan"))
                    }
                }
            } else {
                ActiveProgramCard(
                    program = state.active!!,
                    state = state,
                    language = language,
                    onRegenerate = viewModel::regenerate,
                    onStartFirstDay = {
                        state.days.firstOrNull()?.let { first ->
                            expandedDays = expandedDays + first.day.id
                            viewModel.startDay(first.day)
                        }
                    }
                )
            }
        }

        item {
            SectionHeader(title = langText(language, "Hazır şablonlar", "Templates"))
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ProgramViewModel.Preset.entries.forEach { preset ->
                    item(key = preset.name) {
                        SelectChip(
                            label = langText(language, preset.tr, preset.en),
                            selected = false,
                            onClick = { viewModel.createPreset(preset) }
                        )
                    }
                }
            }
        }

        if (state.days.isNotEmpty()) {
            item {
                SectionHeader(
                    title = langText(language, "Antrenman günleri", "Training days"),
                    actionLabel = langText(language, "Tümünü Aç", "Expand all"),
                    onAction = {
                        expandedDays = if (expandedDays.size == state.days.size) {
                            emptySet()
                        } else {
                            state.days.map { it.day.id }.toSet()
                        }
                    }
                )
            }
            items(state.days, key = { it.day.id }) { dayUi ->
                DayCard(
                    dayUi = dayUi,
                    state = state,
                    language = language,
                    expanded = dayUi.day.id in expandedDays,
                    onToggle = {
                        expandedDays = if (dayUi.day.id in expandedDays) {
                            expandedDays - dayUi.day.id
                        } else {
                            expandedDays + dayUi.day.id
                        }
                    },
                    onStart = { viewModel.startDay(dayUi.day) }
                )
            }
        }

        if (state.programs.size > 1) {
            item {
                SectionHeader(title = langText(language, "Kayıtlı programlar", "Saved plans"))
            }
            items(state.programs.filter { it.id != state.active?.id }, key = { it.id }) { program ->
                SavedProgramRow(
                    program = program,
                    language = language,
                    onActivate = { viewModel.activate(program) },
                    onDuplicate = { viewModel.duplicate(program) },
                    onDelete = { pendingDelete = program }
                )
            }
        }
        item { Spacer(Modifier.height(12.dp)) }
    }

    pendingDelete?.let { program ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text(langText(language, "Program silinsin mi?", "Delete the plan?")) },
            text = {
                Text(
                    langText(
                        language,
                        "\"${program.name}\" ve içindeki günler silinecek. Tamamlanmış antrenman geçmişin korunur.",
                        "\"${program.name}\" and its days will be deleted. Completed workout history is kept."
                    )
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.delete(program)
                    pendingDelete = null
                }) {
                    Text(langText(language, "Sil", "Delete"), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text(langText(language, "Vazgeç", "Cancel"))
                }
            }
        )
    }
}

@Composable
private fun ActiveProgramCard(
    program: ProgramEntity,
    state: ProgramUiState,
    language: AppLanguage,
    onRegenerate: () -> Unit,
    onStartFirstDay: () -> Unit
) {
    GradientCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(22.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                InfoPill(
                    text = langText(language, "AKTİF PLAN", "ACTIVE PLAN"),
                    color = Color.White.copy(alpha = 0.18f),
                    textColor = Color.White
                )
                Spacer(Modifier.weight(1f))
                Text(
                    program.split.label(language),
                    color = Color.White.copy(alpha = 0.85f),
                    style = MaterialTheme.typography.labelMedium
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(
                program.name,
                color = Color.White,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "${state.days.size} ${langText(language, "gün", "days")} · " +
                    "${state.totalExercises} ${langText(language, "hareket", "exercises")} · " +
                    "${state.totalSets} ${langText(language, "set", "sets")}",
                color = Color.White.copy(alpha = 0.88f),
                style = MaterialTheme.typography.bodyMedium
            )
            if (program.description.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    program.description,
                    color = Color.White.copy(alpha = 0.75f),
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onStartFirstDay,
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = MaterialTheme.colorScheme.primary
                    ),
                    shape = CircleShape
                ) {
                    Icon(Icons.Rounded.PlayArrow, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(langText(language, "Antrenmana Başla", "Start workout"))
                }
                OutlinedButton(
                    onClick = onRegenerate,
                    shape = CircleShape,
                    colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.5f))
                ) {
                    Text(langText(language, "Yenile", "Regenerate"))
                }
            }
        }
    }
}

@Composable
private fun DayCard(
    dayUi: ProgramDayUi,
    state: ProgramUiState,
    language: AppLanguage,
    expanded: Boolean,
    onToggle: () -> Unit,
    onStart: () -> Unit
) {
    SoftCard(Modifier.fillMaxWidth(), padding = 0.dp) {
        Row(
            Modifier
                .fillMaxWidth()
                .clickable(onClick = onToggle)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "${dayUi.day.dayOfWeek}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    if (language == AppLanguage.EN) {
                        dayUi.day.nameEn.ifBlank { dayUi.day.nameTr }
                    } else {
                        dayUi.day.nameTr.ifBlank { dayUi.day.nameEn }
                    },
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    "${dayLabel(dayUi.day.dayOfWeek, language)} · " +
                        "${dayUi.exercises.size} ${langText(language, "hareket", "exercises")} · " +
                        "${dayUi.exercises.sumOf { it.targetSets }} ${langText(language, "set", "sets")}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore, null)
        }

        if (expanded) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (dayUi.exercises.isEmpty()) {
                    Text(
                        langText(language, "Bu gün için egzersiz yok.", "No exercises for this day."),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                dayUi.exercises.forEach { planned ->
                    val exercise = state.exerciseMap[planned.exerciseId]
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (exercise != null) {
                            ExerciseImage(
                                exercise,
                                modifier = Modifier.size(48.dp),
                                autoplay = false,
                                showHint = false
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                if (language == AppLanguage.EN) planned.nameEn else planned.nameTr,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                "${planned.targetSets} ${langText(language, "set", "sets")} × ${planned.targetReps}" +
                                    if (planned.restSeconds > 0) " · ${planned.restSeconds}s" else "",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Spacer(Modifier.height(2.dp))
                Button(
                    onClick = onStart,
                    modifier = Modifier.fillMaxWidth(),
                    shape = CircleShape
                ) {
                    Icon(Icons.Rounded.PlayArrow, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(langText(language, "Bu günü başlat", "Start this day"))
                }
            }
        }
    }
}

@Composable
private fun SavedProgramRow(
    program: ProgramEntity,
    language: AppLanguage,
    onActivate: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit
) {
    SoftCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    program.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    "${program.daysPerWeek} ${langText(language, "gün", "days")} · " +
                        "${formatDate(program.createdAt, language)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onActivate) {
                Icon(
                    Icons.Rounded.CheckCircle,
                    contentDescription = "Activate",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            IconButton(onClick = onDuplicate) {
                Icon(Icons.Rounded.ContentCopy, contentDescription = "Duplicate")
            }
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Rounded.DeleteOutline,
                    contentDescription = "Delete",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}
