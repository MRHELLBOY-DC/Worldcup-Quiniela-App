package com.example.quinielaworldcup2026.data.repository

import com.example.quinielaworldcup2026.data.local.dao.PredictionDao
import com.example.quinielaworldcup2026.data.remote.ApiService
import com.example.quinielaworldcup2026.data.remote.dto.CreatePredictionRequest
import com.example.quinielaworldcup2026.data.remote.dto.PredictionDto
import com.example.quinielaworldcup2026.util.Resource
import com.example.quinielaworldcup2026.util.toDto
import com.example.quinielaworldcup2026.util.toEntity
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PredictionRepository @Inject constructor(
    private val api: ApiService,
    private val dao: PredictionDao
) {
    suspend fun getMyPredictions(): Result<List<PredictionDto>> {
        return try {
            val response = api.getMyPredictions()
            if (response.isSuccessful) {
                val list = response.body() ?: emptyList()
                dao.clearAll()
                dao.insertAll(list.map { it.toEntity() })
                Result.success(list)
            } else {
                throw Exception("Error ${response.code()}")
            }
        } catch (e: Exception) {
            val cached = dao.getAllPredictions()
            if (cached.isNotEmpty()) Result.success(cached.map { it.toDto() })
            else Result.failure(e)
        }
    }

    suspend fun savePrediction(
        matchId: Int,
        homeScore: Int,
        awayScore: Int
    ): Resource<PredictionDto> {
        return try {
            val response = api.createPrediction(CreatePredictionRequest(matchId, homeScore, awayScore))
            if (response.isSuccessful) {
                val prediction = response.body()?.prediction
                    ?: return Resource.Error("Respuesta vacía del servidor")
                dao.insert(prediction.toEntity())
                Resource.Success(prediction)
            } else if (response.code() == 422) {
                Resource.Error("No se puede pronosticar un partido en curso o finalizado")
            } else {
                Resource.Error("Error al guardar (${response.code()})")
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Error de red")
        }
    }
}