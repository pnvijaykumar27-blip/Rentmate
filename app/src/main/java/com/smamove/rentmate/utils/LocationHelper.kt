package com.smamove.rentmate.utils

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.util.Log
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.coroutines.resume

data class UserLocation(
    val latitude: Double,
    val longitude: Double,
    val city: String,
    val area: String,
    val address: String
)

data class PredefinedLocation(
    val locality: String,
    val city: String,
    val state: String = "Tamil Nadu",
    val postalCode: String = "",
    val displayName: String = "$locality, $city"
)

object LocationHelper {
    private const val TAG = "LocationHelper"

    val CHENNAI_PREDEFINED_LOCATIONS = listOf(
        PredefinedLocation("Poonamallee", "Chennai", "Tamil Nadu", "600056"),
        PredefinedLocation("T. Nagar", "Chennai", "Tamil Nadu", "600017"),
        PredefinedLocation("Anna Nagar", "Chennai", "Tamil Nadu", "600040"),
        PredefinedLocation("West Tambaram", "Chennai", "Tamil Nadu", "600045"),
        PredefinedLocation("Tambaram", "Chennai", "Tamil Nadu", "600045")
    )

    val OTHER_PREDEFINED_LOCATIONS = listOf(
        PredefinedLocation("Baner", "Pune", "Maharashtra", "411045"),
        PredefinedLocation("Wakad", "Pune", "Maharashtra", "411057"),
        PredefinedLocation("Aundh", "Pune", "Maharashtra", "411007"),
        PredefinedLocation("Kothrud", "Pune", "Maharashtra", "411038")
    )

    val ALL_PREDEFINED_LOCATIONS = CHENNAI_PREDEFINED_LOCATIONS + OTHER_PREDEFINED_LOCATIONS

    val CHENNAI_LOCATION_NAMES = listOf(
        "Poonamallee",
        "T. Nagar",
        "Anna Nagar",
        "West Tambaram",
        "Tambaram"
    )

    fun filterLocations(query: String): List<PredefinedLocation> {
        val q = query.trim().lowercase(Locale.getDefault())
        if (q.isBlank()) return ALL_PREDEFINED_LOCATIONS
        return ALL_PREDEFINED_LOCATIONS.filter {
            it.locality.lowercase(Locale.getDefault()).contains(q) ||
            it.city.lowercase(Locale.getDefault()).contains(q) ||
            it.displayName.lowercase(Locale.getDefault()).contains(q)
        }
    }

    fun filterChennaiLocations(query: String): List<String> {
        val q = query.trim().lowercase(Locale.getDefault())
        if (q.isBlank()) return CHENNAI_LOCATION_NAMES
        return CHENNAI_LOCATION_NAMES.filter {
            it.lowercase(Locale.getDefault()).contains(q)
        }
    }

    fun hasLocationPermission(context: Context): Boolean {
        val fineGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val coarseGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        return fineGranted || coarseGranted
    }

    fun isGpsEnabled(context: Context): Boolean {
        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            ?: return false
        return locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
                locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
    }

    @SuppressLint("MissingPermission")
    suspend fun getCurrentLocation(context: Context): Result<UserLocation> {
        if (!hasLocationPermission(context)) {
            return Result.failure(SecurityException("Location permission not granted. Please allow location access."))
        }

        if (!isGpsEnabled(context)) {
            return Result.failure(IllegalStateException("GPS / Location services are disabled. Please enable location on your device."))
        }

        return withContext(Dispatchers.IO) {
            try {
                val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
                val cancellationTokenSource = CancellationTokenSource()

                // Request fresh high accuracy location
                val rawLocation: Location? = suspendCancellableCoroutine { continuation ->
                    fusedLocationClient.getCurrentLocation(
                        Priority.PRIORITY_HIGH_ACCURACY,
                        cancellationTokenSource.token
                    ).addOnSuccessListener { location: Location? ->
                        if (location != null) {
                            if (continuation.isActive) continuation.resume(location)
                        } else {
                            // Try fallback to lastLocation
                            fusedLocationClient.lastLocation.addOnSuccessListener { lastLoc: Location? ->
                                if (continuation.isActive) continuation.resume(lastLoc)
                            }.addOnFailureListener {
                                if (continuation.isActive) continuation.resume(null)
                            }
                        }
                    }.addOnFailureListener {
                        // Fallback to lastLocation on failure
                        fusedLocationClient.lastLocation.addOnSuccessListener { lastLoc: Location? ->
                            if (continuation.isActive) continuation.resume(lastLoc)
                        }.addOnFailureListener {
                            if (continuation.isActive) continuation.resume(null)
                        }
                    }

                    continuation.invokeOnCancellation {
                        cancellationTokenSource.cancel()
                    }
                }

                if (rawLocation == null) {
                    return@withContext Result.failure(Exception("Unable to determine current coordinates. Please ensure you have a clear GPS signal."))
                }

                val lat = rawLocation.latitude
                val lng = rawLocation.longitude

                // Reverse geocode to address
                val geocoded = reverseGeocode(context, lat, lng)
                Result.success(
                    UserLocation(
                        latitude = lat,
                        longitude = lng,
                        city = geocoded.first,
                        area = geocoded.second,
                        address = geocoded.third
                    )
                )
            } catch (e: Exception) {
                Log.e(TAG, "getCurrentLocation failed", e)
                Result.failure(e)
            }
        }
    }

    private suspend fun reverseGeocode(
        context: Context,
        lat: Double,
        lng: Double
    ): Triple<String, String, String> {
        return withContext(Dispatchers.IO) {
            try {
                if (!Geocoder.isPresent()) {
                    return@withContext Triple("", "", String.format(Locale.US, "%.5f, %.5f", lat, lng))
                }

                val geocoder = Geocoder(context, Locale.getDefault())

                val addresses: List<Address>? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    suspendCancellableCoroutine { continuation ->
                        geocoder.getFromLocation(lat, lng, 1, object : Geocoder.GeocodeListener {
                            override fun onGeocode(results: MutableList<Address>) {
                                if (continuation.isActive) continuation.resume(results)
                            }

                            override fun onError(errorMessage: String?) {
                                Log.w(TAG, "GeocodeListener error: $errorMessage")
                                if (continuation.isActive) continuation.resume(emptyList())
                            }
                        })
                    }
                } else {
                    @Suppress("DEPRECATION")
                    geocoder.getFromLocation(lat, lng, 1)
                }

                val first = addresses?.firstOrNull()
                if (first != null) {
                    val city = first.locality
                        ?: first.subAdminArea
                        ?: first.adminArea
                        ?: ""

                    val area = first.subLocality
                        ?: first.thoroughfare
                        ?: first.featureName
                        ?: ""

                    val addressLines = (0..first.maxAddressLineIndex).mapNotNull { first.getAddressLine(it) }
                    val fullAddress = if (addressLines.isNotEmpty()) {
                        addressLines.joinToString(", ")
                    } else {
                        listOf(area, city).filter { it.isNotBlank() }.joinToString(", ")
                    }

                    Triple(city, area, fullAddress)
                } else {
                    Triple("", "", String.format(Locale.US, "%.5f, %.5f", lat, lng))
                }
            } catch (e: Exception) {
                Log.w(TAG, "reverseGeocode exception: ${e.message}")
                Triple("", "", String.format(Locale.US, "%.5f, %.5f", lat, lng))
            }
        }
    }
}
