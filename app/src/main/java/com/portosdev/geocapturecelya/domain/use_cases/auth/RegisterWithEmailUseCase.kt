package com.portosdev.geocapturecelya.domain.use_cases.auth

import com.portosdev.geocapturecelya.domain.repository.AuthRepository
import javax.inject.Inject

class RegisterWithEmailUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(
        name: String,
        email: String,
        password: String,
    ) = authRepository.registerWithEmail(name, email, password)
}
