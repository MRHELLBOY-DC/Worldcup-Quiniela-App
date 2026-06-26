package com.example.quinielaworldcup2026.ui.screens.groups

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quinielaworldcup2026.data.remote.ApiService
import com.example.quinielaworldcup2026.util.toDomain
import com.example.quinielaworldcup2026.util.toEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GroupDetailViewModel @Inject constructor(
    private val api: ApiService,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val groupId: Int = checkNotNull(savedStateHandle["id"])

    private val _uiState = MutableStateFlow(GroupDetailUiState())
    val uiState: StateFlow<GroupDetailUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            val groupDeferred       = async { api.getGroupById(groupId) }
            val leaderboardDeferred = async { api.getGroupLeaderboard(groupId) }

            val groupResponse       = groupDeferred.await()
            val leaderboardResponse = leaderboardDeferred.await()

            val errors = mutableListOf<String>()

            if (groupResponse.isSuccessful) {
                groupResponse.body()?.let { g ->
                    _uiState.update {
                        it.copy(
                            groupName    = g.name.orEmpty(),
                            groupCode    = g.inviteCode.orEmpty(),
                            participants = g.participants ?: emptyList(),
                            nextMatches  = g.nextMatches?.map { m -> m.toEntity().toDomain() } ?: emptyList()
                        )
                    }
                }
            } else {
                errors += "No se pudo cargar el grupo (${groupResponse.code()})"
            }

            if (leaderboardResponse.isSuccessful) {
                _uiState.update { it.copy(leaderboard = leaderboardResponse.body() ?: emptyList()) }
            } else {
                errors += "No se pudo cargar el ranking (${leaderboardResponse.code()})"
            }

            _uiState.update {
                it.copy(
                    isLoading = false,
                    error = if (errors.isNotEmpty()) errors.joinToString(" · ") else null
                )
            }
        }
    }
}