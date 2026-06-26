package com.example.quinielaworldcup2026.ui.screens.matches

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quinielaworldcup2026.data.remote.dto.PredictionDto
import com.example.quinielaworldcup2026.data.repository.MatchRepository
import com.example.quinielaworldcup2026.data.repository.PredictionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MatchesViewModel @Inject constructor(
    private val matchRepository: MatchRepository,
    private val predictionRepository: PredictionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MatchesUiState())
    val uiState: StateFlow<MatchesUiState> = _uiState.asStateFlow()

    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            val state = _uiState.value
            val matchesDeferred     = async {
                matchRepository.getFilteredMatches(
                    phase  = state.selectedPhase,
                    status = state.selectedStatus,
                    date   = state.selectedDate
                )
            }
            val predictionsDeferred = async { predictionRepository.getMyPredictions() }
            val syncDeferred        = async { matchRepository.syncUpdates() }

            val matchesResult     = matchesDeferred.await()
            val predictionsResult = predictionsDeferred.await()
            syncDeferred.await()

            val predMap = mutableMapOf<Int, PredictionDto>()
            predictionsResult.getOrNull()?.forEach { predMap[it.matchId] = it }

            matchesResult.onSuccess { matches ->
                _uiState.update {
                    it.copy(matches = matches, predictions = predMap, isLoading = false)
                }
            }.onFailure { e ->
                _uiState.update {
                    it.copy(isLoading = false, error = e.message ?: "Error al cargar partidos")
                }
            }
        }
    }

    fun filterByStatus(status: String?) {
        _uiState.update { it.copy(selectedStatus = status) }
        load()
    }

    fun filterByPhase(phase: String?) {
        _uiState.update { it.copy(selectedPhase = phase) }
        load()
    }

    fun filterByDate(date: String?) {
        _uiState.update { it.copy(selectedDate = date) }
        load()
    }
}