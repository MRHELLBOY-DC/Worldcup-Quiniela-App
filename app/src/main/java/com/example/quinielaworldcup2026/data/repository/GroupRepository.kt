package com.example.quinielaworldcup2026.data.repository

import com.example.quinielaworldcup2026.data.local.dao.GroupDao
import com.example.quinielaworldcup2026.data.remote.ApiService
import com.example.quinielaworldcup2026.data.remote.dto.CreateGroupRequest
import com.example.quinielaworldcup2026.data.remote.dto.JoinGroupRequest
import com.example.quinielaworldcup2026.domain.model.Group
import com.example.quinielaworldcup2026.util.toEntity
import com.example.quinielaworldcup2026.util.toDomain
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GroupRepository @Inject constructor(
    private val api: ApiService,
    private val dao: GroupDao
) {
    val groups: Flow<List<Group>> = dao.getAllGroups().map { list -> list.map { it.toDomain() } }

    suspend fun refreshGroups(): String? {
        return try {
            val response = api.getGroups()
            if (response.isSuccessful) {
                val entities = response.body()?.map { it.toEntity() } ?: emptyList()
                dao.clearAll()
                dao.insertAll(entities)
                null
            } else {
                "Error grupos: ${response.code()}"
            }
        } catch (e: Exception) {
            e.message
        }
    }

    suspend fun createGroup(name: String): String? {
        return try {
            val response = api.createGroup(CreateGroupRequest(name))
            if (response.isSuccessful) null
            else "No se pudo crear el grupo (${response.code()})"
        } catch (e: Exception) {
            e.message
        }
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