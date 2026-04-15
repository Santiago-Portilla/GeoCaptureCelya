package com.portosdev.geocapturecelya.domain.use_cases.location

import android.location.Location
import com.portosdev.geocapturecelya.domain.model.LocationPoint
import javax.inject.Inject
import kotlin.math.roundToInt

/**
 * Regla de negocio para validar si la ubicación actual está dentro del radio permitido.
 */
class ValidateLocationRadiusUseCase @Inject constructor() {

    operator fun invoke(
        baseLocation: LocationPoint,
        currentLocation: LocationPoint,
        allowedRadiusMeters: Float = DEFAULT_ALLOWED_RADIUS_METERS,
    ): LocationValidationResult {
        val results = FloatArray(1)
        Location.distanceBetween(
            baseLocation.latitude,
            baseLocation.longitude,
            currentLocation.latitude,
            currentLocation.longitude,
            results,
        )

        val distanceMeters = results.firstOrNull() ?: Float.MAX_VALUE
        return LocationValidationResult(
            isInsideAllowedRadius = distanceMeters <= allowedRadiusMeters,
            distanceMeters = distanceMeters.roundToInt(),
            allowedRadiusMeters = allowedRadiusMeters.roundToInt(),
        )
    }

    companion object {
        const val DEFAULT_ALLOWED_RADIUS_METERS: Float = 100f
    }
}

data class LocationValidationResult(
    val isInsideAllowedRadius: Boolean,
    val distanceMeters: Int,
    val allowedRadiusMeters: Int,
)
