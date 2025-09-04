package com.example.rmas.model.service

import android.annotation.SuppressLint
import android.location.Location
import android.util.Log
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.Priority
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class LocationRepository(
    private val fusedLocationClient: FusedLocationProviderClient //za pracenje lokacije uredjaja
) {

    private val _location = MutableStateFlow<Location?>(null)
    val location: StateFlow<Location?> = _location

    private val locationRequest = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 10000)
        .setMinUpdateIntervalMillis(5000)
        .build()
/*
    @SuppressLint("MissingPermission")
    fun startLocationUpdates(locationCallback: LocationCallback) {
        try {
            fusedLocationClient.requestLocationUpdates(locationRequest, locationCallback, null)
        } catch (securityException: SecurityException) {
            Log.e("LocationRepository", "Izgubljena dozvola za lokaciju. Nije moguće tražiti ažuriranja.", securityException)
        }
    }*/
    fun startLocationUpdates(locationCallback: LocationCallback): Result<Unit> {
        return try {
            fusedLocationClient.requestLocationUpdates(locationRequest, locationCallback, null)
            Result.success(Unit)
        } catch (e: SecurityException) {
            Log.e("LocationRepository", "Izgubljena dozvola za lokaciju.", e)
            Result.failure(e)
        }
}

    fun stopLocationUpdates(locationCallback: LocationCallback) {
        fusedLocationClient.removeLocationUpdates(locationCallback)
    }

    fun updateLocation(location: Location) {
        _location.value = location
    }
}