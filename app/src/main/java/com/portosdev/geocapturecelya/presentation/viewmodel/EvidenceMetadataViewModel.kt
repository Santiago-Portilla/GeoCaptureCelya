package com.portosdev.geocapturecelya.presentation.viewmodel

import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.portosdev.geocapturecelya.domain.model.Evidence
import com.portosdev.geocapturecelya.domain.use_cases.evidence.EvidenceUseCases
import com.portosdev.geocapturecelya.presentation.navigation.ScreenRoutes
import com.portosdev.geocapturecelya.presentation.state.EvidenceMetadataUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

/**
 * ViewModel del formulario de metadatos.
 */
@HiltViewModel
class EvidenceMetadataViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val evidenceUseCases: EvidenceUseCases,
) : ViewModel() {

    private val imagePathArg = savedStateHandle.get<String>(ScreenRoutes.Metadata.ARG_IMAGE_PATH).orEmpty()
    private val latitudeArg = savedStateHandle.get<String>(ScreenRoutes.Metadata.ARG_LATITUDE)
    private val longitudeArg = savedStateHandle.get<String>(ScreenRoutes.Metadata.ARG_LONGITUDE)
    private val distanceArg = savedStateHandle.get<String>(ScreenRoutes.Metadata.ARG_DISTANCE)

    var state by mutableStateOf(
        EvidenceMetadataUiState(
            imagePath = Uri.decode(imagePathArg),
            latitude = latitudeArg?.toDoubleOrNull() ?: 0.0,
            longitude = longitudeArg?.toDoubleOrNull() ?: 0.0,
            distanceToBaseMeters = distanceArg?.toIntOrNull() ?: 0,
        ),
    )
        private set

    fun onTitleChange(value: String) {
        state = state.copy(title = value)
    }

    fun onDescriptionChange(value: String) {
        state = state.copy(description = value)
    }

    fun saveEvidence() {
        if (state.title.isBlank()) {
            state = state.copy(errorMessage = "El nombre de la evidencia es obligatorio.")
            return
        }

        viewModelScope.launch {
            state = state.copy(isSaving = true, errorMessage = null)

            runCatching {
                evidenceUseCases.saveEvidenceUseCase(
                    Evidence(
                        id = UUID.randomUUID().toString(),
                        userId = "",
                        title = state.title.trim(),
                        description = state.description.trim(),
                        photoUri = state.imagePath,
                        latitude = state.latitude,
                        longitude = state.longitude,
                        timestamp = System.currentTimeMillis(),
                        isSynced = false,
                        distanceToBaseMeters = state.distanceToBaseMeters,
                    ),
                )
            }.onSuccess {
                state = state.copy(isSaving = false, saveSuccess = true)
            }.onFailure {
                state = state.copy(
                    isSaving = false,
                    errorMessage = "No se pudo guardar la evidencia localmente.",
                )
            }
        }
    }

    fun consumeSaveSuccess() {
        state = state.copy(saveSuccess = false)
    }
}