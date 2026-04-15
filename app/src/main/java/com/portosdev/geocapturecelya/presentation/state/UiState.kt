package com.portosdev.geocapturecelya.presentation.state

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isLoginSuccessful: Boolean = false,
)

data class RegisterUiState(
    val fullName: String = "",
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isRegisterSuccessful: Boolean = false,
)

enum class SplashDestination {
    AUTH,
    MAIN,
}

data class SplashUiState(
    val isLoading: Boolean = true,
    val destination: SplashDestination? = null,
)

data class EvidenceListItemUi(
    val id: String,
    val title: String,
    val description: String,
    val subtitle: String,
    val photoUri: String,
    val isSynced: Boolean,
)

data class HomeUiState(
    val searchQuery: String = "",
    val isLoading: Boolean = true,
    val isSyncing: Boolean = false,
    val isLoggingOut: Boolean = false,
    val pendingSyncCount: Int = 0,
    val syncMessage: String? = null,
    val logoutCompleted: Boolean = false,
    val evidences: List<EvidenceListItemUi> = emptyList(),
)

data class SetupLocationUiState(
    val isLoading: Boolean = false,
    val hasPermission: Boolean = false,
    val currentLocationLabel: String = "Ubicación no obtenida todavía",
    val isBaseLocationSaved: Boolean = false,
    val errorMessage: String? = null,
)

data class CameraUiState(
    val isCheckingLocation: Boolean = false,
    val isInsideAllowedRadius: Boolean = false,
    val distanceToBaseMeters: Int? = null,
    val allowedRadiusMeters: Int = 100,
    val currentLocationLabel: String = "Ubicación actual no disponible",
    val baseLocationLabel: String = "Base no configurada",
    val currentLatitude: Double? = null,
    val currentLongitude: Double? = null,
    val errorMessage: String? = null,
    val isSavingPhoto: Boolean = false,
)

data class EvidenceMetadataUiState(
    val imagePath: String = "",
    val title: String = "",
    val description: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val distanceToBaseMeters: Int = 0,
    val isSaving: Boolean = false,
    val saveSuccess: Boolean = false,
    val errorMessage: String? = null,
)

data class EvidenceDetailUiState(
    val isLoading: Boolean = true,
    val evidence: EvidenceListItemUi? = null,
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val distanceToBaseMeters: Int = 0,
    val errorMessage: String? = null,
)
