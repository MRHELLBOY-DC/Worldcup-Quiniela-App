package com.example.quinielaworldcup2026.ui.screens.groups

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quinielaworldcup2026.data.repository.GroupRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GroupsViewModel @Inject constructor(
    private val repository: GroupRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(GroupsUiState())
    val uiState: StateFlow<GroupsUiState> = _uiState.asStateFlow()

    init {
        observeGroups()
        refresh()
    }

    private fun observeGroups() {
        viewModelScope.launch {
            repository.groups.collect { groups ->
                _uiState.update { it.copy(groups = groups) }
            }
        }
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val error = repository.refreshGroups()
            val hasGroups = _uiState.value.groups.isNotEmpty()
            _uiState.update { it.copy(isLoading = false, error = if (hasGroups) null else error) }
        }
    }

    fun showCreateDialog() = _uiState.update { it.copy(showCreateDialog = true) }
    fun hideCreateDialog() = _uiState.update { it.copy(showCreateDialog = false) }
    fun showJoinDialog()   = _uiState.update { it.copy(showJoinDialog = true) }
    fun hideJoinDialog()   = _uiState.update { it.copy(showJoinDialog = false) }
    fun clearMessages()    = _uiState.update { it.copy(error = null, successMessage = null) }

    fun createGroup(name: String) {
        if (name.isBlank()) {
            _uiState.update { it.copy(error = "El nombre no puede estar vacío") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null, showCreateDialog = false) }
            val error = repository.createGroup(name)
            if (error == null) repository.refreshGroups()
            _uiState.update {
                it.copy(
                    isLoading = false,
                    error = error,
                    successMessage = if (error == null) "Grupo creado exitosamente" else null
                )
            }
        }
    }

    fun joinGroup(code: String) {
        if (code.isBlank()) {
            _uiState.update { it.copy(error = "El código no puede estar vacío") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null, showJoinDialog = false) }
            val error = repository.joinGroup(code)
            if (error == null) repository.refreshGroups()
            _uiState.update {
                it.copy(
                    isLoading = false,
                    error = error,
                    successMessage = if (error == null) "Te uniste al grupo exitosamente" else null
                )
            }
        }
    }
}