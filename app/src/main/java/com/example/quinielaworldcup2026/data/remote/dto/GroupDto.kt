package com.example.quinielaworldcup2026.data.remote.dto

import com.google.gson.annotations.SerializedName

data class GroupDto(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String?,
    @SerializedName("invite_code") val inviteCode: String?,
    @SerializedName("participants_count") val participantsCount: Int?,
    @SerializedName("user_score") val userScore: Int?,
    @SerializedName("created_at") val createdAt: String?
) {
    val resolvedCode: String get() = inviteCode.orEmpty()
    val resolvedMembersCount: Int get() = participantsCount ?: 0
}

data class GroupDetailDto(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String?,
    @SerializedName("invite_code") val inviteCode: String?,
    @SerializedName("participants") val participants: List<ParticipantDto>?,
    @SerializedName("next_matches") val nextMatches: List<MatchDto>?
)

data class ParticipantDto(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String,
    @SerializedName("score") val score: Int
)

data class CreateGroupRequest(
    @SerializedName("name") val name: String
)

data class JoinGroupRequest(
    @SerializedName("invite_code") val inviteCode: String
)

data class LeaderboardEntryDto(
    @SerializedName("position") val position: Int,
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String,
    @SerializedName("score") val score: Int
)