package com.example.quinielaworldcup2026.ui.screens.stadiums

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quinielaworldcup2026.data.repository.StadiumRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class StadiumsViewModel @Inject constructor(
    private val repository: StadiumRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(StadiumsUiState())
    val uiState: StateFlow<StadiumsUiState> = _uiState.asStateFlow()

    init {
        loadStadiums()
    }

    fun loadStadiums() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            repository.getStadiums()
                .onSuccess { stadiums ->
                    _uiState.update { it.copy(stadiums = stadiums, isLoading = false) }
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(isLoading = false, error = e.message ?: "Error al cargar estadios")
                    }
                }
        }
    }
}