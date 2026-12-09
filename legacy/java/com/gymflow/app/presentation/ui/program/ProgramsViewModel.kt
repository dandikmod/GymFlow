package com.gymflow.app.presentation.ui.program

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gymflow.app.data.database.entity.Program
import com.gymflow.app.data.repository.ProgramRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProgramsViewModel @Inject constructor(
    private val programRepository: ProgramRepository
) : ViewModel() {

    private val _programs = MutableStateFlow<List<Program>>(emptyList())
    val programs: StateFlow<List<Program>> = _programs

    private val _activeProgram = MutableStateFlow<Program?>(null)
    val activeProgram: StateFlow<Program?> = _activeProgram

    private val _templates = MutableStateFlow<List<Program>>(emptyList())
    val templates: StateFlow<List<Program>> = _templates

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    init {
        loadPrograms()
    }

    fun loadPrograms() {
        viewModelScope.launch {
            _isLoading.value = true
            programRepository.getAll().collect { programs ->
                _programs.value = programs
            }.also { job ->
                programRepository.getActiveProgram().collect { active ->
                    _activeProgram.value = active
                }
                programRepository.getTemplates().collect { templates ->
                    _templates.value = templates
                }
                _isLoading.value = false
            }
        }
    }

    fun setActiveProgram(programId: Long) {
        viewModelScope.launch {
            programRepository.setActive(programId, true)
            programRepository.deactivateAll() // This would deactivate others, then activate this
            loadPrograms()
        }
    }

    fun deleteProgram(programId: Long) {
        viewModelScope.launch {
            programRepository.delete(programId)
            loadPrograms()
        }
    }

    fun createNewProgram(): Program {
        return Program(
            name = "Yeni Program",
            type = com.gymflow.app.data.database.entity.ProgramType.CUSTOM,
            split = com.gymflow.app.data.database.entity.ProgramSplit.FULL_BODY,
            daysPerWeek = 3,
            isTemplate = false
        )
    }
}