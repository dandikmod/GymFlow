@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class, androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.gymflow.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gymflow.app.data.Difficulty
import com.gymflow.app.data.Equipment
import com.gymflow.app.data.MuscleGroup
import com.gymflow.app.ui.LocalLanguage
import com.gymflow.app.ui.components.EmptyState
import com.gymflow.app.ui.components.ExerciseRowCard
import com.gymflow.app.ui.components.SearchField
import com.gymflow.app.ui.components.SelectChip
import com.gymflow.app.ui.label
import com.gymflow.app.ui.langText
import com.gymflow.app.ui.viewmodel.ExercisesViewModel

@Composable
fun ExercisesScreen(
    viewModel: ExercisesViewModel,
    onOpenExercise: (String) -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val language = LocalLanguage.current
    var showFilters by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize()) {
        Column(Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        langText(language, "Egzersizler", "Exercises"),
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(
                        langText(
                            language,
                            "${state.total} hareket · tamamen çevrimdışı",
                            "${state.total} exercises · fully offline"
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                SelectChip(
                    label = langText(language, "Favoriler", "Favorites"),
                    selected = state.favoritesOnly,
                    leading = if (state.favoritesOnly) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    onClick = viewModel::toggleFavoritesOnly
                )
            }
            Spacer(Modifier.height(12.dp))
            SearchField(
                value = state.query,
                onValueChange = viewModel::setQuery,
                placeholder = langText(language, "Hareket veya kas grubu ara", "Search exercise or muscle")
            )
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(bottom = 10.dp)
        ) {
            item {
                SelectChip(
                    label = if (state.activeFilters > 0) {
                        "${langText(language, "Filtre", "Filter")} (${state.activeFilters})"
                    } else {
                        langText(language, "Filtre", "Filter")
                    },
                    selected = state.activeFilters > 0,
                    leading = Icons.Rounded.FilterList,
                    onClick = { showFilters = true }
                )
            }
            listOf(
                MuscleGroup.CHEST, MuscleGroup.BACK, MuscleGroup.SHOULDERS,
                MuscleGroup.QUADRICEPS, MuscleGroup.HAMSTRINGS, MuscleGroup.GLUTES,
                MuscleGroup.ABS, MuscleGroup.BICEPS, MuscleGroup.TRICEPS,
                MuscleGroup.CARDIO, MuscleGroup.STRETCHING
            ).forEach { muscle ->
                item(key = muscle.name) {
                    SelectChip(
                        label = muscle.label(language),
                        selected = muscle in state.muscles,
                        onClick = { viewModel.toggleMuscle(muscle) }
                    )
                }
            }
        }

        if (state.exercises.isEmpty() && !state.loading) {
            EmptyState(
                title = langText(language, "Egzersiz bulunamadı", "No exercises found"),
                message = langText(
                    language,
                    "Arama veya filtreleri değiştirmeyi dene.",
                    "Try changing the search or filters."
                )
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(state.exercises, key = { it.id }) { exercise ->
                    ExerciseRowCard(
                        exercise = exercise,
                        onClick = { onOpenExercise(exercise.id) },
                        onFavorite = { viewModel.toggleFavorite(exercise) }
                    )
                }
                item { Spacer(Modifier.height(20.dp)) }
            }
        }
    }

    if (showFilters) {
        ModalBottomSheet(
            onDismissRequest = { showFilters = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        langText(language, "Filtreler", "Filters"),
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = {
                        viewModel.clearFilters()
                    }) {
                        Text(langText(language, "Temizle", "Clear"))
                    }
                    Icon(
                        Icons.Rounded.Close,
                        contentDescription = null,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }
                FilterSectionTitle(langText(language, "Kas grubu", "Muscle group"))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    MuscleGroup.entries.forEach { muscle ->
                        SelectChip(
                            label = muscle.label(language),
                            selected = muscle in state.muscles,
                            onClick = { viewModel.toggleMuscle(muscle) }
                        )
                    }
                }
                FilterSectionTitle(langText(language, "Ekipman", "Equipment"))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Equipment.entries.forEach { equipment ->
                        SelectChip(
                            label = equipment.label(language),
                            selected = equipment in state.equipment,
                            onClick = { viewModel.toggleEquipment(equipment) }
                        )
                    }
                }
                FilterSectionTitle(langText(language, "Zorluk", "Difficulty"))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Difficulty.entries.forEach { difficulty ->
                        SelectChip(
                            label = difficulty.label(language),
                            selected = difficulty in state.difficulties,
                            onClick = { viewModel.toggleDifficulty(difficulty) }
                        )
                    }
                }
                Spacer(Modifier.height(20.dp))
                Button(
                    onClick = { showFilters = false },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = androidx.compose.foundation.shape.CircleShape
                ) {
                    Text(
                        langText(
                            language,
                            "${state.exercises.size} sonucu göster",
                            "Show ${state.exercises.size} results"
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun FilterSectionTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
    )
}
