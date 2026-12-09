package com.gymflow.app.presentation.ui.onboarding.steps

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.gymflow.app.data.database.entity.Exercise
import com.gymflow.app.data.database.entity.MuscleGroup
import com.gymflow.app.data.repository.ExerciseRepository
import com.gymflow.app.presentation.ui.common.GymFlowTheme
import com.gymflow.app.presentation.ui.common.MuscleGroupBadge
import com.gymflow.app.presentation.ui.common.SelectionCard
import com.gymflow.app.presentation.ui.onboarding.OnboardingViewModel
import kotlinx.coroutines.flow.collectAsStateWithLifecycle
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.distinctUntilChanged

@Composable
fun CurrentExercisesStep(
    onNext: () -> Unit,
    onBack: () -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel(),
    exerciseRepository: ExerciseRepository
) {
    val selectedExercises by viewModel.currentExercises.collectAsStateWithLifecycle()
    val allExercises by exerciseRepository.getAll().collectAsStateWithLifecycle(initialValue = emptyList())
    val searchQuery = androidx.compose.runtime.mutableStateOf("")

    // Group exercises by muscle group for filtering
    val muscleGroups = listOf(
        MuscleGroup.CHEST, MuscleGroup.BACK, MuscleGroup.SHOULDERS,
        MuscleGroup.BICEPS, MuscleGroup.TRICEPS, MuscleGroup.QUADRICEPS,
        MuscleGroup.HAMSTRINGS, MuscleGroup.GLUTES, MuscleGroup.ABS
    )

    val filteredExercises = androidx.compose.runtime.derivedStateOf {
        allExercises.filter { exercise ->
            val matchesSearch = searchQuery.value.isBlank() ||
                exercise.nameTr.lowercase().contains(searchQuery.value.lowercase()) ||
                exercise.nameEn.lowercase().contains(searchQuery.value.lowercase())
            matchesSearch
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Top
    ) {
        // Top bar with search
        TopAppBar(
            title = { Text("Şu An Yaptığın Egzersizler") },
            navigationIcon = {
                androidx.compose.material3.IconButton(onClick = onBack) {
                    androidx.compose.material3.Icon(
                        imageVector = androidx.compose.material.icons.Icons.Default.ArrowBack,
                        contentDescription = "Geri"
                    )
                }
            },
            actions = {
                if (selectedExercises.isNotEmpty()) {
                    Text(
                        text = "${selectedExercises.size} seçildi",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(end = 16.dp)
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = GymFlowTheme.colorScheme.surface,
                titleContentColor = GymFlowTheme.colorScheme.onSurface
            )
        )

        // Search bar
        androidx.compose.material3.TextField(
            value = searchQuery.value,
            onValueChange = { searchQuery.value = it },
            label = { Text("Egzersiz ara...") },
            leadingIcon = { androidx.compose.material3.Icon(androidx.compose.material.icons.Icons.Default.Search, contentDescription = null) },
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            singleLine = true
        )

        // Muscle group filters
        androidx.compose.foundation.layout.Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .horizontalScroll(androidx.compose.foundation.rememberScrollState())
        ) {
            muscleGroups.forEach { group ->
                MuscleGroupBadge(muscleGroup = group, modifier = Modifier.padding(end = 8.dp))
            }
        }

        // Exercise list
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filteredExercises.value) { exercise ->
                val isSelected = exercise.id in selectedExercises
                SelectionCard(
                    modifier = Modifier.fillMaxWidth(),
                    isSelected = isSelected,
                    onClick = { viewModel.toggleCurrentExercise(exercise.id) }
                ) {
                    androidx.compose.foundation.layout.Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        androidx.compose.foundation.layout.Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Exercise image placeholder
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .background(GymFlowTheme.colorScheme.surfaceVariant, androidx.compose.foundation.shape.RoundedCornerShape(8.dp))
                                    .clip(androidx.compose.foundation.shape.RoundedCornerShape(8.dp))
                                    .padding(end = 12.dp)
                            ) {
                                androidx.compose.material3.Icon(
                                    imageVector = androidx.compose.material.icons.Icons.Default.FitnessCenter,
                                    contentDescription = null,
                                    tint = GymFlowTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f),
                                    modifier = Modifier.align(Alignment.Center)
                                )
                            }
                            androidx.compose.foundation.layout.Column {
                                Text(
                                    text = exercise.nameTr,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = GymFlowTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = exercise.nameEn,
                                    fontSize = 12.sp,
                                    color = GymFlowTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        androidx.compose.foundation.layout.Column(
                            horizontalAlignment = Alignment.End
                        ) {
                            MuscleGroupBadge(muscleGroup = exercise.muscleGroup, modifier = Modifier.padding(bottom = 4.dp))
                            if (isSelected) {
                                Icon(
                                    imageVector = androidx.compose.material.icons.Icons.Default.CheckCircle,
                                    contentDescription = "Seçili",
                                    tint = GymFlowTheme.colorScheme.primary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}