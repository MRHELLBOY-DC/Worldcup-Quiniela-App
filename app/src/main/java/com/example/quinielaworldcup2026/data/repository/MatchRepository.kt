package com.example.quinielaworldcup2026.data.repository

import com.example.quinielaworldcup2026.data.datastore.UserPreferences
import com.example.quinielaworldcup2026.data.local.dao.MatchDao
import com.example.quinielaworldcup2026.data.remote.ApiService
import com.example.quinielaworldcup2026.domain.model.Match
import com.example.quinielaworldcup2026.util.toEntity
import com.example.quinielaworldcup2026.util.toDomain
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MatchRepository @Inject constructor(
    private val api: ApiService,
    private val dao: MatchDao,
    private val userPreferences: UserPreferences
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
                val all = response.body() ?: emptyList()
                if (all.isNotEmpty()) dao.insertAll(all.map { it.toEntity() })
                Result.success(all.map { it.toEntity().toDomain() })
            } else {
                throw Exception("Error ${response.code()}")
            }
        } catch (e: Exception) {
            val cached = dao.getAllMatchesOnce()
                .filter { entity ->
                    (status == null || entity.status == status) &&
                    (phase  == null || entity.stage.contains(phase, ignoreCase = true)) &&
                    (date   == null || entity.date.startsWith(date))
                }
                .map { it.toDomain() }
            if (cached.isNotEmpty()) Result.success(cached)
            else Result.failure(Exception("Sin conexión"))
        }
    }

    suspend fun getMatchById(id: Int): Result<Match> {
        return try {
            val response = api.getMatchById(id)
            if (response.isSuccessful) {
                val match = response.body()?.toEntity() ?: throw Exception("Respuesta vacía")
                dao.insertAll(listOf(match))
                Result.success(match.toDomain())
            } else {
                throw Exception("Error ${response.code()}")
            }
        } catch (e: Exception) {
            val cached = dao.getMatchById(id)
            if (cached != null) Result.success(cached.toDomain())
            else Result.failure(Exception("Sin conexión"))
        }
    }

    suspend fun syncUpdates(): String? {
        return try {
            val lastSync = userPreferences.lastMatchSync.firstOrNull()
            val since = lastSync?.let {
                Instant.ofEpochMilli(it)
                    .atOffset(ZoneOffset.UTC)
                    .format(DateTimeFormatter.ISO_OFFSET_DATE_TIME)
            }
            val response = api.getMatchUpdates(since = since)
            if (response.isSuccessful) {
                val entities = response.body()?.matches?.map { it.toEntity() } ?: emptyList()
                if (entities.isNotEmpty()) dao.insertAll(entities)
                userPreferences.saveLastMatchSync(System.currentTimeMillis())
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
                if (entities.isNotEmpty()) dao.insertAll(entities)
                null
            } else {
                "Error partidos: ${response.code()}"
            }
        } catch (e: Exception) {
            "Sin conexión"
        }
    }
}