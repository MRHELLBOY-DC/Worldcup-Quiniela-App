package com.example.quinielaworldcup2026.domain.model

data class Group(
    val id: Int,
    val name: String,
    val code: String,
    val membersCount: Int,
    val createdAt: String,
    val userScore: Int = 0
)