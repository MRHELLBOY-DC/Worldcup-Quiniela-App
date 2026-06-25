package com.example.quinielaworldcup2026.domain.model

data class Match(
    val id: Int,
    val homeTeam: String,
    val awayTeam: String,
    val homeScore: Int?,
    val awayScore: Int?,
    val date: String,
    val stadiumId: Int?,
    val stadiumName: String,
    val stadiumCity: String,
    val stage: String,
    val status: String
)