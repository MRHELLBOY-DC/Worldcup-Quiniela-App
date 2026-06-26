package com.example.quinielaworldcup2026.ui.screens.matches

import com.example.quinielaworldcup2026.data.remote.dto.PredictionDto
import com.example.quinielaworldcup2026.domain.model.Match

data class MatchesUiState(
    val matches: List<Match> = emptyList(),
    val predictions: Map<Int, PredictionDto> = emptyMap(),
    val selectedStatus: String? = null,
    val selectedPhase: String? = null,
    val selectedDate: String? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)