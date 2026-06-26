package com.example.quinielaworldcup2026.ui.screens.stadiums

import com.example.quinielaworldcup2026.domain.model.Match
import com.example.quinielaworldcup2026.domain.model.Stadium

data class StadiumDetailUiState(
    val stadium: Stadium? = null,
    val matches: List<Match> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)
