package com.portosdev.geocapturecelya.presentation.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.portosdev.geocapturecelya.domain.model.LocationPoint
import com.portosdev.geocapturecelya.domain.use_cases.location.LocationUseCases
import com.portosdev.geocapturecelya.presentation.state.SetupLocationUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SetupLocationViewModel @Inject constructor(
    private val locationUseCases: LocationUseCases,
) : ViewModel() {

    var state by mutableStateOf(SetupLocationUiState())
        private set

    fun onPermissionResult(isGranted: Boolean) {
        state = state.copy(hasPermission = isGranted)
        if (isGranted) {
            loadCurrentLocation()
        } else {
            state = state.copy(errorMessage = "Se necesita permiso de ubicación para fijar la base.")
        }
    }

    fun loadCurrentLocation() {
        if (!state.hasPermission) return

        viewModelScope.launch {
            state = state.copy(isLoading = true, errorMessage = null)

            val currentLocation = locationUseCases.getCurrentLocationUseCase()
            if (currentLocation == null) {
                state = state.copy(
                    isLoading = false,
                    errorMessage = "No fue posible obtener tu ubicación actual. Verifica GPS y vuelve a intentar.",
                )
                return@launch
            }

            state = state.copy(
                isLoading = false,
                currentLocationLabel = currentLocation.toReadableLabel(),
                errorMessage = null,
            )
        }
    }

    fun saveBaseLocation(onSuccess: () -> Unit) {
        if (!state.hasPermission) {
            state = state.copy(errorMessage = "Debes conceder el permiso de ubicación antes de continuar.")
            return
        }

        viewModelScope.launch {
            state = state.copy(isLoading = true, errorMessage = null)

            val currentLocation = locationUseCases.getCurrentLocationUseCase()
            if (currentLocation == null) {
                state = state.copy(
                    isLoading = false,
                    errorMessage = "No se pudo fijar la ubicación base porque no hay lectura GPS disponible.",
                )
                return@launch
            }

            locationUseCases.saveBaseLocationUseCase(currentLocation)
            state = state.copy(
                isLoading = false,
                currentLocationLabel = currentLocation.toReadableLabel(),
                isBaseLocationSaved = true,
                errorMessage = null,
            )
            onSuccess()
        }
    }

    fun clearError() {
        state = state.copy(errorMessage = null)
    }
}

private fun LocationPoint.toReadableLabel(): String =
    "Lat %.5f, Lng %.5f".format(latitude, longitude)
