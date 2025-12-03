package com.pip.transport.pasajero.ui.screens.driver

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pip.transport.core.data.passengers.WaitingPassengersManager
import com.pip.transport.core.data.passengers.WaitingPassenger
import com.pip.transport.core.domain.repository.RouteRepository
import com.pip.transport.core.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PassengerMapViewModel @Inject constructor(
    private val waitingPassengersManager: WaitingPassengersManager,
    private val userRepository: UserRepository,
    private val routeRepository: RouteRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(PassengerMapUiState())
    val uiState: StateFlow<PassengerMapUiState> = _uiState.asStateFlow()
    
    private var currentRouteId: String? = null
    private var currentLatitude: Double? = null
    private var currentLongitude: Double? = null
    
    init {
        // Cargar ruta actual del conductor
        loadCurrentRoute()
    }
    
    private fun loadCurrentRoute() {
        viewModelScope.launch {
            try {
                val currentUser = userRepository.getCurrentUser().firstOrNull()
                if (currentUser != null) {
                    // Obtener datos del conductor para obtener su ruta actual
                    val driverData = userRepository.getDriverData(currentUser.id)
                    driverData.onSuccess { driver ->
                        currentRouteId = driver.currentRouteId
                        loadWaitingPassengers()
                    }
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "Error al cargar ruta: ${e.message}"
                )
            }
        }
    }
    
    fun setLocation(latitude: Double, longitude: Double) {
        currentLatitude = latitude
        currentLongitude = longitude
        loadWaitingPassengers()
    }
    
    fun setRouteId(routeId: String?) {
        currentRouteId = routeId
        loadWaitingPassengers()
    }
    
    fun loadWaitingPassengers() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            try {
                val passengersFlow = if (currentRouteId != null) {
                    if (currentLatitude != null && currentLongitude != null) {
                        // Cargar pasajeros cercanos
                        waitingPassengersManager.getWaitingPassengersNearby(
                            routeId = currentRouteId!!,
                            latitude = currentLatitude!!,
                            longitude = currentLongitude!!,
                            radiusKm = 10.0
                        )
                    } else {
                        // Cargar todos los pasajeros de la ruta
                        waitingPassengersManager.getWaitingPassengersByRoute(currentRouteId!!)
                    }
                } else {
                    // Cargar todos los pasajeros esperando
                    waitingPassengersManager.getAllWaitingPassengers()
                }
                
                passengersFlow.collect { passengers ->
                    _uiState.value = _uiState.value.copy(
                        waitingPassengers = passengers,
                        nearbyPassengers = passengers.count { it.distanceKm < 2.0 },
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Error al cargar pasajeros: ${e.message}"
                )
            }
        }
    }
    
    fun refresh() {
        loadWaitingPassengers()
    }
}

data class PassengerMapUiState(
    val waitingPassengers: List<WaitingPassenger> = emptyList(),
    val nearbyPassengers: Int = 0,
    val isLoading: Boolean = false,
    val error: String? = null
)

