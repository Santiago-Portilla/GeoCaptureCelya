package com.portosdev.geocapturecelya.domain.use_cases.location

import com.portosdev.geocapturecelya.domain.model.LocationPoint
import com.portosdev.geocapturecelya.domain.repository.LocationTrackerRepository
import javax.inject.Inject

/**
 * Devuelve la ubicación base guardada para validar capturas.
 */
class GetBaseLocationUseCase @Inject constructor(
    private val repository: LocationTrackerRepository,
) {
    operator fun invoke(): LocationPoint? = repository.getBaseLocation()
}
