package com.gymflow.app.presentation.ui.exercises

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import com.gymflow.app.data.database.entity.Equipment
import com.gymflow.app.data.database.entity.MuscleGroup
import com.gymflow.app.presentation.ui.common.DifficultyBadge
import com.gymflow.app.presentation.ui.common.EquipmentBadge
import com.gymflow.app.presentation.ui.common.ExerciseImage
import com.gymflow.app.presentation.ui.common.GymFlowTheme
import com.gymflow.app.presentation.ui.common.MuscleGroupBadge
import com.gymflow.app.presentation.ui.common.SectionHeader
import com.gymflow.app.presentation.ui.exercises.ExerciseDetailScreen.Composable
import kotlinx.coroutines.flow.collectAsStateWithLifecycle

@Composable
fun ExercisesScreen(
    viewModel: ExercisesViewModel = hiltViewModel()
) {
    val exercises by viewModel.filteredExercises.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedMuscleGroup by viewModel.selectedMuscleGroup.collectAsStateWithLifecycle()
    val selectedEquipment by viewModel.selectedEquipment.collectAsStateWithLifecycle()
    val showHomeOnly by viewModel.showHomeOnly.collectAsStateWithLifecycle()
    val showGymOnly by viewModel.showGymOnly.collectAsStateWithLifecycle()
    val showFavoritesOnly by viewModel.showFavoritesOnly.collectAsStateWithLifecycle()

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Top
        ) {
            TopAppBar(
                title = { Text("Egzersiz Kütüphanesi") },
                actions = {
                    androidx.compose.material3.IconButton(
                        onClick = { viewModel.clearFilters() },
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Default.FilterListOff,
                            contentDescription = "Filtreleri Temizle"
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
                value = searchQuery,
                onValueChange = { viewModel.setSearchQuery(it) },
                label = { Text("Egzersiz ara...") },
                leadingIcon = { Icon(androidx.compose.material.icons.Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotBlank()) {
                        IconButton(onClick = { viewModel.setSearchQuery("") }) {
                            Icon(androidx.compose.material.icons.Icons.Default.Close, contentDescription = "Temizle")
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                singleLine = true
            )

            // Filter chips
            FilterChips(viewModel = viewModel)

            // Exercise list
            if (exercises.isEmpty()) {
                androidx.compose.foundation.layout.Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    androidx.compose.foundation.layout.Column(
                        horizontalAlignment = Alignment.CenterHorizontals
                    ) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Default.SearchOff,
                            contentDescription = null,
                            tint = GymFlowTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.size(64.dp)
                        )
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Egzersiz bulunamadı",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium,
                            color = GymFlowTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Filtreleri değiştir veya arama yap",
                            fontSize = 14.sp,
                            color = GymFlowTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(exercises) { exercise ->
                        ExerciseListItem(exercise = exercise)
                    }
                }
            }
        }
    }
}

@Composable
fun FilterChips(viewModel: ExercisesViewModel) {
    val selectedMuscleGroup by viewModel.selectedMuscleGroup.collectAsStateWithLifecycle()
    val selectedEquipment by viewModel.selectedEquipment.collectAsStateWithLifecycle()
    val showHomeOnly by viewModel.showHomeOnly.collectAsStateWithLifecycle()
    val showGymOnly by viewModel.showGymOnly.collectAsStateWithLifecycle()
    val showFavoritesOnly by viewModel.showFavoritesOnly.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        // Muscle group filter
        LazyRow(
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(listOf(null) + MuscleGroup.values().filter { it != MuscleGroup.CARDIO && it != MuscleGroup.STRETCHING && it != MuscleGroup.FULL_BODY }) { group ->
                FilterChip(
                    label = group?.getDisplayName(com.gymflow.app.data.database.entity.Language.TURKISH) ?? "Tümü",
                    isSelected = selectedMuscleGroup == group,
                    onClick = { viewModel.setMuscleGroup(group) },
                    icon = group?.let { MuscleGroupBadge(it, Modifier) }
                )
            }
        }

        // Equipment filter
        LazyRow(
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(listOf(null) + Equipment.values().filter { it != Equipment.NONE }) { equipment ->
                FilterChip(
                    label = equipment?.displayNameTr ?? "Tümü",
                    isSelected = selectedEquipment == equipment,
                    onClick = { viewModel.setEquipment(equipment) }
                )
            }
        }

        // Quick filters
        LazyRow(
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(listOf(
                "Evde" to showHomeOnly to { viewModel.toggleHomeOnly() },
                "Spor Salonu" to showGymOnly to { viewModel.toggleGymOnly() },
                "Favoriler" to showFavoritesOnly to { viewModel.toggleFavoritesOnly() }
            )) { (label, isSelected, onClick) ->
                FilterChip(
                    label = label,
                    isSelected = isSelected,
                    onClick = onClick
                )
            }
        }
    }
}

@Composable
fun FilterChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    icon: (@Composable () -> Unit)? = null
) {
    val backgroundColor by androidx.compose.animation.animateColorAsState(
        targetValue = if (isSelected) GymFlowTheme.colorScheme.primary else GymFlowTheme.colorScheme.surfaceVariant,
        animationSpec = androidx.compose.animation.core.tween(200)
    )
    val contentColor by androidx.compose.animation.animateColorAsState(
        targetValue = if (isSelected) GymFlowTheme.colorScheme.onPrimary else GymFlowTheme.colorScheme.onSurfaceVariant,
        animationSpec = androidx.compose.animation.core.tween(200)
    )

    androidx.compose.material3.Chip(
        onClick = onClick,
        modifier = Modifier.padding(vertical = 2.dp),
        colors = androidx.compose.material3.ChipDefaults.chipColors(
            containerColor = backgroundColor,
            contentColor = contentColor
        )
    ) {
        androidx.compose.foundation.layout.Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            icon?.invoke()
            Text(text = label, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
fun ExerciseListItem(exercise: com.gymflow.app.data.database.entity.Exercise) {
    val isFavorite by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(exercise.isFavorite) }

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        androidx.compose.foundation.layout.Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            androidx.compose.foundation.layout.Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                ExerciseImage(
                    imageUrl = exercise.startImageUrl,
                    modifier = Modifier.size(60.dp).padding(end = 12.dp)
                )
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
                    androidx.compose.foundation.layout.Row(
                        modifier = Modifier.padding(top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        MuscleGroupBadge(muscleGroup = exercise.muscleGroup, modifier = Modifier)
                        EquipmentBadge(equipment = exercise.equipment, modifier = Modifier)
                        DifficultyBadge(difficulty = exercise.difficulty, modifier = Modifier)
                    }
                }
            }
            androidx.compose.foundation.layout.Column(
                horizontalAlignment = Alignment.End
            ) {
                androidx.compose.material3.IconButton(onClick = { /* Toggle favorite */ }) {
                    Icon(
                        imageVector = if (isFavorite)
                            androidx.compose.material.icons.Icons.Default.Favorite
                        else
                            androidx.compose.material.icons.Icons.Default.FavoriteBorder,
                        contentDescription = "Favori",
                        tint = if (isFavorite) GymFlowTheme.colorScheme.error else GymFlowTheme.colorScheme.onSurfaceVariant
                    )
                }
                androidx.compose.material3.Icon(
                    imageVector = androidx.compose.material.icons.Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = GymFlowTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}