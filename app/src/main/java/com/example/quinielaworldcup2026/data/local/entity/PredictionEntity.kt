package com.example.quinielaworldcup2026.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "predictions")
data class PredictionEntity(
    @PrimaryKey val id: Int,
    val matchId: Int,
    val homeScore: Int,
    val awayScore: Int,
    val pointsEarned: Int?,
    val status: String?
)