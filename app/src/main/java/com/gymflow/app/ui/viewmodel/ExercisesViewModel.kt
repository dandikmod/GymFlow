package com.gymflow.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gymflow.app.AppContainer
import com.gymflow.app.data.Difficulty
import com.gymflow.app.data.Equipment
import com.gymflow.app.data.ExerciseEntity
import com.gymflow.app.data.MuscleGroup
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale

data class ExerciseListUiState(
    val exercises: List<ExerciseEntity> = emptyList(),
    val total: Int = 0,
    val query: String = "",
    val muscles: Set<MuscleGroup> = emptySet(),
    val equipment: Set<Equipment> = emptySet(),
    val difficulties: Set<Difficulty> = emptySet(),
    val favoritesOnly: Boolean = false,
    val loading: Boolean = true
) {
    val activeFilters: Int
        get() = muscles.size + equipment.size + difficulties.size + if (favoritesOnly) 1 else 0
}

private data class ExerciseFilters(
    val query: String = "",
    val muscles: Set<MuscleGroup> = emptySet(),
    val equipment: Set<Equipment> = emptySet(),
    val difficulties: Set<Difficulty> = emptySet(),
    val favoritesOnly: Boolean = false
)

class ExercisesViewModel(container: AppContainer) : ViewModel() {

    private val repo = container.repository
    private val filters = MutableStateFlow(ExerciseFilters())

    private val filtered = combine(repo.exercises, filters) { all, f ->
        val needle = f.query.trim().lowercase(Locale.ROOT)
        val items = all.filter { exercise ->
            (needle.isBlank() ||
                exercise.nameTr.lowercase(Locale.ROOT).contains(needle) ||
                exercise.nameEn.lowercase(Locale.ROOT).contains(needle) ||
                exercise.muscle.name.lowercase(Locale.ROOT).contains(needle) ||
                exercise.equipment.name.lowercase(Locale.ROOT).contains(needle)) &&
                (f.muscles.isEmpty() || exercise.muscle in f.muscles) &&
                (f.equipment.isEmpty() || exercise.equipment in f.equipment) &&
                (f.difficulties.isEmpty() || exercise.difficulty in f.difficulties)
        }
        (if (f.favoritesOnly) items.filter { it.isFavorite } else items) to all.size
    }

    val state: StateFlow<ExerciseListUiState> = combine(filtered, filters) { (items, total), f ->
        ExerciseListUiState(
            exercises = items,
            total = total,
            query = f.query,
            muscles = f.muscles,
            equipment = f.equipment,
            difficulties = f.difficulties,
            favoritesOnly = f.favoritesOnly,
            loading = false
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ExerciseListUiState())

    fun setQuery(value: String) {
        filters.update { it.copy(query = value) }
    }

    fun toggleMuscle(muscle: MuscleGroup) {
        filters.update { current ->
            current.copy(muscles = if (muscle in current.muscles) current.muscles - muscle else current.muscles + muscle)
        }
    }

    fun toggleEquipment(item: Equipment) {
        filters.update { current ->
            current.copy(equipment = if (item in current.equipment) current.equipment - item else current.equipment + item)
        }
    }

    fun toggleDifficulty(item: Difficulty) {
        filters.update { current ->
            current.copy(difficulties = if (item in current.difficulties) current.difficulties - item else current.difficulties + item)
        }
    }

    fun toggleFavoritesOnly() {
        filters.update { it.copy(favoritesOnly = !it.favoritesOnly) }
    }

    fun clearFilters() {
        filters.update {
            it.copy(muscles = emptySet(), equipment = emptySet(), difficulties = emptySet(), favoritesOnly = false)
        }
    }

    fun toggleFavorite(exercise: ExerciseEntity) {
        viewModelScope.launch {
            repo.toggleFavorite(exercise.id, !exercise.isFavorite)
        }
    }
}
