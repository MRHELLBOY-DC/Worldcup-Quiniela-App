package com.example.quinielaworldcup2026.ui.screens.stadiums

import com.example.quinielaworldcup2026.domain.model.Stadium

data class StadiumsUiState(
    val stadiums: List<Stadium> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)