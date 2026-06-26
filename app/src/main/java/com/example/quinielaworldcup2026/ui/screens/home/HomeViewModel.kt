package com.example.quinielaworldcup2026.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quinielaworldcup2026.data.datastore.UserPreferences
import com.example.quinielaworldcup2026.data.local.dao.UserDao
import com.example.quinielaworldcup2026.data.remote.ApiService
import com.example.quinielaworldcup2026.data.repository.AuthRepository
import com.example.quinielaworldcup2026.data.repository.GroupRepository
import com.example.quinielaworldcup2026.data.repository.MatchRepository
import com.example.quinielaworldcup2026.data.repository.PredictionRepository
import com.example.quinielaworldcup2026.util.toEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val groupRepository: GroupRepository,
    private val matchRepository: MatchRepository,
    private val predictionRepository: PredictionRepository,
    private val authRepository: AuthRepository,
    private val userPreferences: UserPreferences,
    private val userDao: UserDao,
    private val api: ApiService
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState

    init {
        observeLocalData()
    }

    private fun observeLocalData() {
        viewModelScope.launch {
            userDao.getUser().collect { user ->
                if (user != null) {
                    _uiState.update { it.copy(userName = user.name, points = user.points) }
                } else {
                    userPreferences.name.firstOrNull()?.let { name ->
                        _uiState.update { it.copy(userName = name) }
                    }
                }
            }
        }
        viewModelScope.launch {
            groupRepository.groups.collect { groups ->
                _uiState.update { it.copy(groups = groups) }
            }
        }
        viewModelScope.launch {
            matchRepository.nextMatches.collect { matches ->
                _uiState.update { it.copy(nextMatches = matches) }
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            _uiState.update { it.copy(logoutSuccess = true) }
        }
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val errors = mutableListOf<String>()

            val profileDeferred     = async { runCatching { api.getProfile() } }
            val predictionsDeferred = async { predictionRepository.getMyPredictions() }
            val groupsDeferred      = async { groupRepository.refreshGroups() }
            val matchesDeferred     = async { matchRepository.refreshNextMatches() }

            profileDeferred.await().onSuccess { response ->
                if (response.isSuccessful) {
                    response.body()?.let { user ->
                        userDao.clearAll()
                        userDao.insertUser(user.toEntity())
                        userPreferences.saveSession(
                            token = userPreferences.token.firstOrNull() ?: "",
                            name  = user.name,
                            email = user.email
                        )
                        _uiState.update { it.copy(points = user.totalScore, userName = user.name) }
                    }
                } else {
                    errors += "Perfil: ${response.code()}"
                }
            }.onFailure { errors += (it.message ?: "Sin conexión") }

            predictionsDeferred.await().getOrNull()?.let { predictions ->
                _uiState.update {
                    it.copy(
                        totalPredictions   = predictions.size,
                        correctPredictions = predictions.count { p -> (p.pointsEarned ?: 0) > 0 }
                    )
                }
            }

            groupsDeferred.await()?.let { errors += it }
            matchesDeferred.await()?.let { errors += it }

            val hasData = _uiState.value.groups.isNotEmpty() || _uiState.value.nextMatches.isNotEmpty()
            _uiState.update {
                it.copy(
                    isLoading = false,
                    error = if (errors.isNotEmpty() && !hasData) "Sin conexión" else null
                )
            }
        }
    }
}