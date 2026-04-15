package com.portosdev.geocapturecelya.data.repository

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import com.google.android.gms.location.CurrentLocationRequest
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.portosdev.geocapturecelya.domain.model.LocationPoint
import com.portosdev.geocapturecelya.domain.repository.LocationTrackerRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

/**
 * Implementación concreta del repositorio de ubicación.
 *
 * - Obtiene la ubicación actual desde FusedLocationProviderClient.
 * - Conserva en memoria la ubicación base durante la sesión actual.
 */
@Singleton
class LocationTrackerImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val fusedLocationProviderClient: FusedLocationProviderClient,
) : LocationTrackerRepository {

    private var baseLocation: LocationPoint? = null

    override suspend fun getCurrentLocation(): LocationPoint? {
        if (!hasLocationPermission()) return null

        return getCurrentLocationInternal() ?: getLastKnownLocationInternal()
    }

    override fun saveBaseLocation(locationPoint: LocationPoint) {
        baseLocation = locationPoint
    }

    override fun getBaseLocation(): LocationPoint? = baseLocation

    private fun hasLocationPermission(): Boolean {
        val fineLocationGranted = context.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED
        val coarseLocationGranted = context.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED
        return fineLocationGranted || coarseLocationGranted
    }

    @SuppressLint("MissingPermission")
    private suspend fun getCurrentLocationInternal(): LocationPoint? =
        suspendCancellableCoroutine { continuation ->
            val cancellationTokenSource = CancellationTokenSource()
            continuation.invokeOnCancellation {
                cancellationTokenSource.cancel()
            }

            val request = CurrentLocationRequest.Builder()
                .setPriority(Priority.PRIORITY_HIGH_ACCURACY)
                .setMaxUpdateAgeMillis(5_000L)
                .build()

            fusedLocationProviderClient
                .getCurrentLocation(request, cancellationTokenSource.token)
                .addOnSuccessListener { location ->
                    continuation.resume(location?.toDomain())
                }
                .addOnFailureListener {
                    continuation.resume(null)
                }
                .addOnCanceledListener {
                    continuation.resume(null)
                }
        }

    @SuppressLint("MissingPermission")
    private suspend fun getLastKnownLocationInternal(): LocationPoint? =
        suspendCancellableCoroutine { continuation ->
            fusedLocationProviderClient.lastLocation
                .addOnSuccessListener { location ->
                    continuation.resume(location?.toDomain())
                }
                .addOnFailureListener {
                    continuation.resume(null)
                }
                .addOnCanceledListener {
                    continuation.resume(null)
                }
        }

    private fun android.location.Location.toDomain(): LocationPoint =
        LocationPoint(
            latitude = latitude,
            longitude = longitude,
        )
}
