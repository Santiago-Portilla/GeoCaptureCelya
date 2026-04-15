package com.portosdev.geocapturecelya.presentation.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.portosdev.geocapturecelya.domain.use_cases.evidence.EvidenceUseCases
import com.portosdev.geocapturecelya.presentation.navigation.ScreenRoutes
import com.portosdev.geocapturecelya.presentation.state.EvidenceDetailUiState
import com.portosdev.geocapturecelya.presentation.state.EvidenceListItemUi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class EvidenceDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val evidenceUseCases: EvidenceUseCases,
) : ViewModel() {

    var state = androidx.compose.runtime.mutableStateOf(EvidenceDetailUiState())
        private set

    private val evidenceId: String = savedStateHandle.get<String>(ScreenRoutes.Detail.ARG_EVIDENCE_ID).orEmpty()

    init {
        observeEvidence()
    }

    private fun observeEvidence() {
        if (evidenceId.isBlank()) {
            state.value = state.value.copy(
                isLoading = false,
                errorMessage = "No se recibió un identificador de evidencia válido.",
            )
            return
        }

        viewModelScope.launch {
            evidenceUseCases.getEvidenceByIdUseCase(evidenceId)
                .catch {
                    state.value = state.value.copy(
                        isLoading = false,
                        errorMessage = "No se pudo cargar el detalle de la evidencia.",
                    )
                }
                .collect { evidence ->
                    state.value = if (evidence == null) {
                        EvidenceDetailUiState(
                            isLoading = false,
                            errorMessage = "La evidencia solicitada ya no existe.",
                        )
                    } else {
                        EvidenceDetailUiState(
                            isLoading = false,
                            evidence = EvidenceListItemUi(
                                id = evidence.id,
                                title = evidence.title,
                                description = evidence.description,
                                subtitle = buildSubtitle(evidence.timestamp, evidence.isSynced),
                                photoUri = evidence.photoUri,
                                isSynced = evidence.isSynced,
                            ),
                            latitude = evidence.latitude,
                            longitude = evidence.longitude,
                            distanceToBaseMeters = evidence.distanceToBaseMeters,
                        )
                    }
                }
        }
    }

    private fun buildSubtitle(timestamp: Long, isSynced: Boolean): String {
        val formatter = SimpleDateFormat("dd/MM/yyyy hh:mm a", Locale.getDefault())
        val syncLabel = if (isSynced) "Sincronizada" else "Pendiente de sync"
        return "$syncLabel • ${formatter.format(Date(timestamp))}"
    }
}
