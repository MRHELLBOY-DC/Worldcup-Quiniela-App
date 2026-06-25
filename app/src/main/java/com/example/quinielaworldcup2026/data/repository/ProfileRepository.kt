package com.example.quinielaworldcup2026.data.repository

import com.example.quinielaworldcup2026.data.datastore.UserPreferences
import com.example.quinielaworldcup2026.data.local.dao.GroupDao
import com.example.quinielaworldcup2026.data.local.dao.MatchDao
import com.example.quinielaworldcup2026.data.local.dao.PredictionDao
import com.example.quinielaworldcup2026.data.local.dao.UserDao
import com.example.quinielaworldcup2026.data.remote.ApiService
import com.example.quinielaworldcup2026.domain.model.User
import com.example.quinielaworldcup2026.util.Resource
import com.example.quinielaworldcup2026.util.toDomain
import com.example.quinielaworldcup2026.util.toEntity
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProfileRepository @Inject constructor(
    private val api: ApiService,
    private val userDao: UserDao,
    private val groupDao: GroupDao,
    private val matchDao: MatchDao,
    private val predictionDao: PredictionDao,
    private val prefs: UserPreferences
) {
    suspend fun getProfile(): Resource<User> {
        return try {
            val response = api.getProfile()
            if (response.isSuccessful) {
                val dto = response.body()!!
                userDao.insertUser(dto.toEntity())
                Resource.Success(dto.toDomain())
            } else {
                val cached = userDao.getUserOnce()
                if (cached != null) Resource.Success(cached.toDomain())
                else Resource.Error("Error al cargar perfil (${response.code()})")
            }
        } catch (e: Exception) {
            val cached = userDao.getUserOnce()
            if (cached != null) Resource.Success(cached.toDomain())
            else Resource.Error(e.message ?: "Error de conexión")
        }
    }

    suspend fun logout() {
        try { api.logout() } catch (_: Exception) {}
        prefs.clearSession()
        userDao.clearAll()
        groupDao.clearAll()
        matchDao.clearAll()
        predictionDao.clearAll()
    }
}