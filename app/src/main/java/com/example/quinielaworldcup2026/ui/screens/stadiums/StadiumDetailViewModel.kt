package com.example.quinielaworldcup2026.ui.screens.stadiums

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quinielaworldcup2026.data.repository.StadiumRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class StadiumDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: StadiumRepository
) : ViewModel() {

    private val stadiumId: Int = checkNotNull(savedStateHandle["id"])

    private val _uiState = MutableStateFlow(StadiumDetailUiState())
    val uiState: StateFlow<StadiumDetailUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            // Carga estadio y partidos en paralelo
            val stadiumDeferred = async { repository.getStadiumById(stadiumId) }
            val matchesDeferred = async { repository.getStadiumMatches(stadiumId) }

            stadiumDeferred.await()
                .onSuccess { stadium ->
                    _uiState.update { it.copy(stadium = stadium, isLoading = false) }
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(isLoading = false, error = e.message ?: "Error al cargar estadio")
                    }
                }

            // Los partidos son opcionales — si fallan no bloqueamos la pantalla
            matchesDeferred.await()
                .onSuccess { matches ->
                    _uiState.update { it.copy(matches = matches) }
                }
        }
    }
}