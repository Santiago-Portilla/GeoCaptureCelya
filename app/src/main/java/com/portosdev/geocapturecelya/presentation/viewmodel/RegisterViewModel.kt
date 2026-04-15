package com.portosdev.geocapturecelya.presentation.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.portosdev.geocapturecelya.core.Resource
import com.portosdev.geocapturecelya.domain.use_cases.auth.AuthUseCases
import com.portosdev.geocapturecelya.presentation.state.RegisterUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.launch

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val authUseCases: AuthUseCases,
) : ViewModel() {

    var state by mutableStateOf(RegisterUiState())
        private set

    fun onFullNameChange(value: String) {
        state = state.copy(fullName = value, errorMessage = null)
    }

    fun onEmailChange(value: String) {
        state = state.copy(email = value, errorMessage = null)
    }

    fun onPasswordChange(value: String) {
        state = state.copy(password = value, errorMessage = null)
    }

    fun register() {
        if (state.fullName.isBlank() || state.email.isBlank() || state.password.isBlank()) {
            state = state.copy(errorMessage = "Nombre, correo y contraseña son obligatorios.")
            return
        }

        viewModelScope.launch {
            state = state.copy(isLoading = true, errorMessage = null)
            when (
                val result = authUseCases.registerWithEmailUseCase(
                    state.fullName.trim(),
                    state.email.trim(),
                    state.password,
                )
            ) {
                is Resource.Success -> state = state.copy(isLoading = false, isRegisterSuccessful = true)
                is Resource.Error -> state = state.copy(
                    isLoading = false,
                    errorMessage = result.message ?: "No se pudo crear la cuenta.",
                )
                is Resource.Loading -> state = state.copy(isLoading = true)
            }
        }
    }

    fun onRegisterSuccessConsumed() {
        state = state.copy(isRegisterSuccessful = false)
    }

    fun clearError() {
        state = state.copy(errorMessage = null)
    }
}
