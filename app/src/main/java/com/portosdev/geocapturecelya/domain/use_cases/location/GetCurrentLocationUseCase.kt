package com.portosdev.geocapturecelya.domain.use_cases.location

import com.portosdev.geocapturecelya.domain.model.LocationPoint
import com.portosdev.geocapturecelya.domain.repository.LocationTrackerRepository
import javax.inject.Inject

/**
 * Obtiene la ubicación actual disponible del dispositivo.
 */
class GetCurrentLocationUseCase @Inject constructor(
    private val repository: LocationTrackerRepository,
) {
    suspend operator fun invoke(): LocationPoint? = repository.getCurrentLocation()
}
