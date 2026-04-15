package com.portosdev.geocapturecelya.domain.repository

import com.portosdev.geocapturecelya.domain.model.LocationPoint

/**
 * Contrato de ubicación para dominio.
 *
 * Expone la ubicación actual del usuario y la ubicación base configurada para validar
 * la regla de negocio del radio permitido.
 */
interface LocationTrackerRepository {
    suspend fun getCurrentLocation(): LocationPoint?

    fun saveBaseLocation(locationPoint: LocationPoint)

    fun getBaseLocation(): LocationPoint?
}
