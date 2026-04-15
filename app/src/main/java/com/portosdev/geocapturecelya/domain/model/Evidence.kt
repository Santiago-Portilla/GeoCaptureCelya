package com.portosdev.geocapturecelya.domain.model

/**
 * Modelo de dominio para una evidencia capturada en sitio.
 */
data class Evidence(
    val id: String,
    val userId: String,
    val title: String,
    val description: String,
    val photoUri: String,
    val latitude: Double,
    val longitude: Double,
    val timestamp: Long,
    val isSynced: Boolean,
    val distanceToBaseMeters: Int,
)
