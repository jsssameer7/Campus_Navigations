package com.example.data.location

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Looper
import com.example.data.local.FacilityEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.hypot

data class LiveLocationState(
    val isTracking: Boolean = false,
    val hasPermission: Boolean = false,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val accuracyMeters: Float? = null,
    val blueprintX: Float? = null,
    val blueprintY: Float? = null,
    val isOutsideCampus: Boolean = false,
    val distanceFromCampusMeters: Float? = null,
    val nearestFacilityId: String? = null,
    val statusMessage: String = "Tap Track Location to follow your movement on campus"
) {
    val isOnCampus: Boolean
        get() = latitude != null && longitude != null && !isOutsideCampus && blueprintX != null && blueprintY != null
}

class CampusLocationTracker(private val context: Context) {

    companion object {
        const val REVA_GOOGLE_MAPS_URL = "https://maps.app.goo.gl/BM7oom7fgDbh1Bkc9"

        // Verified REVA University campus bounds (Rukmini Knowledge Park, Yelahanka, Bengaluru)
        const val CAMPUS_CENTER_LAT = 13.1149
        const val CAMPUS_CENTER_LNG = 77.6366
        private const val CAMPUS_RADIUS_METERS = 650f

        // Calibrated Lat/Lng bounding box aligned to the REVA Campus Blueprint
        private const val NORTH_LAT = 13.1178
        private const val SOUTH_LAT = 13.1112
        private const val WEST_LNG = 77.6338
        private const val EAST_LNG = 77.6398
    }

    private val locationManager =
        context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager

    private val _state = MutableStateFlow(LiveLocationState())
    val state: StateFlow<LiveLocationState> = _state.asStateFlow()

    private var cachedFacilities: List<FacilityEntity> = emptyList()

    private val listener = object : LocationListener {
        override fun onLocationChanged(location: Location) {
            processLocation(location)
        }

        @Deprecated("Deprecated in Android API 29")
        override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {
        }

        override fun onProviderEnabled(provider: String) {
        }

        override fun onProviderDisabled(provider: String) {
        }
    }

    fun updateFacilitiesReference(facilities: List<FacilityEntity>) {
        cachedFacilities = facilities
        val current = _state.value
        if (current.isOnCampus && current.blueprintX != null && current.blueprintY != null) {
            val nearest = findNearestFacility(current.blueprintX, current.blueprintY, current.latitude, current.longitude)
            _state.value = current.copy(nearestFacilityId = nearest?.id)
        }
    }

    @SuppressLint("MissingPermission")
    fun startTracking(hasPermission: Boolean) {
        if (!hasPermission) {
            _state.value = _state.value.copy(
                hasPermission = false,
                isTracking = false,
                statusMessage = "Location permission is required to track your movement."
            )
            return
        }

        val lm = locationManager
        if (lm == null) {
            _state.value = _state.value.copy(
                hasPermission = true,
                isTracking = false,
                statusMessage = "Location service unavailable on this device."
            )
            return
        }

        _state.value = _state.value.copy(
            hasPermission = true,
            isTracking = true,
            statusMessage = "Acquiring live GPS fix..."
        )

        runCatching {
            val lastGps = lm.getLastKnownLocation(LocationManager.GPS_PROVIDER)
            val lastNet = lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
            val bestLast = listOfNotNull(lastGps, lastNet).maxByOrNull { it.time }
            if (bestLast != null) {
                processLocation(bestLast)
            }
        }

        var subscribed = false
        if (lm.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
            runCatching {
                lm.requestLocationUpdates(
                    LocationManager.GPS_PROVIDER,
                    2000L,
                    1.5f,
                    listener,
                    Looper.getMainLooper()
                )
                subscribed = true
            }
        }
        if (lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
            runCatching {
                lm.requestLocationUpdates(
                    LocationManager.NETWORK_PROVIDER,
                    3000L,
                    2.5f,
                    listener,
                    Looper.getMainLooper()
                )
                subscribed = true
            }
        }

        if (!subscribed) {
            _state.value = _state.value.copy(
                isTracking = false,
                statusMessage = "Turn on device GPS / Location services to track movement."
            )
        }
    }

    fun stopTracking() {
        runCatching {
            locationManager?.removeUpdates(listener)
        }
        _state.value = _state.value.copy(
            isTracking = false,
            statusMessage = "Live tracking paused"
        )
    }

    private fun processLocation(location: Location) {
        val lat = location.latitude
        val lng = location.longitude
        val results = FloatArray(1)
        Location.distanceBetween(lat, lng, CAMPUS_CENTER_LAT, CAMPUS_CENTER_LNG, results)
        val distToCampus = results[0]

        val outside = distToCampus > CAMPUS_RADIUS_METERS

        if (outside) {
            val km = distToCampus / 1000f
            _state.value = _state.value.copy(
                isTracking = true,
                hasPermission = true,
                latitude = lat,
                longitude = lng,
                accuracyMeters = if (location.hasAccuracy()) location.accuracy else null,
                blueprintX = null,
                blueprintY = null,
                isOutsideCampus = true,
                distanceFromCampusMeters = distToCampus,
                nearestFacilityId = null,
                statusMessage = "Outside REVA Campus (${"%.1f".format(km)} km away)"
            )
        } else {
            val normX = ((lng - WEST_LNG) / (EAST_LNG - WEST_LNG)).toFloat()
            val normY = ((NORTH_LAT - lat) / (NORTH_LAT - SOUTH_LAT)).toFloat()
            val bx = (0.06f + normX * 0.84f).coerceIn(0.06f, 0.90f)
            val by = (0.08f + normY * 0.82f).coerceIn(0.08f, 0.90f)
            val nearest = findNearestFacility(bx, by, lat, lng)
            _state.value = _state.value.copy(
                isTracking = true,
                hasPermission = true,
                latitude = lat,
                longitude = lng,
                accuracyMeters = if (location.hasAccuracy()) location.accuracy else null,
                blueprintX = bx,
                blueprintY = by,
                isOutsideCampus = false,
                distanceFromCampusMeters = distToCampus,
                nearestFacilityId = nearest?.id,
                statusMessage = nearest?.let { "On campus near ${it.name}" } ?: "Live tracking active on REVA Campus"
            )
        }
    }

    private fun findNearestFacility(
        bx: Float,
        by: Float,
        lat: Double?,
        lng: Double?
    ): FacilityEntity? {
        if (cachedFacilities.isEmpty()) return null
        if (lat != null && lng != null) {
            val gpsCandidates = cachedFacilities.filter { it.hasGpsCoordinates }
            if (gpsCandidates.isNotEmpty()) {
                val res = FloatArray(1)
                val closestGps = gpsCandidates.minByOrNull { fac ->
                    Location.distanceBetween(lat, lng, fac.latitude!!, fac.longitude!!, res)
                    res[0]
                }
                if (closestGps != null) {
                    Location.distanceBetween(lat, lng, closestGps.latitude!!, closestGps.longitude!!, res)
                    if (res[0] < 90f) return closestGps
                }
            }
        }
        return cachedFacilities.minByOrNull { fac ->
            hypot(fac.mapX - bx, fac.mapY - by)
        }
    }
}
