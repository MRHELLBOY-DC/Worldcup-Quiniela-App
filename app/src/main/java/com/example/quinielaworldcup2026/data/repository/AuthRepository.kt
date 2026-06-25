package com.example.quinielaworldcup2026.data.repository

import com.example.quinielaworldcup2026.data.datastore.UserPreferences
import com.example.quinielaworldcup2026.data.remote.ApiService
import com.example.quinielaworldcup2026.data.remote.dto.LoginRequest
import com.example.quinielaworldcup2026.data.remote.dto.RegisterRequest
import com.example.quinielaworldcup2026.util.Resource
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val api: ApiService,
    private val prefs: UserPreferences
) {
    suspend fun login(email: String, password: String): Resource<Unit> {
        return try {
            val response = api.login(LoginRequest(email, password))
            if (response.isSuccessful) {
                val body = response.body()!!
                prefs.saveSession(
                    token = body.token,
                    name  = body.name ?: "",
                    email = body.email ?: email
                )
                Resource.Success(Unit)
            } else {
                Resource.Error(parseError(response.errorBody()?.string()))
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Error de conexión")
        }
    }

    suspend fun register(name: String, email: String, password: String, passwordConfirmation: String): Resource<Unit> {
        return try {
            val response = api.register(RegisterRequest(name, email, password, passwordConfirmation))
            if (response.isSuccessful) {
                val body = response.body()!!
                prefs.saveSession(
                    token = body.token,
                    name  = body.name ?: name,
                    email = body.email ?: email
                )
                Resource.Success(Unit)
            } else {
                Resource.Error(parseError(response.errorBody()?.string()))
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Error de conexión")
        }
    }

    suspend fun logout(): Resource<Unit> {
        return try {
            api.logout()
            prefs.clearSession()
            Resource.Success(Unit)
        } catch (e: Exception) {
            prefs.clearSession()
            Resource.Success(Unit)
        }
    }

    private fun parseError(errorBody: String?): String {
        return try {
            val json = JSONObject(errorBody ?: "")
            val errors = json.optJSONObject("errors")
            if (errors != null) {
                val firstKey = errors.keys().next()
                errors.getJSONArray(firstKey).getString(0)
            } else {
                json.optString("message", "Error desconocido")
            }
        } catch (e: Exception) {
            "Error desconocido"
        }
    }
}