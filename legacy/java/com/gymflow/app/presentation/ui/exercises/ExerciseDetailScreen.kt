package com.gymflow.app.presentation.ui.exercises

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import com.gymflow.app.presentation.ui.common.DifficultyBadge
import com.gymflow.app.presentation.ui.common.EquipmentBadge
import com.gymflow.app.presentation.ui.common.ExerciseImage
import com.gymflow.app.presentation.ui.common.GymFlowTheme
import com.gymflow.app.presentation.ui.common.MuscleGroupBadge
import com.gymflow.app.presentation.ui.common.SectionHeader
import kotlinx.coroutines.flow.collectAsStateWithLifecycle

@Composable
fun ExerciseDetailScreen(
    exerciseId: String,
    viewModel: ExerciseDetailViewModel = hiltViewModel()
) {
    val exercise by viewModel.exercise.collectAsStateWithLifecycle()

    androidx.compose.runtime.LaunchedEffect(exerciseId) {
        viewModel.loadExercise(exerciseId)
    }

    if (exercise == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            androidx.compose.material3.CircularProgressIndicator()
        }
        return
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Top
        ) {
            TopAppBar(
                title = { Text(exercise.nameTr) },
                navigationIcon = {
                    androidx.compose.material3.IconButton(
                        onClick = { /* Navigate back */ }
                    ) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Default.ArrowBack,
                            contentDescription = "Geri"
                        )
                    }
                },
                actions = {
                    androidx.compose.material3.IconButton(onClick = { /* Toggle favorite */ }) {
                        Icon(
                            imageVector = if (exercise.isFavorite)
                                androidx.compose.material.icons.Icons.Default.Favorite
                            else
                                androidx.compose.material.icons.Icons.Default.FavoriteBorder,
                            contentDescription = "Favori",
                            tint = if (exercise.isFavorite) GymFlowTheme.colorScheme.error else GymFlowTheme.colorScheme.onSurface
                        )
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
                // Exercise image
                ExerciseImage(
                    imageUrl = exercise.startImageUrl,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(androidx.compose.foundation.shape.RoundedCornerShape(16.dp))
                )

                // Badges
                androidx.compose.foundation.layout.Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MuscleGroupBadge(muscleGroup = exercise.muscleGroup)
                    EquipmentBadge(equipment = exercise.equipment)
                    DifficultyBadge(difficulty = exercise.difficulty)
                }

                // Description
                SectionHeader(title = "Açıklama") {
                    Text(
                        text = exercise.descriptionTr,
                        fontSize = 14.sp,
                        color = GymFlowTheme.colorScheme.onSurface,
                        lineHeight = 22.sp
                    )
                }

                // Instructions
                SectionHeader(title = "Nasıl Uygulanır") {
                    androidx.compose.foundation.layout.Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        exercise.instructionsTr.forEachIndexed { index, instruction ->
                            androidx.compose.foundation.layout.Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Top
                            ) {
                                Text(
                                    text = "${index + 1}.",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = GymFlowTheme.colorScheme.primary,
                                    modifier = Modifier.padding(end = 8.dp).width(24.dp)
                                )
                                Text(
                                    text = instruction,
                                    fontSize = 14.sp,
                                    color = GymFlowTheme.colorScheme.onSurface,
                                    lineHeight = 22.sp
                                )
                            }
                        }
                    }
                }

                // Breathing
                SectionHeader(title = "Nefes Alma") {
                    Text(
                        text = exercise.breathingTr,
                        fontSize = 14.sp,
                        color = GymFlowTheme.colorScheme.onSurface,
                        lineHeight = 22.sp
                    )
                }

                // Common mistakes
                if (exercise.commonMistakesTr.isNotEmpty()) {
                    SectionHeader(title = "Sık Yapılan Hatalar") {
                        androidx.compose.foundation.layout.Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            exercise.commonMistakesTr.forEach { mistake ->
                                androidx.compose.foundation.layout.Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Icon(
                                        imageVector = androidx.compose.material.icons.Icons.Default.Close,
                                        contentDescription = null,
                                        tint = GymFlowTheme.colorScheme.error,
                                        modifier = Modifier.size(18.dp).padding(top = 2.dp, end = 8.dp)
                                    )
                                    Text(
                                        text = mistake,
                                        fontSize = 14.sp,
                                        color = GymFlowTheme.colorScheme.onSurface,
                                        lineHeight = 22.sp
                                    )
                                }
                            }
                        }
                    }
                }

                // Safety warnings
                if (exercise.safetyWarningsTr.isNotEmpty()) {
                    SectionHeader(title = "Güvenlik Uyarıları") {
                        androidx.compose.foundation.layout.Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            exercise.safetyWarningsTr.forEach { warning ->
                                androidx.compose.foundation.layout.Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Icon(
                                        imageVector = androidx.compose.material.icons.Icons.Default.Warning,
                                        contentDescription = null,
                                        tint = GymFlowTheme.colorScheme.tertiary,
                                        modifier = Modifier.size(18.dp).padding(top = 2.dp, end = 8.dp)
                                    )
                                    Text(
                                        text = warning,
                                        fontSize = 14.sp,
                                        color = GymFlowTheme.colorScheme.onSurface,
                                        lineHeight = 22.sp
                                    )
                                }
                            }
                        }
                    }
                }

                // Alternative exercises
                if (exercise.alternativeExerciseIds.isNotEmpty()) {
                    SectionHeader(title = "Alternatif Hareketler") {
                        Text(
                            text = "${exercise.alternativeExerciseIds.size} alternatif hareket mevcut",
                            fontSize = 14.sp,
                            color = GymFlowTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}