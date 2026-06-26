package com.example.quinielaworldcup2026.data.repository

import com.example.quinielaworldcup2026.data.local.dao.GroupDao
import com.example.quinielaworldcup2026.data.remote.ApiService
import com.example.quinielaworldcup2026.data.remote.dto.CreateGroupRequest
import com.example.quinielaworldcup2026.data.remote.dto.JoinGroupRequest
import com.example.quinielaworldcup2026.data.remote.dto.LeaderboardEntryDto
import com.example.quinielaworldcup2026.data.remote.dto.ParticipantDto
import com.example.quinielaworldcup2026.domain.model.Group
import com.example.quinielaworldcup2026.util.toEntity
import com.example.quinielaworldcup2026.util.toDomain
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GroupRepository @Inject constructor(
    private val api: ApiService,
    private val dao: GroupDao
) {
    private val gson = Gson()
    val groups: Flow<List<Group>> = dao.getAllGroups().map { list -> list.map { it.toDomain() } }

    suspend fun refreshGroups(): String? {
        return try {
            val response = api.getGroups()
            if (response.isSuccessful) {
                val newGroups = response.body() ?: emptyList()
                val existingMap = dao.getAllGroupsList().associateBy { it.id }
                val entities = newGroups.map { dto ->
                    val existing = existingMap[dto.id]
                    dto.toEntity().copy(
                        participantsJson = existing?.participantsJson.orEmpty(),
                        leaderboardJson  = existing?.leaderboardJson.orEmpty()
                    )
                }
                dao.clearAll()
                dao.insertAll(entities)
                null
            } else {
                "Error grupos: ${response.code()}"
            }
        } catch (e: Exception) {
            "Sin conexión"
        }
    }

    suspend fun createGroup(name: String): String? {
        return try {
            val response = api.createGroup(CreateGroupRequest(name))
            if (response.isSuccessful) null
            else "No se pudo crear el grupo (${response.code()})"
        } catch (e: Exception) {
            "Sin conexión"
        }
    }

    suspend fun saveGroupDetail(
        id: Int,
        participants: List<ParticipantDto>,
        leaderboard: List<LeaderboardEntryDto>
    ) {
        val entity = dao.getGroupById(id) ?: return
        dao.update(entity.copy(
            participantsJson = gson.toJson(participants),
            leaderboardJson  = gson.toJson(leaderboard)
        ))
    }

    suspend fun getBasicGroupInfo(id: Int) = dao.getGroupById(id)

    suspend fun getCachedParticipants(id: Int): List<ParticipantDto> {
        val json = dao.getGroupById(id)?.participantsJson ?: return emptyList()
        return try {
            gson.fromJson(json, object : TypeToken<List<ParticipantDto>>() {}.type) ?: emptyList()
        } catch (e: Exception) { emptyList() }
    }

    suspend fun getCachedLeaderboard(id: Int): List<LeaderboardEntryDto> {
        val json = dao.getGroupById(id)?.leaderboardJson ?: return emptyList()
        return try {
            gson.fromJson(json, object : TypeToken<List<LeaderboardEntryDto>>() {}.type) ?: emptyList()
        } catch (e: Exception) { emptyList() }
    }

    suspend fun joinGroup(inviteCode: String): String? {
        return try {
            val response = api.joinGroup(JoinGroupRequest(inviteCode))
            when {
                response.isSuccessful -> null
                response.code() == 409 -> "Ya eres miembro de este grupo"
                response.code() == 404 -> "Código de invitación inválido"
                else -> "Error al unirse al grupo (${response.code()})"
            }
        } catch (e: Exception) {
            e.message
        }
    }
}