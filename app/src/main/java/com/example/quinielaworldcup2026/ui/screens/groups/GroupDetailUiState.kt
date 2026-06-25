package com.example.quinielaworldcup2026.ui.screens.groups

import com.example.quinielaworldcup2026.data.remote.dto.LeaderboardEntryDto
import com.example.quinielaworldcup2026.data.remote.dto.ParticipantDto

data class GroupDetailUiState(
    val groupName: String = "",
    val groupCode: String = "",
    val participants: List<ParticipantDto> = emptyList(),
    val leaderboard: List<LeaderboardEntryDto> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)