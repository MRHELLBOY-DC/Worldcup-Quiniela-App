package com.example.quinielaworldcup2026.domain.model

data class Stadium(
    val id: Int,
    val name: String,
    val city: String,
    val country: String,
    val latitude: Double,
    val longitude: Double,
    val capacity: Int
)