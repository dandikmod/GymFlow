@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.gymflow.app.ui.screens

import android.widget.Toast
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gymflow.app.data.ExerciseEntity
import com.gymflow.app.data.HistorySet
import com.gymflow.app.data.SetEntity
import com.gymflow.app.data.WorkoutExerciseEntity
import com.gymflow.app.data.WorkoutStatus
import com.gymflow.app.ui.LocalLanguage
import com.gymflow.app.ui.components.EmptyState
import com.gymflow.app.ui.components.ExerciseImage
import com.gymflow.app.ui.components.InfoPill
import com.gymflow.app.ui.components.ProgressRing
import com.gymflow.app.ui.components.SearchField
import com.gymflow.app.ui.components.SoftCard
import com.gymflow.app.ui.components.unitString
import com.gymflow.app.ui.convertWeight
import com.gymflow.app.ui.displayName
import com.gymflow.app.ui.formatClock
import com.gymflow.app.ui.formatDurationSeconds
import com.gymflow.app.ui.formatVolume
import com.gymflow.app.ui.formatWeight
import com.gymflow.app.ui.label
import com.gymflow.app.ui.langText
import com.gymflow.app.ui.viewmodel.WorkoutEvent
import com.gymflow.app.ui.viewmodel.WorkoutUiState
import com.gymflow.app.ui.viewmodel.WorkoutViewModel
import kotlinx.coroutines.delay

@Composable
fun WorkoutScreen(
    viewModel: WorkoutViewModel,
    onBack: () -> Unit,
    onFinished: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val language = LocalLanguage.current
    val context = LocalContext.current

    var showFinish by remember { mutableStateOf(false) }
    var showDiscard by remember { mutableStateOf(false) }
    var pickerTarget by remember { mutableStateOf<WorkoutExerciseEntity?>(null) }
    var showPicker by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is WorkoutEvent.Finished -> onFinished()
                WorkoutEvent.Discarded -> onBack()
                is WorkoutEvent.Message -> Toast.makeText(context, event.text, Toast.LENGTH_SHORT).show()
            }
        }
    }

    val workout = state.workout
    if (workout == null) {
        if (state.loading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            Column(Modifier.fillMaxSize()) {
                EmptyState(
                    title = langText(language, "Aktif antrenman yok", "No active workout"),
                    message = langText(
                        language,
                        "Ana sayfadan veya programdan bir antrenman başlat.",
                        "Start a workout from Home or your plan."
                    ),
                    icon = Icons.Rounded.FitnessCenter
                )
                Button(
                    onClick = onBack,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    shape = CircleShape
                ) {
                    Text(langText(language, "Geri dön", "Go back"))
                }
            }
        }
        return
    }

    Column(Modifier.fillMaxSize()) {
        WorkoutTopBar(
            title = workout.name,
            startTime = workout.startTime,
            onClose = { showDiscard = true }
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                WorkoutProgressCard(state, language)
            }
            item {
                RestTimerCard(
                    state = state,
                    language = language,
                    onStart = { viewModel.startRest(state.settings.defaultRestSeconds) },
                    onExtend = { viewModel.extendRest(15) },
                    onSkip = viewModel::cancelRest
                )
            }
            items(state.items, key = { it.id }) { item ->
                ExerciseCard(
                    item = item,
                    sets = state.sets[item.id].orEmpty(),
                    exercise = state.exercises[item.exerciseId],
                    previous = state.previous[item.exerciseId],
                    state = state,
                    language = language,
                    onToggle = { set, reps, weight -> viewModel.toggleSet(item, set, reps, weight) },
                    onWeight = { set, weight -> viewModel.setWeight(set, weight) },
                    onAddSet = { viewModel.addSet(item) },
                    onRemoveSet = { viewModel.removeSet(it) },
                    onReplace = {
                        pickerTarget = item
                        showPicker = true
                    },
                    onRemove = { viewModel.remove(item) },
                    onMoveUp = { viewModel.move(item, -1) },
                    onMoveDown = { viewModel.move(item, 1) },
                    onToggleDone = { viewModel.toggleExerciseCompleted(item) },
                    onTogglePain = { viewModel.setPainFlag(item, !item.stoppedForPain) },
                    onNotes = { viewModel.updateNotes(item, it) }
                )
            }
            item {
                OutlinedButton(
                    onClick = {
                        pickerTarget = null
                        showPicker = true
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = CircleShape
                ) {
                    Icon(Icons.Rounded.Add, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(langText(language, "Egzersiz ekle", "Add exercise"))
                }
            }
            item { Spacer(Modifier.height(12.dp)) }
        }

        Box(
            Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .padding(horizontal = 20.dp, vertical = 10.dp)
        ) {
            Button(
                onClick = { showFinish = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Icon(Icons.Rounded.Check, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    langText(language, "Antrenmanı Bitir", "Finish workout"),
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }

    if (showFinish) {
        FinishDialog(
            workoutName = workout.name,
            completedSets = state.completedSets,
            totalSets = state.totalSets,
            language = language,
            onDismiss = { showFinish = false },
            onConfirm = { rating, notes ->
                showFinish = false
                viewModel.finish(rating, notes)
            }
        )
    }

    if (showDiscard) {
        AlertDialog(
            onDismissRequest = { showDiscard = false },
            title = { Text(langText(language, "Antrenman iptal edilsin mi?", "Discard this workout?")) },
            text = {
                Text(
                    langText(
                        language,
                        "Tamamlanan setler kaydedilmez. Bu işlem geri alınamaz.",
                        "Completed sets will not be saved. This cannot be undone."
                    )
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showDiscard = false
                    viewModel.discard()
                }) {
                    Text(langText(language, "İptal Et", "Discard"), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDiscard = false }) {
                    Text(langText(language, "Devam", "Keep going"))
                }
            }
        )
    }

    if (showPicker) {
        ExercisePickerSheet(
            exercises = state.exercises.values.toList(),
            language = language,
            replacing = pickerTarget != null,
            onDismiss = { showPicker = false },
            onPick = { exercise ->
                val target = pickerTarget
                if (target != null) {
                    viewModel.replaceExercise(target, exercise)
                } else {
                    viewModel.addExercise(exercise)
                }
                showPicker = false
            }
        )
    }
}

@Composable
private fun WorkoutTopBar(title: String, startTime: Long, onClose: () -> Unit) {
    val language = LocalLanguage.current
    val elapsed by produceState(initialValue = (System.currentTimeMillis() - startTime) / 1000) {
        while (true) {
            value = (System.currentTimeMillis() - startTime) / 1000
            delay(1000)
        }
    }
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onClose) {
            Icon(Icons.Rounded.Close, contentDescription = "Close")
        }
        Column(Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                "${formatClock(elapsed)} · ${langText(language, "devam ediyor", "in progress")}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        InfoPill(
            text = formatClock(elapsed),
            color = MaterialTheme.colorScheme.primaryContainer,
            textColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}

@Composable
private fun WorkoutProgressCard(state: WorkoutUiState, language: com.gymflow.app.data.AppLanguage) {
    SoftCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ProgressRing(progress = state.progress, modifier = Modifier.size(66.dp), strokeWidth = 8.dp) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "${state.completedSets}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "/${state.totalSets}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    langText(language, "Antrenman ilerlemesi", "Workout progress"),
                    style = MaterialTheme.typography.titleSmall
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    "${state.items.size} ${langText(language, "hareket", "exercises")} · " +
                        "${formatVolume(state.volume, state.settings.weightUnit)} ${unitString(state.settings.weightUnit)} " +
                        langText(language, "hacim", "volume"),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { state.progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape)
                )
            }
        }
    }
}

@Composable
private fun RestTimerCard(
    state: WorkoutUiState,
    language: com.gymflow.app.data.AppLanguage,
    onStart: () -> Unit,
    onExtend: () -> Unit,
    onSkip: () -> Unit
) {
    val endAt = state.settings.restEndAt
    val duration = state.settings.restDuration.coerceAtLeast(1)
    val now by produceState(System.currentTimeMillis(), endAt) {
        while (endAt > System.currentTimeMillis()) {
            value = System.currentTimeMillis()
            delay(500)
        }
        value = System.currentTimeMillis()
    }
    val remaining = ((endAt - now) / 1000).coerceAtLeast(0)

    if (endAt > now && remaining > 0) {
        SoftCard(
            Modifier.fillMaxWidth(),
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Rounded.Timer,
                    null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        langText(language, "Dinlenme", "Rest"),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        formatClock(remaining),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontWeight = FontWeight.Bold
                    )
                }
                TextButton(onClick = onExtend) {
                    Text("+15s", color = MaterialTheme.colorScheme.onPrimaryContainer)
                }
                TextButton(onClick = onSkip) {
                    Text(langText(language, "Atla", "Skip"), color = MaterialTheme.colorScheme.onPrimaryContainer)
                }
            }
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { remaining.toFloat() / duration.toFloat() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(CircleShape),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.4f)
            )
        }
    } else {
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(onClick = onStart, shape = CircleShape) {
                Icon(Icons.Rounded.Timer, null, modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    langText(
                        language,
                        "Dinlenme ${state.settings.defaultRestSeconds}s",
                        "Rest ${state.settings.defaultRestSeconds}s"
                    )
                )
            }
            Spacer(Modifier.width(8.dp))
            Text(
                langText(
                    language,
                    "Seti tamamlayınca otomatik başlar.",
                    "Starts automatically when you finish a set."
                ),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ExerciseCard(
    item: WorkoutExerciseEntity,
    sets: List<SetEntity>,
    exercise: ExerciseEntity?,
    previous: HistorySet?,
    state: WorkoutUiState,
    language: com.gymflow.app.data.AppLanguage,
    onToggle: (SetEntity, Int, Double) -> Unit,
    onWeight: (SetEntity, Double) -> Unit,
    onAddSet: () -> Unit,
    onRemoveSet: (SetEntity) -> Unit,
    onReplace: () -> Unit,
    onRemove: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onToggleDone: () -> Unit,
    onTogglePain: () -> Unit,
    onNotes: (String) -> Unit
) {
    var menuOpen by remember { mutableStateOf(false) }
    var notesOpen by remember { mutableStateOf(false) }
    var note by remember(item.id) { mutableStateOf(item.notes) }
    val unit = state.settings.weightUnit

    SoftCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (exercise != null) {
                ExerciseImage(
                    exercise = exercise,
                    modifier = Modifier.size(58.dp),
                    autoplay = false,
                    showHint = false
                )
            } else {
                Box(
                    Modifier
                        .size(58.dp)
                        .clip(MaterialTheme.shapes.medium)
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.FitnessCenter, null, tint = MaterialTheme.colorScheme.primary)
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    if (language == com.gymflow.app.data.AppLanguage.EN) item.nameEn else item.nameTr,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    "${item.muscle.label(language)} · ${item.targetSets} × ${item.targetReps}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (item.stoppedForPain) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.Warning,
                            null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            langText(language, "Ağrı nedeniyle durduruldu", "Stopped for pain"),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
            if (item.isCompleted) {
                Icon(
                    Icons.Rounded.Check,
                    null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            }
            Box {
                IconButton(onClick = { menuOpen = true }) {
                    Icon(Icons.Rounded.MoreVert, contentDescription = "Options")
                }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    DropdownMenuItem(
                        text = { Text(langText(language, "Yukarı taşı", "Move up")) },
                        onClick = { menuOpen = false; onMoveUp() }
                    )
                    DropdownMenuItem(
                        text = { Text(langText(language, "Aşağı taşı", "Move down")) },
                        onClick = { menuOpen = false; onMoveDown() }
                    )
                    DropdownMenuItem(
                        text = { Text(langText(language, "Değiştir", "Replace")) },
                        leadingIcon = { Icon(Icons.Rounded.SwapHoriz, null) },
                        onClick = { menuOpen = false; onReplace() }
                    )
                    DropdownMenuItem(
                        text = { Text(langText(language, "Not ekle", "Add note")) },
                        onClick = { menuOpen = false; notesOpen = !notesOpen }
                    )
                    DropdownMenuItem(
                        text = {
                            Text(
                                if (item.stoppedForPain) {
                                    langText(language, "Ağrı işaretini kaldır", "Clear pain flag")
                                } else {
                                    langText(language, "Ağrı nedeniyle durdur", "Stop for pain")
                                }
                            )
                        },
                        onClick = { menuOpen = false; onTogglePain() }
                    )
                    DropdownMenuItem(
                        text = {
                            Text(
                                if (item.isCompleted) {
                                    langText(language, "Tamamlanmadı yap", "Mark unfinished")
                                } else {
                                    langText(language, "Hareketi tamamla", "Mark exercise done")
                                }
                            )
                        },
                        onClick = { menuOpen = false; onToggleDone() }
                    )
                    DropdownMenuItem(
                        text = {
                            Text(
                                langText(language, "Egzersizi çıkar", "Remove exercise"),
                                color = MaterialTheme.colorScheme.error
                            )
                        },
                        leadingIcon = {
                            Icon(
                                Icons.Rounded.DeleteOutline,
                                null,
                                tint = MaterialTheme.colorScheme.error
                            )
                        },
                        onClick = { menuOpen = false; onRemove() }
                    )
                }
            }
        }

        if (state.settings.showPrevious && previous != null) {
            Spacer(Modifier.height(8.dp))
            Text(
                langText(
                    language,
                    "Önceki: ${formatWeight(convertWeight(previous.weight, previous.unit, unit), unit)} ${
                        unitString(unit)
                    } × ${previous.reps}",
                    "Previous: ${formatWeight(convertWeight(previous.weight, previous.unit, unit), unit)} ${
                        unitString(unit)
                    } × ${previous.reps}"
                ),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                langText(language, "Set", "Set"),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.width(34.dp)
            )
            Text(
                langText(language, "Kilo (${unitString(unit)})", "Weight (${unitString(unit)})"),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
            Text(
                langText(language, "Tekrar", "Reps"),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.width(68.dp)
            )
            Spacer(Modifier.width(76.dp))
        }
        Spacer(Modifier.height(6.dp))

        sets.forEach { set ->
            SetRow(
                set = set,
                unit = unit,
                onToggle = { reps, weight -> onToggle(set, reps, weight) },
                onRemove = { onRemoveSet(set) }
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onAddSet) {
                Icon(Icons.Rounded.Add, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(langText(language, "Set ekle", "Add set"))
            }
            Spacer(Modifier.weight(1f))
            Text(
                sets.count { it.isCompleted }.toString() + " / " + sets.size,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (notesOpen) {
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(
                value = note,
                onValueChange = {
                    note = it
                    onNotes(it)
                },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text(langText(language, "Hareket notu…", "Exercise note…")) },
                minLines = 2
            )
        } else if (item.notes.isNotBlank()) {
            Spacer(Modifier.height(6.dp))
            Text(
                item.notes,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SetRow(
    set: SetEntity,
    unit: com.gymflow.app.data.WeightUnit,
    onToggle: (Int, Double) -> Unit,
    onRemove: () -> Unit
) {
    var weightText by remember(set.id, unit) {
        mutableStateOf(formatWeight(convertWeight(set.weight, set.unit, unit), unit))
    }
    var repsText by remember(set.id) { mutableStateOf(set.reps.takeIf { it > 0 }?.toString().orEmpty()) }

    val accent = if (set.isCompleted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
    val contentColor = if (set.isCompleted) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant

    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(accent),
            contentAlignment = Alignment.Center
        ) {
            Text("${set.setNumber}", style = MaterialTheme.typography.labelMedium, color = contentColor)
        }
        Spacer(Modifier.width(6.dp))
        NumberField(
            value = weightText,
            onValueChange = { weightText = it },
            placeholder = "0",
            modifier = Modifier.weight(1f),
            decimal = true
        )
        Spacer(Modifier.width(8.dp))
        NumberField(
            value = repsText,
            onValueChange = { repsText = it },
            placeholder = "0",
            modifier = Modifier.width(60.dp),
            decimal = false
        )
        Spacer(Modifier.width(8.dp))
        Box(
            Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(if (set.isCompleted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                .clickable {
                    val weight = weightText.replace(',', '.').toDoubleOrNull() ?: set.weight
                    val reps = repsText.toIntOrNull() ?: set.reps
                    onToggle(reps, weight)
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Rounded.Check,
                contentDescription = "Complete set",
                tint = if (set.isCompleted) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(19.dp)
            )
        }
        Spacer(Modifier.width(4.dp))
        IconButton(onClick = onRemove, modifier = Modifier.size(32.dp)) {
            Icon(
                Icons.Rounded.Close,
                contentDescription = "Remove set",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun NumberField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    decimal: Boolean
) {
    BasicTextField(
        value = value,
        onValueChange = { text ->
            val filtered = text.filter { it.isDigit() || (decimal && (it == '.' || it == ',')) }
            onValueChange(filtered.take(6))
        },
        modifier = modifier
            .clip(MaterialTheme.shapes.small)
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
            .padding(horizontal = 10.dp, vertical = 9.dp),
        textStyle = TextStyle(
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface
        ),
        keyboardOptions = KeyboardOptions(
            keyboardType = if (decimal) KeyboardType.Decimal else KeyboardType.Number
        ),
        singleLine = true,
        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        decorationBox = { inner ->
            if (value.isEmpty()) {
                Text(
                    placeholder,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                )
            }
            inner()
        }
    )
}

@Composable
private fun FinishDialog(
    workoutName: String,
    completedSets: Int,
    totalSets: Int,
    language: com.gymflow.app.data.AppLanguage,
    onDismiss: () -> Unit,
    onConfirm: (Int, String) -> Unit
) {
    var rating by remember { mutableStateOf(3) }
    var notes by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(langText(language, "Antrenmanı bitir", "Finish workout")) },
        text = {
            Column {
                Text(workoutName, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                Text(
                    langText(
                        language,
                        "$completedSets / $totalSets set tamamlandı. Tamamlanmamış setler geçmişe kaydedilmez.",
                        "$completedSets / $totalSets sets completed. Unfinished sets are not saved to history."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(14.dp))
                Text(
                    langText(language, "Nasıl geçti?", "How did it feel?"),
                    style = MaterialTheme.typography.titleSmall
                )
                Spacer(Modifier.height(6.dp))
                Row {
                    (1..5).forEach { star ->
                        Icon(
                            if (star <= rating) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                            contentDescription = "$star",
                            tint = if (star <= rating) MaterialTheme.colorScheme.tertiary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .size(30.dp)
                                .clickable { rating = star }
                                .padding(2.dp)
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it.take(300) },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text(langText(language, "Not (isteğe bağlı)", "Notes (optional)")) },
                    minLines = 2
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(rating, notes) }) {
                Text(langText(language, "Kaydet ve Bitir", "Save & finish"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(langText(language, "Vazgeç", "Cancel"))
            }
        }
    )
}

@Composable
private fun ExercisePickerSheet(
    exercises: List<ExerciseEntity>,
    language: com.gymflow.app.data.AppLanguage,
    replacing: Boolean,
    onDismiss: () -> Unit,
    onPick: (ExerciseEntity) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val needle = query.trim().lowercase()
    val filtered = exercises
        .filter {
            needle.isBlank() ||
                it.nameTr.lowercase().contains(needle) ||
                it.nameEn.lowercase().contains(needle) ||
                it.muscle.name.lowercase().contains(needle)
        }
        .sortedBy { it.nameEn }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
            Text(
                if (replacing) {
                    langText(language, "Egzersizi değiştir", "Replace exercise")
                } else {
                    langText(language, "Egzersiz ekle", "Add exercise")
                },
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(Modifier.height(10.dp))
            SearchField(
                value = query,
                onValueChange = { query = it },
                placeholder = langText(language, "Ara…", "Search…")
            )
            Spacer(Modifier.height(10.dp))
        }
        LazyColumn(
            modifier = Modifier.fillMaxWidth().height(420.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(filtered, key = { it.id }) { exercise ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.medium)
                        .clickable { onPick(exercise) }
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ExerciseImage(
                        exercise,
                        modifier = Modifier.size(48.dp),
                        autoplay = false,
                        showHint = false
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            exercise.displayName(language),
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            "${exercise.muscle.label(language)} · ${exercise.equipment.label(language)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(Icons.Rounded.Add, null, tint = MaterialTheme.colorScheme.primary)
                }
            }
        }
        Spacer(Modifier.height(20.dp))
    }
}
