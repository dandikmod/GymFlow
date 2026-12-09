package com.gymflow.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gymflow.app.AppContainer
import com.gymflow.app.data.AppSettings
import com.gymflow.app.data.ExerciseEntity
import com.gymflow.app.data.HistorySet
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ExerciseDetailUiState(
    val exercise: ExerciseEntity? = null,
    val alternatives: List<ExerciseEntity> = emptyList(),
    val history: List<HistorySet> = emptyList(),
    val unit: com.gymflow.app.data.WeightUnit = com.gymflow.app.data.WeightUnit.KG,
    val loading: Boolean = true
)

class ExerciseDetailViewModel(
    private val container: AppContainer,
    private val exerciseId: String
) : ViewModel() {

    private val repo = container.repository
    private val _events = Channel<Long>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()
    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message

    private val settings = repo.settings.stateIn(
        viewModelScope,
        SharingStarted.Eagerly,
        AppSettings()
    )

    private val alternatives = repo.exercise(exerciseId).map { exercise ->
        exercise?.alternativeIds.orEmpty().mapNotNull { repo.exerciseOnce(it) }
    }

    val state: StateFlow<ExerciseDetailUiState> = combine(
        repo.exercise(exerciseId),
        alternatives,
        repo.exerciseHistory(exerciseId),
        settings
    ) { exercise, alts, history, settings ->
        ExerciseDetailUiState(
            exercise = exercise,
            alternatives = alts,
            history = history,
            unit = settings.weightUnit,
            loading = false
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ExerciseDetailUiState())

    fun toggleFavorite() {
        val exercise = state.value.exercise ?: return
        viewModelScope.launch {
            repo.toggleFavorite(exercise.id, !exercise.isFavorite)
        }
    }

    fun saveNote(note: String) {
        val exercise = state.value.exercise ?: return
        viewModelScope.launch {
            repo.setPersonalNote(exercise.id, note.take(500))
            _message.value = "Not kaydedildi / Note saved"
        }
    }

    fun startWorkout() {
        val exercise = state.value.exercise ?: return
        viewModelScope.launch {
            runCatching {
                val id = repo.startExerciseWorkout(exercise, settings.value.weightUnit)
                if (id > 0) _events.send(id)
            }.onFailure {
                _message.value = it.message ?: "Could not start workout"
            }
        }
    }

    fun clearMessage() {
        _message.value = null
    }
}
