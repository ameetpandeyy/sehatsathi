package com.ameetpandey.sehatsaathi.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.os.Build
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import kotlin.coroutines.resume

sealed class DeviceLocationResult {
    data class Success(
        val latitude: Double,
        val longitude: Double,
        val city: String?,
        val state: String?
    ) : DeviceLocationResult()

    data object PermissionDenied : DeviceLocationResult()
    data object LocationUnavailable : DeviceLocationResult()
}

interface DeviceLocationProvider {
    fun hasLocationPermission(): Boolean
    suspend fun detectCurrentCityAndCoordinates(): DeviceLocationResult
}

/**
 * Play Services FusedLocationProviderClient integration using coarse balanced-power location
 * (Play Policy compliant — never requests background location) plus Android Geocoder to detect
 * the user's current city in India.
 */
class PlayServicesLocationProvider(
    context: Context
) : DeviceLocationProvider {

    private val appContext = context.applicationContext
    private val fusedClient = LocationServices.getFusedLocationProviderClient(appContext)

    override fun hasLocationPermission(): Boolean {
        val coarseGranted = ContextCompat.checkSelfPermission(
            appContext,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val fineGranted = ContextCompat.checkSelfPermission(
            appContext,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return coarseGranted || fineGranted
    }

    @SuppressLint("MissingPermission")
    override suspend fun detectCurrentCityAndCoordinates(): DeviceLocationResult {
        if (!hasLocationPermission()) {
            return DeviceLocationResult.PermissionDenied
        }

        val location = fetchCurrentLocation() ?: fetchLastLocation()
            ?: return DeviceLocationResult.LocationUnavailable

        val (city, state) = reverseGeocodeCityAndState(location.latitude, location.longitude)
        return DeviceLocationResult.Success(
            latitude = location.latitude,
            longitude = location.longitude,
            city = city,
            state = state
        )
    }

    @SuppressLint("MissingPermission")
    private suspend fun fetchCurrentLocation(): Location? = withTimeoutOrNull(8_000L) {
        suspendCancellableCoroutine { continuation ->
            val tokenSource = CancellationTokenSource()
            continuation.invokeOnCancellation { tokenSource.cancel() }
            try {
                fusedClient
                    .getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, tokenSource.token)
                    .addOnSuccessListener { loc ->
                        if (continuation.isActive) continuation.resume(loc)
                    }
                    .addOnFailureListener {
                        if (continuation.isActive) continuation.resume(null)
                    }
                    .addOnCanceledListener {
                        if (continuation.isActive) continuation.resume(null)
                    }
            } catch (_: SecurityException) {
                if (continuation.isActive) continuation.resume(null)
            } catch (_: Exception) {
                if (continuation.isActive) continuation.resume(null)
            }
        }
    }

    @SuppressLint("MissingPermission")
    private suspend fun fetchLastLocation(): Location? = withTimeoutOrNull(4_000L) {
        suspendCancellableCoroutine { continuation ->
            try {
                fusedClient.lastLocation
                    .addOnSuccessListener { loc ->
                        if (continuation.isActive) continuation.resume(loc)
                    }
                    .addOnFailureListener {
                        if (continuation.isActive) continuation.resume(null)
                    }
                    .addOnCanceledListener {
                        if (continuation.isActive) continuation.resume(null)
                    }
            } catch (_: SecurityException) {
                if (continuation.isActive) continuation.resume(null)
            } catch (_: Exception) {
                if (continuation.isActive) continuation.resume(null)
            }
        }
    }

    private suspend fun reverseGeocodeCityAndState(
        latitude: Double,
        longitude: Double
    ): Pair<String?, String?> = withContext(Dispatchers.IO) {
        if (!Geocoder.isPresent()) return@withContext null to null
        val geocoder = Geocoder(appContext, Locale("en", "IN"))
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                withTimeoutOrNull(4_000L) {
                    suspendCancellableCoroutine { continuation ->
                        try {
                            geocoder.getFromLocation(latitude, longitude, 1) { addresses ->
                                val address = addresses.firstOrNull()
                                val city = address?.locality
                                    ?: address?.subAdminArea
                                    ?: address?.adminArea
                                val state = address?.adminArea
                                if (continuation.isActive) {
                                    continuation.resume(city to state)
                                }
                            }
                        } catch (_: Exception) {
                            if (continuation.isActive) continuation.resume(null to null)
                        }
                    }
                } ?: (null to null)
            } else {
                @Suppress("DEPRECATION")
                val address = geocoder.getFromLocation(latitude, longitude, 1)?.firstOrNull()
                val city = address?.locality ?: address?.subAdminArea ?: address?.adminArea
                city to address?.adminArea
            }
        } catch (_: Exception) {
            null to null
        }
    }
}

class NoOpDeviceLocationProvider : DeviceLocationProvider {
    override fun hasLocationPermission(): Boolean = false
    override suspend fun detectCurrentCityAndCoordinates(): DeviceLocationResult =
        DeviceLocationResult.PermissionDenied
}
