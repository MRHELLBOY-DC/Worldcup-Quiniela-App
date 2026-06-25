package com.example.quinielaworldcup2026.ui.screens.matches

import com.example.quinielaworldcup2026.data.remote.dto.PredictionDto
import com.example.quinielaworldcup2026.domain.model.Match

data class MatchDetailUiState(
    val match: Match? = null,
    val prediction: PredictionDto? = null,
    val homeScoreInput: String = "0",
    val awayScoreInput: String = "0",
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null
)