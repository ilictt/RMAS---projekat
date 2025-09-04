package com.example.rmas.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rmas.model.data.BeautyService
import com.example.rmas.model.service.SalonRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class BeautyServiceViewModel(private val repository: SalonRepository) : ViewModel() {
    private val _allServices = MutableStateFlow<List<BeautyService>>(emptyList())
    val allServices: StateFlow<List<BeautyService>> = _allServices

    private val _chosenServices = MutableStateFlow<List<BeautyService>>(emptyList())
    val chosenServices: StateFlow<List<BeautyService>> = _chosenServices

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    init {
        loadAllServices()
    }

    private fun loadAllServices() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val services = repository.getBeautyServices().getOrThrow()
                _allServices.value = services
            } catch (e: Exception) {
                _error.value = "Greška pri učitavanju tretmana: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun toggleServiceSelection(service: BeautyService) {
        _chosenServices.value = if (service in _chosenServices.value) {
            _chosenServices.value - service
        } else {
            _chosenServices.value + service
        }
    }

    fun confirmServices(services: List<BeautyService>) {
        _chosenServices.value = services
    }

    fun clearChosenServices() {
        _chosenServices.value = emptyList()
    }

    fun addNewService(service: BeautyService) {
        viewModelScope.launch {
            try {
                repository.addBeautyService(service)
                loadAllServices() // Ponovno učitavanje svih tretmana nakon dodavanja novog
            } catch (e: Exception) {
                _error.value = "Greška pri dodavanju tretmana: ${e.message}"
            }
        }
    }
}