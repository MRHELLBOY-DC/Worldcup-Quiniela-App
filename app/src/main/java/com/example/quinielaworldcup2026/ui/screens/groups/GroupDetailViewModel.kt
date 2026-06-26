package com.example.quinielaworldcup2026.ui.screens.groups

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quinielaworldcup2026.data.remote.ApiService
import com.example.quinielaworldcup2026.data.repository.GroupRepository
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
    private val groupRepository: GroupRepository,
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

            val groupDeferred       = async { runCatching { api.getGroupById(groupId) } }
            val leaderboardDeferred = async { runCatching { api.getGroupLeaderboard(groupId) } }

            val groupResult       = groupDeferred.await()
            val leaderboardResult = leaderboardDeferred.await()

            val groupResponse       = groupResult.getOrNull()
            val leaderboardResponse = leaderboardResult.getOrNull()

            val participants = if (groupResponse?.isSuccessful == true) {
                groupResponse.body()?.let { g ->
                    val parts = g.participants ?: emptyList()
                    _uiState.update {
                        it.copy(
                            groupName    = g.name.orEmpty(),
                            groupCode    = g.inviteCode.orEmpty(),
                            participants = parts,
                            nextMatches  = g.nextMatches?.map { m -> m.toEntity().toDomain() } ?: emptyList()
                        )
                    }
                    parts
                } ?: emptyList()
            } else {
                val cached = groupRepository.getCachedParticipants(groupId)
                groupRepository.getBasicGroupInfo(groupId)?.let { entity ->
                    _uiState.update { it.copy(groupName = entity.name, groupCode = entity.code) }
                }
                if (cached.isNotEmpty()) _uiState.update { it.copy(participants = cached) }
                cached
            }

            val leaderboard = if (leaderboardResponse?.isSuccessful == true) {
                val lb = leaderboardResponse.body() ?: emptyList()
                _uiState.update { it.copy(leaderboard = lb) }
                lb
            } else {
                val cached = groupRepository.getCachedLeaderboard(groupId)
                if (cached.isNotEmpty()) _uiState.update { it.copy(leaderboard = cached) }
                cached
            }

            if (groupResponse?.isSuccessful == true && leaderboardResponse?.isSuccessful == true) {
                groupRepository.saveGroupDetail(groupId, participants, leaderboard)
            }

            val hasData = _uiState.value.groupName.isNotEmpty() || _uiState.value.participants.isNotEmpty()
            _uiState.update {
                it.copy(
                    isLoading = false,
                    error = if (!hasData && groupResult.isFailure) "Sin conexión" else null
                )
            }
        }
    }
}