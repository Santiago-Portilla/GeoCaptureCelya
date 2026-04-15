package com.portosdev.geocapturecelya.presentation.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.portosdev.geocapturecelya.domain.use_cases.auth.AuthUseCases
import com.portosdev.geocapturecelya.presentation.state.SplashDestination
import com.portosdev.geocapturecelya.presentation.state.SplashUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.launch

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val authUseCases: AuthUseCases,
) : ViewModel() {

    var state by mutableStateOf(SplashUiState())
        private set

    init {
        resolveDestination()
    }

    private fun resolveDestination() {
        viewModelScope.launch {
            val hasActiveSession = authUseCases.checkActiveSessionUseCase()
            state = state.copy(
                isLoading = false,
                destination = if (hasActiveSession) {
                    SplashDestination.MAIN
                } else {
                    SplashDestination.AUTH
                },
            )
        }
    }

    fun consumeNavigation() {
        state = state.copy(destination = null)
    }
}
