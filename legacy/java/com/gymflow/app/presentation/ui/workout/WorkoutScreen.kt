package com.gymflow.app.presentation.ui.workout

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.gymflow.app.data.database.entity.Set
import com.gymflow.app.data.database.entity.Workout
import com.gymflow.app.data.database.entity.WorkoutExercise
import com.gymflow.app.presentation.ui.common.CircularProgressWithPercent
import com.gymflow.app.presentation.ui.common.DifficultyBadge
import com.gymflow.app.presentation.ui.common.EquipmentBadge
import com.gymflow.app.presentation.ui.common.ExerciseImage
import com.gymflow.app.presentation.ui.common.GymFlowTheme
import com.gymflow.app.presentation.ui.common.MuscleGroupBadge
import com.gymflow.app.presentation.ui.common.SectionHeader
import com.gymflow.app.presentation.ui.workout.components.SetRow
import kotlinx.coroutines.flow.collectAsStateWithLifecycle
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

@Composable
fun WorkoutScreen(
    programId: Long? = null,
    programDayId: Long? = null,
    viewModel: WorkoutViewModel = hiltViewModel()
) {
    val workout by viewModel.workout.collectAsStateWithLifecycle()
    val exercises by viewModel.exercises.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val elapsedTime by viewModel.elapsedTime.collectAsStateWithLifecycle(initialValue = 0L)
    val showExerciseDetail by viewModel.showExerciseDetail.collectAsStateWithLifecycle()

    // Start workout if not started
    androidx.compose.runtime.LaunchedEffect(programId, programDayId) {
        if (workout == null && !isLoading) {
            viewModel.startWorkout(programId, programDayId)
        }
    }

    if (workout == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    val progress = if (workout.totalSets > 0) workout.completedSets.toFloat() / workout.totalSets else 0f

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Top
        ) {
            // Top bar with progress
            TopAppBar(
                title = {
                    Text(
                        text = workout.name,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    androidx.compose.material3.IconButton(
                        onClick = { /* Show exit confirmation */ }
                    ) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Default.Close,
                            contentDescription = "Kapat"
                        )
                    }
                },
                actions = {
                    // Timer
                    Box(
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .width(80.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = formatDuration(elapsedTime),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                            color = GymFlowTheme.colorScheme.onSurface
                        )
                    }

                    // Progress
                    CircularProgressWithPercent(
                        progress = progress,
                        modifier = Modifier.size(40.dp).padding(end = 8.dp),
                        strokeWidth = 4f,
                        textSize = 12f
                    )

                    // Complete button
                    if (progress > 0) {
                        androidx.compose.material3.TextButton(
                            onClick = { /* Show complete dialog */ },
                            modifier = Modifier.padding(end = 8.dp)
                        ) {
                            Text(text = "Bitir", fontWeight = FontWeight.Medium)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = GymFlowTheme.colorScheme.surface,
                    titleContentColor = GymFlowTheme.colorScheme.onSurface
                )
            )

            // Exercise list
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                itemsIndexed(exercises) { index, exercise ->
                    WorkoutExerciseCard(
                        exercise = exercise,
                        index = index,
                        sets = viewModel.getSets(exercise.id!!),
                        onSetClick = { setNumber, reps, weight, rpe ->
                            viewModel.completeSet(exercise.id!!, setNumber, reps, weight, rpe)
                        },
                        onAddSet = { viewModel.addSet(exercise.id!!) },
                        onRemoveSet = { setNumber -> viewModel.removeSet(exercise.id!!, setNumber) },
                        onNotesChange = { notes -> viewModel.updateExerciseNotes(exercise.id!!, notes) },
                        onDifficultyRating = { rating -> viewModel.updateExerciseDifficultyRating(exercise.id!!, rating) },
                        onExerciseClick = { viewModel.showExerciseDetail(exercise.exerciseId) },
                        onReorder = { fromIndex, toIndex -> viewModel.reorderExercises(fromIndex, toIndex) }
                    )
                }
            }
        }

        // Exercise detail overlay
        showExerciseDetail?.let { exerciseId ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.5f))
            ) {
                ExerciseDetailDialog(
                    exerciseId = exerciseId,
                    onDismiss = { viewModel.hideExerciseDetail() }
                )
            }
        }
    }
}

@Composable
fun WorkoutExerciseCard(
    exercise: WorkoutExercise,
    index: Int,
    sets: List<Set>,
    onSetClick: (Int, Int, Double, Double) -> Unit,
    onAddSet: () -> Unit,
    onRemoveSet: (Int) -> Unit,
    onNotesChange: (String) -> Unit,
    onDifficultyRating: (Int) -> Unit,
    onExerciseClick: () -> Unit,
    onReorder: (Int, Int) -> Unit
) {
    var expanded by remember { mutableStateOf(true) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = if (exercise.isCompleted) GymFlowTheme.colorScheme.primaryContainer.copy(alpha = 0.3f) else GymFlowTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            // Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .pointerInput(Unit) {
                        androidx.compose.foundation.gestures.detectTapGestures(onTap = { expanded = !expanded })
                    }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Drag handle
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Default.DragIndicator,
                            contentDescription = "Sürükle",
                            tint = GymFlowTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .size(24.dp)
                                .padding(end = 8.dp)
                        )

                        // Exercise image
                        ExerciseImage(
                            imageUrl = "",
                            modifier = Modifier.size(48.dp)
                        )

                        Column {
                            Text(
                                text = exercise.exerciseNameTr,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = GymFlowTheme.colorScheme.onSurface
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                MuscleGroupBadge(muscleGroup = exercise.muscleGroup)
                                EquipmentBadge(
                                    equipment = com.gymflow.app.data.database.entity.Equipment.values()
                                        .firstOrNull { it.displayNameTr == exercise.exerciseNameTr }
                                    ?: com.gymflow.app.data.database.entity.Equipment.BODYWEIGHT
                                )
                            }
                        }
                    }

                    // Set completion indicator
                    Column(
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = "${exercise.completedSets}/${exercise.targetSets}",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (exercise.isCompleted) GymFlowTheme.colorScheme.primary else GymFlowTheme.colorScheme.onSurface
                        )
                        if (exercise.isCompleted) {
                            Icon(
                                imageVector = androidx.compose.material.icons.Icons.Default.CheckCircle,
                                contentDescription = "Tamamlandı",
                                tint = GymFlowTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            // Expanded content
            if (expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Sets
                    sets.forEach { set ->
                        SetRow(
                            set = set,
                            exerciseId = exercise.id!!,
                            onClick = { reps, weight, rpe ->
                                onSetClick(set.setNumber, reps, weight, rpe)
                            },
                            onRemove = {
                                if (sets.size > 1) onRemoveSet(set.setNumber)
                            }
                        )
                    }

                    // Add set button
                    if (sets.size < exercise.targetSets + 3) { // Allow up to 3 extra sets
                        androidx.compose.material3.OutlinedButton(
                            onClick = onAddSet,
                            modifier = Modifier.fillMaxWidth(),
                            colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
                                contentColor = GymFlowTheme.colorScheme.primary,
                                borderColor = GymFlowTheme.colorScheme.primary
                            )
                        ) {
                            Icon(
                                imageVector = androidx.compose.material.icons.Icons.Default.Add,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp).padding(end = 8.dp)
                            )
                            Text(text = "Set Ekle", fontWeight = FontWeight.Medium)
                        }
                    }

                    // Notes
                    androidx.compose.material3.TextField(
                        value = exercise.notes,
                        onValueChange = onNotesChange,
                        label = { Text("Notlar") },
                        placeholder = { Text("Bu hareket için not ekle...") },
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        singleLine = true
                    )

                    // Difficulty rating
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(text = "Zorluk:", fontSize = 14.sp, color = GymFlowTheme.colorScheme.onSurfaceVariant)
                        (1..10).forEach { rating ->
                            val isSelected = exercise.difficultyRating >= rating
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .background(
                                        if (isSelected) GymFlowTheme.colorScheme.tertiary else GymFlowTheme.colorScheme.surfaceVariant,
                                        androidx.compose.foundation.shape.RoundedCornerShape(8.dp)
                                    )
                                    .pointerInput(Unit) {
                                        androidx.compose.foundation.gestures.detectTapGestures {
                                            onDifficultyRating(rating)
                                        }
                                    }
                            ) {
                                Text(
                                    text = "$rating",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) GymFlowTheme.colorScheme.onTertiary else GymFlowTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.align(Alignment.Center)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

fun formatDuration(millis: Long): String {
    val hours = millis / (1000 * 60 * 60)
    val minutes = (millis % (1000 * 60 * 60)) / (1000 * 60)
    val seconds = (millis % (1000 * 60)) / 1000
    return if (hours > 0) String.format("%02d:%02d:%02d", hours, minutes, seconds)
    else String.format("%02d:%02d", minutes, seconds)
}

@Composable
fun ExerciseDetailDialog(
    exerciseId: String,
    onDismiss: () -> Unit
) {
    // Simplified - would show full exercise detail
    androidx.compose.material3.Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .height(400.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(text = "Hareket Detayı: $exerciseId", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text(text = "Burada hareketin nasıl yapıldığı, fotoğrafları, GIF'i vb. gösterilecek.", fontSize = 14.sp, color = GymFlowTheme.colorScheme.onSurfaceVariant)
            Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                Text(text = "Kapat")
            }
        }
    }
}