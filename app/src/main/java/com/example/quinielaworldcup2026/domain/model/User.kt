package com.example.quinielaworldcup2026.domain.model

data class User(
    val id: Int,
    val name: String,
    val email: String,
    val points: Int,
    val groupsCount: Int = 0,
    val predictionsCount: Int = 0
)