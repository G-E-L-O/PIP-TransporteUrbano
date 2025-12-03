package com.pip.transport.pasajero.ui.screens.purchase

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pip.transport.core.domain.model.Route
import com.pip.transport.core.domain.model.Stop
import com.pip.transport.core.domain.model.Ticket
import com.pip.transport.core.domain.repository.RouteRepository
import com.pip.transport.core.domain.repository.TicketRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PurchaseUiState(
    val isLoading: Boolean = false,
    val routes: List<Route> = emptyList(),
    val selectedRoute: Route? = null,
    val originStop: Stop? = null,
    val destinationStop: Stop? = null,
    val amount: Double = 0.0,
    val paymentMethod: PaymentMethod = PaymentMethod.WALLET,
    val error: String? = null
)

enum class PaymentMethod {
    YAPE,
    PLIN,
    WALLET,
    CASH
}

@HiltViewModel
class PurchaseViewModel @Inject constructor(
    private val routeRepository: RouteRepository,
    private val ticketRepository: TicketRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(PurchaseUiState())
    val uiState: StateFlow<PurchaseUiState> = _uiState.asStateFlow()
    
    init {
        loadRoutes()
    }
    
    fun loadRoutes() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            routeRepository.getActiveRoutes()
                .catch { exception ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Error al cargar rutas"
                    )
                }
                .collect { routes ->
                    _uiState.value = _uiState.value.copy(
                        routes = routes,
                        isLoading = false
                    )
                }
        }
    }
    
    fun selectRoute(route: Route) {
        _uiState.value = _uiState.value.copy(
            selectedRoute = route,
            originStop = null,
            destinationStop = null,
            amount = 0.0
        )
    }
    
    fun selectOriginStop(stop: Stop) {
        _uiState.value = _uiState.value.copy(originStop = stop)
        calculateAmount()
    }
    
    fun selectDestinationStop(stop: Stop) {
        _uiState.value = _uiState.value.copy(destinationStop = stop)
        calculateAmount()
    }
    
    fun selectPaymentMethod(method: PaymentMethod) {
        _uiState.value = _uiState.value.copy(paymentMethod = method)
    }
    
    private fun calculateAmount() {
        val route = _uiState.value.selectedRoute
        val origin = _uiState.value.originStop
        val destination = _uiState.value.destinationStop
        
        if (route != null && origin != null) {
            val amount = if (destination != null) {
                // Calcular precio basado en distancia entre paradas
                calculatePriceBetweenStops(route, origin, destination)
            } else {
                // Precio base de la ruta
                route.basePrice
            }
            
            _uiState.value = _uiState.value.copy(amount = amount)
        }
    }
    
    private fun calculatePriceBetweenStops(route: Route, origin: Stop, destination: Stop): Double {
        // Calcular distancia entre paradas
        val distance = calculateDistance(
            origin.latitude, origin.longitude,
            destination.latitude, destination.longitude
        )
        
        // Precio = precio base + (distancia * precio por km)
        return route.basePrice + (distance * route.pricePerKm)
    }
    
    private fun calculateDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val R = 6371.0 // Radio de la Tierra en km
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                Math.sin(dLon / 2) * Math.sin(dLon / 2)
        val c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
        return R * c
    }
    
    fun purchaseTicket(
        userId: String,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        val state = _uiState.value
        val route = state.selectedRoute
        val origin = state.originStop
        
        if (route == null || origin == null) {
            onError("Selecciona una ruta y parada de origen")
            return
        }
        
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            ticketRepository.purchaseTicket(
                userId = userId,
                routeId = route.id,
                originStopId = origin.id,
                destinationStopId = state.destinationStop?.id,
                amount = state.amount
            ).fold(
                onSuccess = { ticket ->
                    _uiState.value = _uiState.value.copy(isLoading = false)
                    onSuccess(ticket.id)
                },
                onFailure = { exception ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Error al comprar boleto"
                    )
                    onError(exception.message ?: "Error al comprar boleto")
                }
            )
        }
    }
}

