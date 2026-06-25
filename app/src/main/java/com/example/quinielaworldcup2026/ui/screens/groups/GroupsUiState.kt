package com.example.quinielaworldcup2026.ui.screens.groups

import com.example.quinielaworldcup2026.domain.model.Group

data class GroupsUiState(
    val groups: List<Group> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null,
    val showCreateDialog: Boolean = false,
    val showJoinDialog: Boolean = false
)