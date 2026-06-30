package com.example.quinielaworldcup2026.data.remote

import com.example.quinielaworldcup2026.data.remote.dto.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // Auth
    @POST("api/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("api/register")
    suspend fun register(@Body request: RegisterRequest): Response<LoginResponse>

    @POST("api/logout")
    suspend fun logout(): Response<Unit>

    // Profile
    @GET("api/profile")
    suspend fun getProfile(): Response<UserDto>

    // Groups
    @GET("api/groups")
    suspend fun getGroups(): Response<List<GroupDto>>

    @POST("api/groups")
    suspend fun createGroup(@Body request: CreateGroupRequest): Response<GroupDto>

    @POST("api/groups/join")
    suspend fun joinGroup(@Body request: JoinGroupRequest): Response<Unit>

    @GET("api/groups/{id}")
    suspend fun getGroupById(@Path("id") id: Int): Response<GroupDetailDto>

    @GET("api/groups/{id}/leaderboard")
    suspend fun getGroupLeaderboard(@Path("id") id: Int): Response<List<LeaderboardEntryDto>>

    // Matches
    @GET("api/matches")
    suspend fun getMatches(
        @Query("next")   next:   Boolean? = null,
        @Query("phase")  phase:  String?  = null,
        @Query("status") status: String?  = null,
        @Query("date")   date:   String?  = null
    ): Response<List<MatchDto>>

    @GET("api/matches/{id}")
    suspend fun getMatchById(@Path("id") id: Int): Response<MatchDto>

    @GET("api/matches/updates")
    suspend fun getMatchUpdates(
        @Query("since") since: String? = null
    ): Response<MatchUpdatesResponse>

    // Predictions
    @POST("api/predictions")
    suspend fun createPrediction(@Body request: CreatePredictionRequest): Response<CreatePredictionResponse>

    @GET("api/predictions/me")
    suspend fun getMyPredictions(): Response<List<PredictionDto>>

    // Stadiums
    @GET("api/stadiums")
    suspend fun getStadiums(): Response<List<StadiumDto>>

    @GET("api/stadiums/{id}")
    suspend fun getStadiumById(@Path("id") id: Int): Response<StadiumDto>

    @GET("api/stadiums/{id}/matches")
    suspend fun getStadiumMatches(@Path("id") id: Int): Response<List<MatchDto>>
}