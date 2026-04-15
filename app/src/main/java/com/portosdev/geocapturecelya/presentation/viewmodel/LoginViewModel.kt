package com.portosdev.geocapturecelya.presentation.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.portosdev.geocapturecelya.core.Resource
import com.portosdev.geocapturecelya.domain.use_cases.auth.AuthUseCases
import com.portosdev.geocapturecelya.presentation.state.LoginUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.launch

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authUseCases: AuthUseCases,
) : ViewModel() {

    var state by mutableStateOf(LoginUiState())
        private set

    fun onEmailChange(email: String) {
        state = state.copy(email = email, errorMessage = null)
    }

    fun onPasswordChange(password: String) {
        state = state.copy(password = password, errorMessage = null)
    }

    fun loginWithEmail() {
        if (state.email.isBlank() || state.password.isBlank()) {
            state = state.copy(errorMessage = "Correo y contraseña son obligatorios.")
            return
        }

        viewModelScope.launch {
            state = state.copy(isLoading = true, errorMessage = null)
            when (val result = authUseCases.loginWithEmailUseCase(state.email.trim(), state.password)) {
                is Resource.Success -> {
                    state = state.copy(isLoading = false, isLoginSuccessful = true)
                }
                is Resource.Error -> {
                    state = state.copy(
                        isLoading = false,
                        errorMessage = result.message ?: "No se pudo iniciar sesión.",
                    )
                }
                is Resource.Loading -> {
                    state = state.copy(isLoading = true)
                }
            }
        }
    }

    fun loginWithGoogle(idToken: String) {
        viewModelScope.launch {
            state = state.copy(isLoading = true, errorMessage = null)
            when (val result = authUseCases.loginWithGoogleUseCase(idToken)) {
                is Resource.Success -> {
                    state = state.copy(isLoading = false, isLoginSuccessful = true)
                }
                is Resource.Error -> {
                    state = state.copy(
                        isLoading = false,
                        errorMessage = result.message ?: "No se pudo iniciar sesión con Google.",
                    )
                }
                is Resource.Loading -> {
                    state = state.copy(isLoading = true)
                }
            }
        }
    }

    fun onLoginSuccessConsumed() {
        state = state.copy(isLoginSuccessful = false)
    }

    fun clearError() {
        state = state.copy(errorMessage = null)
    }
}
