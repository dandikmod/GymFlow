package com.gymflow.app.presentation.ui.workout

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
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
import com.gymflow.app.data.repository.WorkoutRepository
import com.gymflow.app.presentation.ui.common.CircularProgressWithPercent
import com.gymflow.app.presentation.ui.common.GymFlowTheme
import com.gymflow.app.presentation.ui.common.MuscleGroupBadge
import com.gymflow.app.presentation.ui.common.SectionHeader
import com.gymflow.app.presentation.ui.common.StatTile
import kotlinx.coroutines.flow.collectAsStateWithLifecycle

@Composable
fun WorkoutSummaryScreen(
    workoutId: Long,
    viewModel: WorkoutSummaryViewModel = hiltViewModel()
) {
    val workout by viewModel.workout.collectAsStateWithLifecycle()
    val exercises by viewModel.exercises.collectAsStateWithLifecycle()
    val setsMap by viewModel.setsMap.collectAsStateWithLifecycle()

    androidx.compose.runtime.LaunchedEffect(workoutId) {
        viewModel.loadWorkout(workoutId)
    }

    if (workout == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            androidx.compose.material3.CircularProgressIndicator()
        }
        return
    }

    val totalVolume = exercises.sumOf { exercise ->
        setsMap[exercise.id!!]?.sumOf { it.weight * it.reps } ?: 0.0
    }

    val totalReps = exercises.sumOf { exercise ->
        setsMap[exercise.id!!]?.sumOf { it.reps } ?: 0
    }

    val musclesWorked = exercises.filter { it.completedSets > 0 }.map { it.muscleGroup }.distinct()

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Top
        ) {
            TopAppBar(
                title = { Text("Antrenman Özeti") },
                navigationIcon = {
                    androidx.compose.material3.IconButton(onClick = { /* Navigate back */ }) {
                        Icon(imageVector = androidx.compose.material.icons.Icons.Default.ArrowBack, contentDescription = "Geri")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = GymFlowTheme.colorScheme.surface,
                    titleContentColor = GymFlowTheme.colorScheme.onSurface
                )
            )

            androidx.compose.foundation.layout.Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
                    .verticalScroll(androidx.compose.foundation.rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // Completion animation
                androidx.compose.foundation.layout.Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.CenterHorizontals
                ) {
                    CircularProgressWithPercent(
                        progress = 1f,
                        modifier = Modifier.size(120.dp),
                        strokeWidth = 10f,
                        textSize = 32f
                    )
                }

                // Main stats
                androidx.compose.foundation.layout.Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatTile(
                        title = "Süre",
                        value = formatDuration(workout.duration),
                        icon = androidx.compose.material.icons.Icons.Default.Timer,
                        color = GymFlowTheme.colorScheme.primary
                    )
                    StatTile(
                        title = "Hareket",
                        value = exercises.count { it.completedSets > 0 }.toString(),
                        icon = androidx.compose.material.icons.Icons.Default.FitnessCenter,
                        color = GymFlowTheme.colorScheme.tertiary
                    )
                    StatTile(
                        title = "Set",
                        value = workout.completedSets.toString(),
                        icon = androidx.compose.material.icons.Icons.Default.FormatListNumbered,
                        color = GymFlowTheme.colorScheme.error
                    )
                }

                androidx.compose.foundation.layout.Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatTile(
                        title = "Toplam Tekrar",
                        value = totalReps.toString(),
                        icon = androidx.compose.material.icons.Icons.Default.Repeat,
                        color = GymFlowTheme.colorScheme.secondary
                    )
                    StatTile(
                        title = "Volüm",
                        value = "${(totalVolume / 1000).toString().substringBeforeLast(".")}k kg",
                        icon = androidx.compose.material.icons.Icons.Default.MonitorWeight,
                        color = GymFlowTheme.colorScheme.error
                    )
                }

                // Muscles worked
                if (musclesWorked.isNotEmpty()) {
                    SectionHeader(title = "Çalışan Kas Grupları") {
                        androidx.compose.foundation.layout.Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            musclesWorked.forEach { muscle ->
                                MuscleGroupBadge(muscleGroup = muscle)
                            }
                        }
                    }
                }

                // Exercise details
                SectionHeader(title = "Yapılan Hareketler") {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(exercises.filter { it.completedSets > 0 }) { exercise ->
                            val exerciseSets = setsMap[exercise.id!!] ?: emptyList()
                            val exerciseVolume = exerciseSets.sumOf { it.weight * it.reps }
                            val exerciseReps = exerciseSets.sumOf { it.reps }
                            val maxWeight = exerciseSets.maxByOrNull { it.weight }?.weight ?: 0.0

                            Card(
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                androidx.compose.foundation.layout.Column(
                                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    androidx.compose.foundation.layout.Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = exercise.exerciseNameTr,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = GymFlowTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "${exercise.completedSets} set",
                                            fontSize = 14.sp,
                                            color = GymFlowTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    androidx.compose.foundation.layout.Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                                    ) {
                                        StatItem("Tekrar", exerciseReps.toString())
                                        StatItem("Volüm", "${(exerciseVolume / 1000).toString().substringBeforeLast(".")}k kg")
                                        StatItem("Max Kilo", "${maxWeight.toInt()} kg")
                                    }
                                }
                            }
                        }
                    }
                }

                // Rating and notes
                SectionHeader(title = "Değerlendirme") {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(text = "Bu antrenmanı nasıl buldun?", fontSize = 16.sp, color = GymFlowTheme.colorScheme.onSurface)
                        RatingBar(rating = viewModel.rating, onRatingChange = { viewModel.rating = it })

                        androidx.compose.material3.TextField(
                            value = viewModel.notes,
                            onValueChange = { viewModel.notes = it },
                            label = { Text("Notlar (opsiyonel)") },
                            placeholder = { Text("Antrenman hakkında notlar...") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = false,
                            maxLines = 4
                        )
                    }
                }

                // Save button
                Button(
                    onClick = { viewModel.saveSummary() },
                    modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = GymFlowTheme.colorScheme.primary,
                        contentColor = GymFlowTheme.colorScheme.onPrimary
                    )
                ) {
                    Text(text = "Kaydet ve Ana Sayfaya Dön", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun StatItem(label: String, value: String) {
    Column(
        modifier = Modifier.weight(1f),
        horizontalAlignment = Alignment.CenterHorizontals
    ) {
        Text(text = value, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = GymFlowTheme.colorScheme.onSurface)
        Text(text = label, fontSize = 11.sp, color = GymFlowTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun RatingBar(rating: Int, onRatingChange: (Int) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        (1..5).forEach { star ->
            val isFilled = star <= rating
            IconButton(onClick = { onRatingChange(star) }) {
                Icon(
                    imageVector = if (isFilled)
                        androidx.compose.material.icons.Icons.Default.Star
                    else
                        androidx.compose.material.icons.Icons.Default.StarBorder,
                    contentDescription = "Yıldız $star",
                    tint = if (isFilled) GymFlowTheme.colorScheme.tertiary else GymFlowTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(32.dp)
                )
            }
        }
    }
}

class WorkoutSummaryViewModel @Inject constructor(
    private val workoutRepository: WorkoutRepository
) : androidx.lifecycle.ViewModel() {

    private val _workout = androidx.lifecycle.mutableStateOf<Workout?>(null)
    val workout: androidx.lifecycle.StateFlow<Workout?> = _workout

    private val _exercises = androidx.lifecycle.mutableStateOf<List<WorkoutExercise>>(emptyList())
    val exercises: androidx.lifecycle.StateFlow<List<WorkoutExercise>> = _exercises

    private val _setsMap = androidx.lifecycle.mutableStateOf<Map<Long, List<Set>>>(emptyMap())
    val setsMap: androidx.lifecycle.StateFlow<Map<Long, List<Set>>> = _setsMap

    var rating = 5
    var notes = ""

    fun loadWorkout(workoutId: Long) {
        androidx.lifecycle.viewModelScope.launch {
            _workout.value = workoutRepository.getByIdSync(workoutId)
            val exercises = workoutRepository.getExercisesByWorkoutIdSync(workoutId)
            _exercises.value = exercises

            val setsMap = mutableMapOf<Long, List<Set>>()
            for (exercise in exercises) {
                setsMap[exercise.id!!] = workoutRepository.getSetsByWorkoutExerciseIdSync(exercise.id!!)
            }
            _setsMap.value = setsMap.toMap()
        }
    }

    fun saveSummary() {
        val workout = _workout.value ?: return
        // Update workout with rating and notes
        // Navigate back to home
    }
}

fun formatDuration(millis: Long): String {
    val hours = millis / (1000 * 60 * 60)
    val minutes = (millis % (1000 * 60 * 60)) / (1000 * 60)
    return if (hours > 0) "${hours}s ${minutes}dk" else "${minutes}dk"
}