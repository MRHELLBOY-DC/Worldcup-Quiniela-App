package com.example.quinielaworldcup2026.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "matches")
data class MatchEntity(
    @PrimaryKey val id: Int,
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