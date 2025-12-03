package com.pip.transport.pasajero.ui.screens.collector

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pip.transport.core.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CollectorHomeUiState(
    val shiftActive: Boolean = false,
    val assignedDriver: String? = null,
    val assignedRoute: String? = null,
    val totalValidations: Int = 0,
    val totalCash: Double = 0.0,
    val offlineValidations: Int = 0,
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class CollectorHomeViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(CollectorHomeUiState())
    val uiState: StateFlow<CollectorHomeUiState> = _uiState.asStateFlow()
    
    fun loadData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            // Cargar datos del cobrador
            userRepository.getCurrentUser()
                .collect { user ->
                    user?.let {
                        if (it.role == com.pip.transport.core.domain.model.UserRole.COLLECTOR) {
                            userRepository.getCollectorData(it.id)
                                .fold(
                                    onSuccess = { collector ->
                                        _uiState.value = _uiState.value.copy(
                                            assignedDriver = collector.assignedDriverId,
                                            assignedRoute = collector.assignedRouteId,
                                            shiftActive = collector.currentShiftId != null,
                                            totalValidations = collector.statistics.totalValidations,
                                            totalCash = collector.statistics.totalCashCollected,
                                            isLoading = false
                                        )
                                    },
                                    onFailure = {
                                        // Datos mock para pruebas
                                        _uiState.value = _uiState.value.copy(
                                            shiftActive = false,
                                            totalValidations = 0,
                                            totalCash = 0.0,
                                            offlineValidations = 0,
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
                error = null
            )
        }
    }
    
    fun endShift() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                shiftActive = false,
                assignedDriver = null
            )
        }
    }
    
    fun selectDriver() {
        // TODO: Abrir diálogo de selección de conductor
        _uiState.value = _uiState.value.copy(
            assignedDriver = "Conductor Demo"
        )
    }
    
    fun openManualPayment() {
        // Navegación manejada por MainNavigation
    }
    
    fun openPassengerList() {
        // Navegación manejada por MainNavigation
    }
    
    fun syncOffline() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            // TODO: Sincronizar validaciones offline
            kotlinx.coroutines.delay(1000)
            _uiState.value = _uiState.value.copy(
                offlineValidations = 0,
                isLoading = false
            )
        }
    }
}

