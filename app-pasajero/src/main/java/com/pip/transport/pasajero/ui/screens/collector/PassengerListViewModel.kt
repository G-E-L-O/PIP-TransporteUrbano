package com.pip.transport.pasajero.ui.screens.collector

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import javax.inject.Inject

@HiltViewModel
class PassengerListViewModel @Inject constructor() : ViewModel() {
    
    private val _uiState = MutableStateFlow(PassengerListUiState())
    val uiState: StateFlow<PassengerListUiState> = _uiState.asStateFlow()
    
    fun loadPassengers() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            // TODO: Cargar pasajeros reales del turno actual
            // Por ahora, datos mock
            kotlinx.coroutines.delay(500)
            
            val mockPassengers = listOf(
                PassengerItem(
                    id = "p1",
                    name = "Juan Pérez",
                    ticketId = "ticket_001",
                    route = "Ruta Centro - Miraflores",
                    stop = "Paradero Centro",
                    validated = true,
                    validationTime = LocalTime.now().minusMinutes(15).format(DateTimeFormatter.ofPattern("HH:mm")),
                    amount = 2.50
                ),
                PassengerItem(
                    id = "p2",
                    name = "María García",
                    ticketId = "ticket_002",
                    route = "Ruta Centro - Miraflores",
                    stop = "Paradero San Isidro",
                    validated = true,
                    validationTime = LocalTime.now().minusMinutes(10).format(DateTimeFormatter.ofPattern("HH:mm")),
                    amount = 3.00
                ),
                PassengerItem(
                    id = "p3",
                    name = "Carlos López",
                    ticketId = "ticket_003",
                    route = "Ruta Centro - Miraflores",
                    stop = "Paradero Centro",
                    validated = false,
                    amount = 2.50
                )
            )
            
            _uiState.value = _uiState.value.copy(
                passengers = mockPassengers,
                isLoading = false
            )
        }
    }
    
    fun refresh() {
        loadPassengers()
    }
}

data class PassengerListUiState(
    val passengers: List<PassengerItem> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

