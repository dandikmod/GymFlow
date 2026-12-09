package com.gymflow.app.presentation.ui.exercises

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gymflow.app.data.database.entity.Equipment
import com.gymflow.app.data.database.entity.Exercise
import com.gymflow.app.data.database.entity.MuscleGroup
import com.gymflow.app.data.repository.ExerciseRepository
import com.gymflow.app.domain.usecase.SearchExercisesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ExercisesViewModel @Inject constructor(
    private val exerciseRepository: ExerciseRepository,
    private val searchExercisesUseCase: SearchExercisesUseCase
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _selectedMuscleGroup = MutableStateFlow<MuscleGroup?>(null)
    val selectedMuscleGroup: StateFlow<MuscleGroup?> = _selectedMuscleGroup

    private val _selectedEquipment = MutableStateFlow<Equipment?>(null)
    val selectedEquipment: StateFlow<Equipment?> = _selectedEquipment

    private val _selectedDifficulty = MutableStateFlow<com.gymflow.app.data.database.entity.Difficulty?>(null)
    val selectedDifficulty: StateFlow<com.gymflow.app.data.database.entity.Difficulty?> = _selectedDifficulty

    private val _showHomeOnly = MutableStateFlow(false)
    val showHomeOnly: StateFlow<Boolean> = _showHomeOnly

    private val _showGymOnly = MutableStateFlow(false)
    val showGymOnly: StateFlow<Boolean> = _showGymOnly

    private val _showFavoritesOnly = MutableStateFlow(false)
    val showFavoritesOnly: StateFlow<Boolean> = _showFavoritesOnly

    val filteredExercises: StateFlow<List<Exercise>> = combine(
        _searchQuery,
        _selectedMuscleGroup,
        _selectedEquipment,
        _selectedDifficulty,
        _showHomeOnly,
        _showGymOnly,
        _showFavoritesOnly
    ) { query, muscleGroup, equipment, difficulty, homeOnly, gymOnly, favoritesOnly ->
        searchExercisesUseCase(
            query = query,
            muscleGroup = muscleGroup,
            equipment = equipment,
            difficulty = difficulty,
            isHomeOnly = homeOnly,
            isGymOnly = gymOnly,
            favoritesOnly = favoritesOnly
        )
    }.flattenMerge().distinctUntilChanged()

    fun setSearchQuery(query: String) { _searchQuery.value = query }
    fun setMuscleGroup(group: MuscleGroup?) { _selectedMuscleGroup.value = group }
    fun setEquipment(equipment: Equipment?) { _selectedEquipment.value = equipment }
    fun setDifficulty(difficulty: com.gymflow.app.data.database.entity.Difficulty?) { _selectedDifficulty.value = difficulty }
    fun toggleHomeOnly() { _showHomeOnly.value = !_showHomeOnly.value }
    fun toggleGymOnly() { _showGymOnly.value = !_showGymOnly.value }
    fun toggleFavoritesOnly() { _showFavoritesOnly.value = !_showFavoritesOnly.value }

    fun clearFilters() {
        _searchQuery.value = ""
        _selectedMuscleGroup.value = null
        _selectedEquipment.value = null
        _selectedDifficulty.value = null
        _showHomeOnly.value = false
        _showGymOnly.value = false
        _showFavoritesOnly.value = false
    }
}