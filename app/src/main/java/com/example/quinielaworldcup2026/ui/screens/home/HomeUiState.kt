package com.example.quinielaworldcup2026.ui.screens.home

import com.example.quinielaworldcup2026.domain.model.Group
import com.example.quinielaworldcup2026.domain.model.Match

data class HomeUiState(
    val userName: String = "",
    val points: Int = 0,
    val totalPredictions: Int = 0,
    val correctPredictions: Int = 0,
    val groups: List<Group> = emptyList(),
    val nextMatches: List<Match> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val logoutSuccess: Boolean = false
)