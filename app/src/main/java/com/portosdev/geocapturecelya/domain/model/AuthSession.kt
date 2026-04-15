package com.portosdev.geocapturecelya.domain.model

data class AuthSession(
    val token: String,
    val user: User,
)
