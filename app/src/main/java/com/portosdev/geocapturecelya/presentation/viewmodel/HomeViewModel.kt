package com.portosdev.geocapturecelya.presentation.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.portosdev.geocapturecelya.domain.use_cases.auth.AuthUseCases
import com.portosdev.geocapturecelya.domain.use_cases.evidence.EvidenceUseCases
import com.portosdev.geocapturecelya.presentation.state.EvidenceListItemUi
import com.portosdev.geocapturecelya.presentation.state.HomeUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

/**
 * ViewModel del home.
 *
 * Observa evidencias locales, permite búsqueda, ejecuta sincronización real contra backend
 * y permite cerrar sesión limpiando la persistencia local.
 */
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val evidenceUseCases: EvidenceUseCases,
    private val authUseCases: AuthUseCases,
) : ViewModel() {

    var state = mutableStateOf(HomeUiState())
        private set

    private val searchQuery = MutableStateFlow("")

    init {
        observeEvidences()
        observePendingSyncCount()
    }

    fun onSearchChange(query: String) {
        state.value = state.value.copy(searchQuery = query)
        searchQuery.value = query
    }

    fun retrySync() {
        if (state.value.isSyncing) return

        viewModelScope.launch {
            state.value = state.value.copy(isSyncing = true, syncMessage = null)
            evidenceUseCases.syncPendingEvidencesUseCase()
                .onSuccess { syncedCount ->
                    state.value = state.value.copy(
                        isSyncing = false,
                        syncMessage = if (syncedCount > 0) {
                            "$syncedCount evidencia(s) sincronizada(s)."
                        } else {
                            "No hay evidencias pendientes por sincronizar."
                        },
                    )
                }
                .onFailure { throwable ->
                    state.value = state.value.copy(
                        isSyncing = false,
                        syncMessage = throwable.message
                            ?: "No fue posible sincronizar las evidencias pendientes.",
                    )
                }
        }
    }

    fun logout() {
        if (state.value.isLoggingOut) return

        viewModelScope.launch {
            state.value = state.value.copy(isLoggingOut = true)
            authUseCases.logoutUseCase()
            state.value = state.value.copy(
                isLoggingOut = false,
                logoutCompleted = true,
            )
        }
    }

    fun consumeLogoutCompleted() {
        state.value = state.value.copy(logoutCompleted = false)
    }

    fun consumeSyncMessage() {
        state.value = state.value.copy(syncMessage = null)
    }

    @OptIn(FlowPreview::class)
    private fun observeEvidences() {
        viewModelScope.launch {
            searchQuery
                .debounce(250)
                .distinctUntilChanged()
                .flatMapLatest { query ->
                    evidenceUseCases.getEvidencesUseCase(query)
                }
                .catch {
                    state.value = state.value.copy(isLoading = false)
                }
                .collect { evidences ->
                    state.value = state.value.copy(
                        isLoading = false,
                        evidences = evidences.map { evidence ->
                            EvidenceListItemUi(
                                id = evidence.id,
                                title = evidence.title,
                                description = evidence.description,
                                subtitle = buildSubtitle(evidence.timestamp, evidence.isSynced),
                                photoUri = evidence.photoUri,
                                isSynced = evidence.isSynced,
                            )
                        },
                    )
                }
        }
    }

    private fun observePendingSyncCount() {
        viewModelScope.launch {
            evidenceUseCases.getPendingSyncCountUseCase()
                .catch { state.value = state.value.copy(pendingSyncCount = 0) }
                .collect { count ->
                    state.value = state.value.copy(pendingSyncCount = count)
                }
        }
    }

    private fun buildSubtitle(timestamp: Long, isSynced: Boolean): String {
        val formatter = SimpleDateFormat("dd/MM/yyyy hh:mm a", Locale.getDefault())
        val syncLabel = if (isSynced) "Sincronizada" else "Pendiente de sync"
        return "$syncLabel • ${formatter.format(Date(timestamp))}"
    }
}
