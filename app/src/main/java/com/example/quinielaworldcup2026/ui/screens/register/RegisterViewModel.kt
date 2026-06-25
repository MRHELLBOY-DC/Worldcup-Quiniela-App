package com.example.quinielaworldcup2026.ui.screens.register

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quinielaworldcup2026.data.repository.AuthRepository
import com.example.quinielaworldcup2026.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val repository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState

    fun onNameChange(value: String)                 { _uiState.value = _uiState.value.copy(name = value, error = null) }
    fun onEmailChange(value: String)                { _uiState.value = _uiState.value.copy(email = value, error = null) }
    fun onPasswordChange(value: String)             { _uiState.value = _uiState.value.copy(password = value, error = null) }
    fun onPasswordConfirmationChange(value: String) { _uiState.value = _uiState.value.copy(passwordConfirmation = value, error = null) }

    fun register() {
        val state = _uiState.value

        val validationError = when {
            state.name.isBlank() || state.email.isBlank() ||
            state.password.isBlank() || state.passwordConfirmation.isBlank() ->
                "Todos los campos son obligatorios"
            !android.util.Patterns.EMAIL_ADDRESS.matcher(state.email).matches() ->
                "El correo no tiene un formato válido"
            state.password.length < 8 ->
                "La contraseña debe tener al menos 8 caracteres"
            state.password != state.passwordConfirmation ->
                "Las contraseñas no coinciden"
            else -> null
        }

        if (validationError != null) {
            _uiState.value = state.copy(error = validationError)
            return
        }

        viewModelScope.launch {
            _uiState.value = state.copy(isLoading = true, error = null)
            when (val result = repository.register(
                name = state.name.trim(),
                email = state.email.trim(),
                password = state.password,
                passwordConfirmation = state.passwordConfirmation
            )) {
                is Resource.Success -> _uiState.value = _uiState.value.copy(isLoading = false, registerSuccess = true)
                is Resource.Error   -> _uiState.value = _uiState.value.copy(isLoading = false, error = result.message)
                Resource.Loading    -> Unit
            }
        }
    }
}