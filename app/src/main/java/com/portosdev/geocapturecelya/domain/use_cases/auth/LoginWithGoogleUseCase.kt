package com.portosdev.geocapturecelya.domain.use_cases.auth

import com.portosdev.geocapturecelya.domain.repository.AuthRepository
import javax.inject.Inject

class LoginWithGoogleUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(
        idToken: String,
    ) = authRepository.loginWithGoogle(idToken)
}
