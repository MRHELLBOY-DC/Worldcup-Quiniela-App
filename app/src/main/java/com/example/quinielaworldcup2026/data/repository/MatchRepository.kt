package com.example.quinielaworldcup2026.data.repository

import com.example.quinielaworldcup2026.data.local.dao.MatchDao
import com.example.quinielaworldcup2026.data.remote.ApiService
import com.example.quinielaworldcup2026.domain.model.Match
import com.example.quinielaworldcup2026.util.toEntity
import com.example.quinielaworldcup2026.util.toDomain
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MatchRepository @Inject constructor(
    private val api: ApiService,
    private val dao: MatchDao
) {
    val nextMatches: Flow<List<Match>> = dao.getNextMatches().map { list -> list.map { it.toDomain() } }

    suspend fun getFilteredMatches(
        phase: String? = null,
        status: String? = null,
        date: String? = null
    ): Result<List<Match>> {
        return try {
            val response = api.getMatches(phase = phase, status = status, date = date)
            if (response.isSuccessful) {
                val matches = response.body()?.map { it.toEntity().toDomain() } ?: emptyList()
                Result.success(matches)
            } else {
                throw Exception("Error ${response.code()}")
            }
        } catch (e: Exception) {
            val cached = dao.getAllMatchesOnce()
                .filter { entity ->
                    (status == null || entity.status == status) &&
                    (phase  == null || entity.stage.contains(phase))
                }
                .map { it.toDomain() }
            if (cached.isNotEmpty()) Result.success(cached)
            else Result.failure(e)
        }
    }

    suspend fun syncUpdates(): String? {
        return try {
            val response = api.getMatchUpdates()
            if (response.isSuccessful) {
                val entities = response.body()?.map { it.toEntity() } ?: emptyList()
                if (entities.isNotEmpty()) dao.insertAll(entities)
                null
            } else {
                "Error sync: ${response.code()}"
            }
        } catch (e: Exception) {
            e.message
        }
    }

    suspend fun refreshNextMatches(): String? {
        return try {
            val response = api.getMatches(next = true)
            if (response.isSuccessful) {
                val entities = response.body()?.map { it.toEntity() } ?: emptyList()
                dao.clearAll()
                dao.insertAll(entities)
                null
            } else {
                "Error partidos: ${response.code()}"
            }
        } catch (e: Exception) {
            e.message
        }
    }
}