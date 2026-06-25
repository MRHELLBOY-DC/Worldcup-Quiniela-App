package com.example.quinielaworldcup2026.ui.screens.profile

import com.example.quinielaworldcup2026.domain.model.User

data class ProfileUiState(
    val user: User? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val isLoggingOut: Boolean = false,
    val logoutSuccess: Boolean = false,
    val showLogoutDialog: Boolean = false
)