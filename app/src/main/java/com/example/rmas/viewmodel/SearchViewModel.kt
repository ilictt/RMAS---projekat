package com.example.rmas.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rmas.model.data.KozmetickiSalon
import com.example.rmas.model.service.SalonRepository
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

class SearchViewModel(private val repository: SalonRepository) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val initialSearchRadius = 5000f
    private val _searchRadius = MutableStateFlow(initialSearchRadius)
    val searchRadius: StateFlow<Float> = _searchRadius.asStateFlow()

    private val _searchResults = MutableStateFlow<List<KozmetickiSalon>>(emptyList())
    val searchResults: StateFlow<List<KozmetickiSalon>> = _searchResults.asStateFlow()

    private var salonsWithinRadius: List<KozmetickiSalon> = emptyList()

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun updateSearchRadius(radius: Float) {
        _searchRadius.value = radius
    }

    fun performSearch(allSalons: List<KozmetickiSalon>) {
        viewModelScope.launch {
            val textFilteredSalons = allSalons.filter { salon ->
                salon.name.contains(_searchQuery.value, ignoreCase = true) ||
                        salon.address.contains(_searchQuery.value, ignoreCase = true) ||
                        salon.cosmeticBrands.any { it.lowercase().contains(_searchQuery.value.lowercase()) } ||
                        salon.workingHours.any { it.lowercase().contains(_searchQuery.value.lowercase()) }
            }
            val combinedResults = if (salonsWithinRadius.isNotEmpty()) {
                textFilteredSalons.filter { it in salonsWithinRadius }
            } else {
                textFilteredSalons
            }

            _searchResults.value = combinedResults
        }
    }

    fun performSearchWithRadius(allSalons: List<KozmetickiSalon>, userLocation: LatLng, radiusInMeters: Float) {
        viewModelScope.launch {
            val radiusInKm = radiusInMeters / 1000f

            salonsWithinRadius = allSalons.filter { salon ->
                val salonLatLng = LatLng(salon.location.latitude, salon.location.longitude)
                val distance = calculateDistance(userLocation, salonLatLng)
                val isInRadius = distance <= radiusInKm

                Log.d(
                    "SearchDebug",
                    "Salon: ${salon.name}, Udaljenost: $distance km, U radijusu: $isInRadius"
                )

                isInRadius
            }

            if (_searchQuery.value.isNotEmpty()) {
                performSearch(salonsWithinRadius)
            } else {
                _searchResults.value = salonsWithinRadius
            }
        }
    }

    fun calculateDistance(loc1: LatLng, loc2: LatLng): Double {
        val R = 6371.0 // Radius Zemlje u kilometrima

        val lat1 = loc1.latitude.toRadians()
        val lat2 = loc2.latitude.toRadians()
        val deltaLat = (loc2.latitude - loc1.latitude).toRadians()
        val deltaLon = (loc2.longitude - loc1.longitude).toRadians()

        val a = sin(deltaLat / 2).pow(2) +
                cos(lat1) * cos(lat2) *
                sin(deltaLon / 2).pow(2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))

        return R * c // Udaljenost u kilometrima
    }

    private fun Double.toRadians(): Double = this * PI / 180
}