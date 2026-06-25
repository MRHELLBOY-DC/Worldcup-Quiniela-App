package com.example.quinielaworldcup2026.data.remote.dto

import com.google.gson.annotations.SerializedName

data class StadiumDto(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String,
    @SerializedName("city") val city: String,
    @SerializedName("country") val country: String,
    @SerializedName("latitude") val latitude: Double,
    @SerializedName("longitude") val longitude: Double,
    @SerializedName("capacity") val capacity: Int
)
