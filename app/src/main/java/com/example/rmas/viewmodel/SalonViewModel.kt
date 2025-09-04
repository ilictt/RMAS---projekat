package com.example.rmas.viewmodel

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rmas.model.data.BeautyService
import com.example.rmas.model.data.KozmetickiSalon
import com.example.rmas.model.service.SalonRepository
import com.google.android.gms.maps.model.LatLng
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.GeoPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

@RequiresApi(Build.VERSION_CODES.O)
class SalonViewModel(private val repository: SalonRepository) : ViewModel() {
    private val _salons = MutableStateFlow<List<KozmetickiSalon>>(emptyList())
    val salons: StateFlow<List<KozmetickiSalon>> = _salons

    private val _selectedServices = MutableStateFlow<List<BeautyService>>(emptyList())
    val selectedServices: StateFlow<List<BeautyService>> = _selectedServices

    private val _selectedServiceIds = MutableStateFlow<List<String>>(emptyList())
    val selectedServiceIds: StateFlow<List<String>> = _selectedServiceIds

    private val _allservices = MutableStateFlow<List<BeautyService>>(emptyList())
    val allservices: StateFlow<List<BeautyService>> = _allservices

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private var lastLoadedSalon: KozmetickiSalon? = null

    var name by mutableStateOf("")
    var address by mutableStateOf("")
    var phoneNumber by mutableStateOf("")
    var cosmeticBrands by mutableStateOf("")
    var payMethods by mutableStateOf("")
    var workingHours by mutableStateOf("")
    var servicesId by mutableStateOf("")

    var serviceName by mutableStateOf("")
    var servicePrice by mutableStateOf("")

    private val _currentLocation = MutableStateFlow<LatLng?>(null)
    val currentLocation: StateFlow<LatLng?> = _currentLocation

    private val _addSalonSuccess = MutableStateFlow(false)
    val addSalonSuccess: StateFlow<Boolean> = _addSalonSuccess.asStateFlow()

    fun resetAddSalonSuccess() {
        _addSalonSuccess.value = false
    }

    fun setCurrentLocation(location: LatLng) {
        _currentLocation.value = location
    }

    init {
        loadSalons()
        loadServices()
    }

    fun toggleServiceSelection(service: BeautyService) {
        _selectedServices.value = if (service in _selectedServices.value) {
            _selectedServices.value - service
        } else {
            _selectedServices.value + service
        }
        updateSelectedServiceIds()
    }

    private fun updateSelectedServiceIds() {
        viewModelScope.launch {
            val ids = _selectedServices.value.mapNotNull { service ->
                repository.getBeautyServiceId(service.name, service.price).getOrNull()
            }
            _selectedServiceIds.value = ids
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun loadSalons() {
        viewModelScope.launch {
            try {
                val result = repository.getSalons()
                _salons.value = result
            } catch (e: Exception) {
                Log.e("SalonViewModel", "Greška pri učitavanju salona", e)
                _error.value = "Neuspešno učitavanje salona: ${e.message}"
            }
        }
    }

    fun fetchServicesForSalon(serviceIds: List<String>, onResult: (List<BeautyService>) -> Unit) {
        viewModelScope.launch {
            Log.d("SalonViewModel", "Preuzimanje tretmana za ID-eve: $serviceIds")
            if (serviceIds.isEmpty()) {
                Log.d("SalonViewModel", "Lista ID-eva tretmana je prazna")
                onResult(emptyList())
                return@launch
            }

            val services = repository.getBeautyServicesByIds(serviceIds)
            Log.d("SalonViewModel", "Preuzeti tretmani: ${services.size}")
            onResult(services)
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun addSalon(userEmail: String) {
        viewModelScope.launch {
            val userId = fetchUserDataByEmail(userEmail)
            val newSalon = KozmetickiSalon(
                name = name,
                location = GeoPoint(_currentLocation.value?.latitude ?: 0.0, _currentLocation.value?.longitude ?: 0.0),
                address = address,
                phoneNumber = phoneNumber,
                cosmeticBrands = cosmeticBrands.split(",").map { it.trim() },
                workingHours = workingHours.split(",").map { it.trim() },
                services = _selectedServiceIds.value,
                addedByUser = userId
            )
            repository.addSalon(newSalon).onSuccess {
                setUserPoints(userId!!)
                loadSalons()
                _addSalonSuccess.value = true
                clearAddSalonForm()
            }.onFailure { e ->
                Log.e("SalonViewModel", "Greška pri dodavanju salona", e)
                _error.value = "Neuspešno dodavanje salona: ${e.message}"
            }
        }
    }

    fun clearAddSalonForm() {
        name = ""
        address = ""
        phoneNumber = ""
        cosmeticBrands = ""
        payMethods = ""
        workingHours = ""
        _currentLocation.value = null
    }

    private fun loadServices() {
        viewModelScope.launch {
            repository.getBeautyServices().onSuccess { servicesList ->
                _allservices.value = servicesList
            }.onFailure { e ->
                Log.e("SalonViewModel", "Greška pri učitavanju tretmana", e)
                _error.value = "Neuspešno učitavanje tretmana: ${e.message}"
            }
        }
    }

    fun addService() {
        viewModelScope.launch {
            val newService = BeautyService(
                serviceName,
                servicePrice.toDouble()
            )
            repository.addBeautyService(newService).onSuccess {
                loadServices()
                clearServiceForm()
            }.onFailure { e ->
                Log.e("SalonViewModel", "Greška pri dodavanju tretmana", e)
                _error.value = "Neuspešno dodavanje tretmana: ${e.message}"
            }
        }
    }

    private fun clearServiceForm() {
        serviceName = ""
        servicePrice = ""
    }

    private suspend fun fetchUserDataByEmail(email: String): String? = withContext(Dispatchers.IO) {
        try {
            val db = FirebaseFirestore.getInstance()
            val querySnapshot = db.collection("users")
                .whereEqualTo("email", email)
                .get()
                .await()

            if (!querySnapshot.isEmpty) {
                return@withContext querySnapshot.documents.first().id
            }
            return@withContext null
        } catch (e: Exception) {
            Log.e("SalonViewModel", "Greška pri preuzimanju podataka o korisniku: ${e.message}")
            return@withContext null
        }
    }

    private fun setUserPoints(userId: String) {
        viewModelScope.launch {
            try {
                val pointsToAdd = 15
                val db = FirebaseFirestore.getInstance()
                val userRef = db.collection("users").document(userId)

                db.runTransaction { transaction ->
                    val snapshot = transaction.get(userRef)
                    val currentPoints = snapshot.getLong("points") ?: 0
                    val newPoints = currentPoints + pointsToAdd
                    transaction.update(userRef, "points", newPoints)
                }.await()

            } catch (e: Exception) {
                Log.e("SalonViewModel", "Greška pri ažuriranju poena korisnika", e)
                _error.value = "Neuspešno ažuriranje poena: ${e.message}"
            }
        }
    }

    fun clearError() {
        _error.value = null
    }
}