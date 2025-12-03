package com.pip.transport.pasajero.ui.screens.driver

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pip.transport.core.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DriverHomeUiState(
    val shiftActive: Boolean = false,
    val gpsActive: Boolean = false,
    val currentRoute: String? = null,
    val currentLocation: String? = null,
    val totalPassengers: Int = 0,
    val distanceKm: Double = 0.0,
    val waitingPassengers: Int = 0,
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class DriverHomeViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(DriverHomeUiState())
    val uiState: StateFlow<DriverHomeUiState> = _uiState.asStateFlow()
    
    fun loadData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            // Cargar datos del conductor
            userRepository.getCurrentUser()
                .collect { user ->
                    user?.let {
                        if (it.role == com.pip.transport.core.domain.model.UserRole.DRIVER) {
                            userRepository.getDriverData(it.id)
                                .fold(
                                    onSuccess = { driver ->
                                        _uiState.value = _uiState.value.copy(
                                            shiftActive = driver.currentShiftId != null,
                                            currentRoute = driver.currentRouteId,
                                            totalPassengers = driver.statistics.totalPassengers,
                                            distanceKm = driver.statistics.totalDistanceKm,
                                            isLoading = false
                                        )
                                    },
                                    onFailure = {
                                        // Datos mock para pruebas
                                        _uiState.value = _uiState.value.copy(
                                            shiftActive = false,
                                            gpsActive = false,
                                            totalPassengers = 0,
                                            distanceKm = 0.0,
                                            waitingPassengers = 0,
                                            isLoading = false
                                        )
                                    }
                                )
                        }
                    }
                }
        }
    }
    
    fun startShift() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                shiftActive = true,
                gpsActive = true,
                error = null
            )
        }
    }
    
    fun endShift() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                shiftActive = false,
                gpsActive = false
            )
        }
    }
    
    fun toggleGps() {
        _uiState.value = _uiState.value.copy(
            gpsActive = !_uiState.value.gpsActive
        )
    }
    
    fun reportEmergency() {
        viewModelScope.launch {
            // TODO: Implementar reporte de emergencia
            // Enviar ubicación actual, notificar a empresa y autoridades
        }
    }
    
    fun openTrafficAlerts() {
        // TODO: Abrir pantalla de notificaciones de tráfico
    }
}

