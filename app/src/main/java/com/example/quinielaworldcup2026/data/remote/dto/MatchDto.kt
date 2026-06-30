package com.example.quinielaworldcup2026.data.remote.dto

import com.google.gson.annotations.SerializedName

data class MatchDto(
    @SerializedName("id") val id: Int,
    @SerializedName("home_team") val homeTeam: String?,
    @SerializedName("away_team") val awayTeam: String?,
    @SerializedName("home_score") val homeScore: Int?,
    @SerializedName("away_score") val awayScore: Int?,
    @SerializedName("match_date") val matchDate: String?,
    @SerializedName("phase") val phase: String?,
    @SerializedName("group_name") val groupName: String?,
    @SerializedName("status") val status: String?,
    @SerializedName("stadium") val stadium: MatchStadiumDto?
)

data class MatchStadiumDto(
    @SerializedName("id") val id: Int?,
    @SerializedName("name") val name: String?,
    @SerializedName("city") val city: String?
)

data class MatchUpdatesResponse(
    @SerializedName("synced_at") val syncedAt: String?,
    @SerializedName("matches")   val matches: List<MatchDto>?
)