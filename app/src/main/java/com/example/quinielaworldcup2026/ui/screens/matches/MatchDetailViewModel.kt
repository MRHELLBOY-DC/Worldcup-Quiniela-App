package com.example.quinielaworldcup2026.ui.screens.matches

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quinielaworldcup2026.data.remote.ApiService
import com.example.quinielaworldcup2026.data.repository.PredictionRepository
import com.example.quinielaworldcup2026.util.Resource
import com.example.quinielaworldcup2026.util.toDomain
import com.example.quinielaworldcup2026.util.toEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MatchDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val api: ApiService,
    private val predictionRepository: PredictionRepository
) : ViewModel() {

    private val matchId: Int = checkNotNull(savedStateHandle["id"])

    private val _uiState = MutableStateFlow(MatchDetailUiState())
    val uiState: StateFlow<MatchDetailUiState> = _uiState.asStateFlow()

    init { load() }

    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            val matchDeferred       = async { runCatching { api.getMatchById(matchId) } }
            val predictionsDeferred = async { predictionRepository.getMyPredictions() }

            val match = matchDeferred.await().getOrNull()?.body()?.toEntity()?.toDomain()
            val prediction = predictionsDeferred.await().getOrNull()
                ?.firstOrNull { it.matchId == matchId }

            if (match == null) {
                _uiState.update { it.copy(isLoading = false, error = "No se pudo cargar el partido") }
                return@launch
            }

            _uiState.update {
                it.copy(
                    match          = match,
                    prediction     = prediction,
                    homeScoreInput = prediction?.homeScore?.toString() ?: "0",
                    awayScoreInput = prediction?.awayScore?.toString() ?: "0",
                    isLoading      = false
                )
            }
        }
    }

    fun onHomeScoreChange(value: String) {
        if (value.length <= 2 && value.all { it.isDigit() })
            _uiState.update { it.copy(homeScoreInput = value) }
    }

    fun onAwayScoreChange(value: String) {
        if (value.length <= 2 && value.all { it.isDigit() })
            _uiState.update { it.copy(awayScoreInput = value) }
    }

    fun incrementHome() = _uiState.update {
        val v = (it.homeScoreInput.toIntOrNull() ?: 0) + 1
        it.copy(homeScoreInput = v.coerceAtMost(99).toString())
    }

    fun decrementHome() = _uiState.update {
        val v = (it.homeScoreInput.toIntOrNull() ?: 0) - 1
        it.copy(homeScoreInput = v.coerceAtLeast(0).toString())
    }

    fun incrementAway() = _uiState.update {
        val v = (it.awayScoreInput.toIntOrNull() ?: 0) + 1
        it.copy(awayScoreInput = v.coerceAtMost(99).toString())
    }

    fun decrementAway() = _uiState.update {
        val v = (it.awayScoreInput.toIntOrNull() ?: 0) - 1
        it.copy(awayScoreInput = v.coerceAtLeast(0).toString())
    }

    fun savePrediction() {
        val state = _uiState.value
        val home = state.homeScoreInput.toIntOrNull() ?: return
        val away = state.awayScoreInput.toIntOrNull() ?: return

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, error = null, successMessage = null) }

            val msg = if (state.prediction != null) "Pronóstico actualizado" else "Pronóstico guardado"

            when (val result = predictionRepository.savePrediction(matchId, home, away)) {
                is Resource.Success -> {
                    _uiState.update { it.copy(isSaving = false, successMessage = msg) }
                    load()
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(isSaving = false, error = result.message) }
                }
                else -> {}
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(error = null, successMessage = null) }
    }
}