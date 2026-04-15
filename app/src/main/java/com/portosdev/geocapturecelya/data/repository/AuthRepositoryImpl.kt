package com.portosdev.geocapturecelya.data.repository

import com.portosdev.geocapturecelya.core.Resource
import com.portosdev.geocapturecelya.core.session.AppSessionManager
import com.portosdev.geocapturecelya.data.remote.api.GeoCaptureApi
import com.portosdev.geocapturecelya.data.remote.dto.GoogleLoginRequestDto
import com.portosdev.geocapturecelya.data.remote.dto.LoginRequestDto
import com.portosdev.geocapturecelya.data.remote.dto.RegisterRequestDto
import com.portosdev.geocapturecelya.data.remote.dto.toDomain
import com.portosdev.geocapturecelya.domain.model.AuthSession
import com.portosdev.geocapturecelya.domain.repository.AuthRepository
import java.io.IOException
import javax.inject.Inject
import retrofit2.HttpException

class AuthRepositoryImpl @Inject constructor(
    private val geoCaptureApi: GeoCaptureApi,
    private val appSessionManager: AppSessionManager,
) : AuthRepository {

    override suspend fun loginWithEmail(
        email: String,
        password: String,
    ): Resource<AuthSession> {
        return safeApiCall {
            geoCaptureApi.loginWithEmail(
                LoginRequestDto(
                    email = email,
                    password = password,
                ),
            ).toDomain()
        }
    }

    override suspend fun registerWithEmail(
        name: String,
        email: String,
        password: String,
    ): Resource<AuthSession> {
        return safeApiCall {
            geoCaptureApi.registerWithEmail(
                RegisterRequestDto(
                    name = name,
                    email = email,
                    password = password,
                ),
            )

            geoCaptureApi.loginWithEmail(
                LoginRequestDto(
                    email = email,
                    password = password,
                ),
            ).toDomain()
        }
    }

    override suspend fun loginWithGoogle(
        idToken: String,
    ): Resource<AuthSession> {
        return safeApiCall {
            geoCaptureApi.loginWithGoogle(
                GoogleLoginRequestDto(idToken = idToken),
            ).toDomain()
        }
    }

    override suspend fun hasActiveSession(): Boolean {
        return appSessionManager.hasActiveSession()
    }

    override suspend fun logout() {
        appSessionManager.clearSession()
    }

    private suspend fun safeApiCall(
        block: suspend () -> AuthSession,
    ): Resource<AuthSession> {
        return try {
            val session = block()
            appSessionManager.saveSession(session)
            Resource.Success(session)
        } catch (exception: HttpException) {
            Resource.Error(exception.message ?: "No se pudo completar la autenticación.")
        } catch (_: IOException) {
            Resource.Error("No hay conexión con el servidor.")
        } catch (exception: Exception) {
            Resource.Error(exception.message ?: "Ocurrió un error inesperado.")
        }
    }
}