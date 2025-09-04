package com.example.rmas.viewmodel

import android.app.Application
import android.content.Intent
import android.location.Location
import android.os.Build
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.rmas.model.service.LocationRepository
import com.example.rmas.model.service.LocationService
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class LocationViewModel(application: Application) : AndroidViewModel(application) {
    //fused za dobijanje lokacije
    private val fusedLocationClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(application)
    //repository za upravljanje lokacijskim podacima
    private val locationRepository = LocationRepository(fusedLocationClient)

    val location: StateFlow<Location?> = locationRepository.location


    private val _locationError = MutableStateFlow<String?>(null)
    val locationError: StateFlow<String?> = _locationError

    private val _isServiceRunning = mutableStateOf(true)
    val isServiceRunning: State<Boolean> = _isServiceRunning

    private val locationCallback = object : LocationCallback() {
        override fun onLocationResult(locationResult: LocationResult) {
            locationResult.lastLocation?.let { location ->
                viewModelScope.launch {
                    locationRepository.updateLocation(location)
                }
            } ?: run {
                viewModelScope.launch {
                    _locationError.emit("Failed to get location")
                }
            }
        }
    }

    init {
        startLocationUpdates()
    }

    fun startLocationUpdates() {
        locationRepository.startLocationUpdates(locationCallback)
    }

    fun stopLocationUpdates() {
        locationRepository.stopLocationUpdates(locationCallback)
    }
    fun toggleLocationService() {
        if (_isServiceRunning.value) {
            stopLocationService()
        } else {
            startLocationService()
        }
        _isServiceRunning.value = !_isServiceRunning.value
    }

    private fun startLocationService() {
        val context = getApplication<Application>()
        val serviceIntent = Intent(context, LocationService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(serviceIntent)
        } else {
            context.startService(serviceIntent)
        }
    }

    private fun stopLocationService() {
        val context = getApplication<Application>()
        context.stopService(Intent(context, LocationService::class.java))
    }

    override fun onCleared() {
        super.onCleared()
        stopLocationUpdates()
    }
}