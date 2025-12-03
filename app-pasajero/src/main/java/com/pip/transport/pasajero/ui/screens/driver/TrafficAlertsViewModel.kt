package com.pip.transport.pasajero.ui.screens.driver

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import javax.inject.Inject

@HiltViewModel
class TrafficAlertsViewModel @Inject constructor() : ViewModel() {
    
    private val _uiState = MutableStateFlow(TrafficAlertsUiState())
    val uiState: StateFlow<TrafficAlertsUiState> = _uiState.asStateFlow()
    
    fun loadTrafficAlerts() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            // TODO: Cargar alertas reales de tráfico desde GPS + IA
            // Por ahora, datos mock
            kotlinx.coroutines.delay(500)
            
            val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")
            val currentTime = LocalTime.now().format(timeFormatter)
            
            val mockAlerts = listOf(
                TrafficAlert(
                    id = "alert1",
                    type = AlertType.CONGESTION,
                    title = "Tráfico Moderado",
                    description = "Congestión en Av. Javier Prado",
                    location = "Av. Javier Prado km 5",
                    severity = TrafficStatus.MODERATE,
                    timestamp = currentTime
                ),
                TrafficAlert(
                    id = "alert2",
                    type = AlertType.CONSTRUCTION,
                    title = "Obras en la Vía",
                    description = "Reducción de carriles por obras",
                    location = "Av. Arequipa km 8",
                    severity = TrafficStatus.HEAVY,
                    timestamp = currentTime
                )
            )
            
            _uiState.value = _uiState.value.copy(
                alerts = mockAlerts,
                currentRouteName = "Ruta Centro - Miraflores",
                currentRouteStatus = TrafficStatus.MODERATE,
                isLoading = false
            )
        }
    }
    
    fun refresh() {
        loadTrafficAlerts()
    }
}

data class TrafficAlertsUiState(
    val alerts: List<TrafficAlert> = emptyList(),
    val currentRouteName: String? = null,
    val currentRouteStatus: TrafficStatus = TrafficStatus.CLEAR,
    val isLoading: Boolean = false,
    val error: String? = null
)

