package com.portosdev.geocapturecelya.domain.repository

import com.portosdev.geocapturecelya.core.Resource
import com.portosdev.geocapturecelya.domain.model.AuthSession

interface AuthRepository {

    suspend fun loginWithEmail(
        email: String,
        password: String,
    ): Resource<AuthSession>

    suspend fun registerWithEmail(
        name: String,
        email: String,
        password: String,
    ): Resource<AuthSession>

    suspend fun loginWithGoogle(
        idToken: String,
    ): Resource<AuthSession>

    suspend fun hasActiveSession(): Boolean

    suspend fun logout()
}
