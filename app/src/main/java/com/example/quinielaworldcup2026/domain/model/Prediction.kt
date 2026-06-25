package com.example.quinielaworldcup2026.domain.model

data class Prediction(
    val id: Int,
    val matchId: Int,
    val homeScore: Int,
    val awayScore: Int,
    val pointsEarned: Int?,
    val status: String?
)