package com.portosdev.geocapturecelya.domain.use_cases.location

import com.portosdev.geocapturecelya.domain.model.LocationPoint
import com.portosdev.geocapturecelya.domain.repository.LocationTrackerRepository
import javax.inject.Inject

/**
 * Guarda la ubicación base elegida por el usuario para la sesión actual.
 */
class SaveBaseLocationUseCase @Inject constructor(
    private val repository: LocationTrackerRepository,
) {
    operator fun invoke(locationPoint: LocationPoint) {
        repository.saveBaseLocation(locationPoint)
    }
}
