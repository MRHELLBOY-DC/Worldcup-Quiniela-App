package com.example.quinielaworldcup2026.data.remote.dto

import com.google.gson.annotations.SerializedName

data class LoginResponse(
    @SerializedName("token") val token: String,
    @SerializedName("name") val name: String?,
    @SerializedName("email") val email: String?
)

data class UserDto(
    @SerializedName("name") val name: String,
    @SerializedName("email") val email: String,
    @SerializedName("total_score") val totalScore: Int,
    @SerializedName("groups_count") val groupsCount: Int,
    @SerializedName("predictions_count") val predictionsCount: Int
)