package com.portosdev.geocapturecelya.domain.use_cases.auth

data class AuthUseCases(
    val loginWithEmailUseCase: LoginWithEmailUseCase,
    val registerWithEmailUseCase: RegisterWithEmailUseCase,
    val loginWithGoogleUseCase: LoginWithGoogleUseCase,
    val checkActiveSessionUseCase: CheckActiveSessionUseCase,
    val logoutUseCase: LogoutUseCase,
)
