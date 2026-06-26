package com.example.quinielaworldcup2026.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "groups")
data class GroupEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val code: String,
    val membersCount: Int,
    val createdAt: String,
    val userScore: Int = 0,
    val participantsJson: String = "",
    val leaderboardJson: String = ""
)