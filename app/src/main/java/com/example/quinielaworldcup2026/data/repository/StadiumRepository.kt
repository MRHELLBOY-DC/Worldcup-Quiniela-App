package com.example.quinielaworldcup2026.data.repository

import com.example.quinielaworldcup2026.data.local.dao.MatchDao
import com.example.quinielaworldcup2026.data.local.dao.StadiumDao
import com.example.quinielaworldcup2026.data.remote.ApiService
import com.example.quinielaworldcup2026.domain.model.Match
import com.example.quinielaworldcup2026.domain.model.Stadium
import com.example.quinielaworldcup2026.util.toDomain
import com.example.quinielaworldcup2026.util.toEntity
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StadiumRepository @Inject constructor(
    private val api: ApiService,
    private val dao: StadiumDao,
    private val matchDao: MatchDao
) {
    suspend fun getStadiums(): Result<List<Stadium>> {
        return try {
            val response = api.getStadiums()
            if (response.isSuccessful) {
                val list = response.body() ?: emptyList()
                dao.clearAll()
                dao.insertAll(list.map { it.toEntity() })
                Result.success(list.map { it.toDomain() })
            } else {
                throw Exception("Error ${response.code()}")
            }
        } catch (e: Exception) {
            val cached = dao.getAllStadiums()
            if (cached.isNotEmpty()) Result.success(cached.map { it.toDomain() })
            else Result.failure(Exception("Sin conexión"))
        }
    }

    suspend fun getStadiumById(id: Int): Result<Stadium> {
        return try {
            val response = api.getStadiumById(id)
            if (response.isSuccessful) {
                Result.success(response.body()!!.toDomain())
            } else {
                throw Exception("Error ${response.code()}")
            }
        } catch (e: Exception) {
            val cached = dao.getStadiumById(id)
            if (cached != null) Result.success(cached.toDomain())
            else Result.failure(Exception("Sin conexión"))
        }
    }

    suspend fun getStadiumMatches(stadiumId: Int): Result<List<Match>> {
        return try {
            val response = api.getStadiumMatches(stadiumId)
            if (response.isSuccessful) {
                val matches = response.body()?.map { it.toEntity().toDomain() } ?: emptyList()
                Result.success(matches)
            } else {
                throw Exception("Error ${response.code()}")
            }
        } catch (e: Exception) {
            val cached = matchDao.getMatchesByStadiumId(stadiumId)
            if (cached.isNotEmpty()) Result.success(cached.map { it.toDomain() })
            else Result.failure(Exception("Sin conexión"))
        }
    }
}