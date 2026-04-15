package com.portosdev.geocapturecelya.data.remote.dto

import com.google.gson.annotations.SerializedName
import com.portosdev.geocapturecelya.domain.model.AuthSession
import com.portosdev.geocapturecelya.domain.model.User

data class LoginRequestDto(
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String,
)

data class RegisterRequestDto(
    @SerializedName("name") val name: String,
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String,
)

data class GoogleLoginRequestDto(
    @SerializedName("idToken") val idToken: String,
)

data class AuthResponseDto(
    @SerializedName("ok") val ok: Boolean,
    @SerializedName("data") val data: AuthPayloadDto,
)

data class AuthPayloadDto(
    @SerializedName("user") val user: AuthUserDto,
    @SerializedName("token") val token: String,
)

data class AuthUserDto(
    @SerializedName("id") val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("email") val email: String,
    @SerializedName("provider") val provider: String? = null,
)

data class RegisterResponseDto(
    @SerializedName("ok") val ok: Boolean,
    @SerializedName("data") val data: RegisterUserDto,
)

data class RegisterUserDto(
    @SerializedName("id") val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("email") val email: String,
)

fun AuthResponseDto.toDomain(): AuthSession {
    return AuthSession(
        token = data.token,
        user = User(
            id = data.user.id,
            name = data.user.name,
            email = data.user.email,
            provider = data.user.provider ?: "local",
        ),
    )
}