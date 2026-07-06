package com.example.quinielaworldcup2026.data.remote.dto

import com.google.gson.annotations.SerializedName

data class PredictionDto(
    @SerializedName("id") val id: Int,
    @SerializedName("match_id") val matchId: Int,
    @SerializedName("home_score") val homeScore: Int,
    @SerializedName("away_score") val awayScore: Int,
    @SerializedName("points_earned") val pointsEarned: Int?,
    @SerializedName("status") val status: String?,
    @SerializedName("match") val match: MatchDto?
)

data class CreatePredictionRequest(
    @SerializedName("match_id") val matchId: Int,
    @SerializedName("home_score") val homeScore: Int,
    @SerializedName("away_score") val awayScore: Int
)

data class CreatePredictionResponse(
    @SerializedName("message")    val message: String,
    @SerializedName("prediction") val prediction: PredictionDto
)