package com.portosdev.geocapturecelya.data.remote.api

import com.portosdev.geocapturecelya.data.remote.dto.AuthResponseDto
import com.portosdev.geocapturecelya.data.remote.dto.CreateEvidenceRequestDto
import com.portosdev.geocapturecelya.data.remote.dto.CreateEvidenceResponseDto
import com.portosdev.geocapturecelya.data.remote.dto.GoogleLoginRequestDto
import com.portosdev.geocapturecelya.data.remote.dto.LoginRequestDto
import com.portosdev.geocapturecelya.data.remote.dto.RegisterRequestDto
import com.portosdev.geocapturecelya.data.remote.dto.RegisterResponseDto
import com.portosdev.geocapturecelya.data.remote.dto.UploadImageResponseDto
import okhttp3.MultipartBody
import retrofit2.http.Body
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

interface GeoCaptureApi {

    @POST("api/auth/login")
    suspend fun loginWithEmail(
        @Body request: LoginRequestDto,
    ): AuthResponseDto

    @POST("api/auth/register")
    suspend fun registerWithEmail(
        @Body request: RegisterRequestDto,
    ): RegisterResponseDto

    @POST("api/auth/google")
    suspend fun loginWithGoogle(
        @Body request: GoogleLoginRequestDto,
    ): AuthResponseDto

    @Multipart
    @POST("api/evidences/upload")
    suspend fun uploadEvidenceImage(
        @Part image: MultipartBody.Part,
    ): UploadImageResponseDto

    @POST("api/evidences")
    suspend fun createEvidence(
        @Body request: CreateEvidenceRequestDto,
    ): CreateEvidenceResponseDto
}