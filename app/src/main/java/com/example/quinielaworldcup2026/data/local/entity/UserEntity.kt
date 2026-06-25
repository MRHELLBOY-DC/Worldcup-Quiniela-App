package com.example.quinielaworldcup2026.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val email: String,
    val points: Int,
    val groupsCount: Int = 0,
    val predictionsCount: Int = 0
)