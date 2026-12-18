package com.yeditepe.go.data

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Looper
import androidx.core.content.ContextCompat
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class DeviceLocationRepository(private val context: Context) : LocationRepository {
    private val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager

    override fun hasPermission(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED

    @SuppressLint("MissingPermission")
    override fun getLocationStream(): Flow<UserLocation> = callbackFlow {
        if (!hasPermission()) {
            close()
            return@callbackFlow
        }
        val listener = LocationListener { location: Location ->
            trySend(UserLocation(location.latitude, location.longitude))
        }
        val providers = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
            .filter { locationManager.isProviderEnabled(it) }
        providers.firstNotNullOfOrNull { locationManager.getLastKnownLocation(it) }
            ?.let { trySend(UserLocation(it.latitude, it.longitude)) }
        providers.forEach {
            locationManager.requestLocationUpdates(it, 2_000L, 3f, listener, Looper.getMainLooper())
        }
        awaitClose { locationManager.removeUpdates(listener) }
    }
}
