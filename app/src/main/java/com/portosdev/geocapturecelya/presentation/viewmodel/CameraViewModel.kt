package com.portosdev.geocapturecelya.presentation.viewmodel

import android.graphics.Bitmap
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.portosdev.geocapturecelya.core.storage.ImageStorageManager
import com.portosdev.geocapturecelya.domain.model.LocationPoint
import com.portosdev.geocapturecelya.domain.use_cases.location.LocationUseCases
import com.portosdev.geocapturecelya.presentation.state.CameraUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel de cámara.
 *
 * Valida ubicación y prepara la navegación al formulario de metadatos después de capturar la foto.
 */
@HiltViewModel
class CameraViewModel @Inject constructor(
    private val locationUseCases: LocationUseCases,
    private val imageStorageManager: ImageStorageManager,
) : ViewModel() {

    var state by mutableStateOf(CameraUiState())
        private set

    fun checkCurrentLocation(hasPermission: Boolean) {
        if (!hasPermission) {
            state = state.copy(
                isCheckingLocation = false,
                errorMessage = "Se necesita permiso de ubicación para validar el radio permitido.",
            )
            return
        }

        viewModelScope.launch {
            state = state.copy(isCheckingLocation = true, errorMessage = null)

            val baseLocation = locationUseCases.getBaseLocationUseCase()
            if (baseLocation == null) {
                state = state.copy(
                    isCheckingLocation = false,
                    errorMessage = "No hay ubicación base configurada. Regresa al setup para fijarla.",
                )
                return@launch
            }

            val currentLocation = locationUseCases.getCurrentLocationUseCase()
            if (currentLocation == null) {
                state = state.copy(
                    isCheckingLocation = false,
                    baseLocationLabel = baseLocation.toReadableLabel(),
                    errorMessage = "No fue posible obtener la ubicación actual. Intenta de nuevo.",
                )
                return@launch
            }

            val validation = locationUseCases.validateLocationRadiusUseCase(
                baseLocation = baseLocation,
                currentLocation = currentLocation,
            )

            state = state.copy(
                isCheckingLocation = false,
                isInsideAllowedRadius = validation.isInsideAllowedRadius,
                distanceToBaseMeters = validation.distanceMeters,
                allowedRadiusMeters = validation.allowedRadiusMeters,
                currentLocationLabel = currentLocation.toReadableLabel(),
                baseLocationLabel = baseLocation.toReadableLabel(),
                currentLatitude = currentLocation.latitude,
                currentLongitude = currentLocation.longitude,
                errorMessage = null,
            )
        }
    }

    fun saveCapturedPhoto(
        bitmap: Bitmap,
        onPhotoSaved: (imagePath: String, latitude: Double, longitude: Double, distanceMeters: Int) -> Unit,
    ) {
        val latitude = state.currentLatitude
        val longitude = state.currentLongitude
        val distanceMeters = state.distanceToBaseMeters

        if (!state.isInsideAllowedRadius || latitude == null || longitude == null || distanceMeters == null) {
            state = state.copy(
                errorMessage = "La captura solo es válida cuando la ubicación ha sido verificada dentro del radio permitido.",
            )
            return
        }

        viewModelScope.launch {
            state = state.copy(isSavingPhoto = true, errorMessage = null)
            runCatching {
                imageStorageManager.saveBitmap(bitmap)
            }.onSuccess { path ->
                state = state.copy(isSavingPhoto = false)
                onPhotoSaved(path, latitude, longitude, distanceMeters)
            }.onFailure {
                state = state.copy(
                    isSavingPhoto = false,
                    errorMessage = "No se pudo guardar la fotografía capturada.",
                )
            }
        }
    }

    fun clearError() {
        state = state.copy(errorMessage = null)
    }
}

private fun LocationPoint.toReadableLabel(): String =
    "Lat %.5f, Lng %.5f".format(latitude, longitude)
