package com.pip.transport.pasajero.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pip.transport.core.domain.model.Ticket
import com.pip.transport.core.domain.model.PassengerStatistics
import com.pip.transport.core.domain.repository.TicketRepository
import com.pip.transport.core.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val isLoading: Boolean = true,
    val activeTickets: List<Ticket> = emptyList(),
    val statistics: PassengerStatistics = PassengerStatistics(),
    val error: String? = null
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val ticketRepository: TicketRepository,
    private val userRepository: UserRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()
    
    init {
        loadData()
    }
    
    private fun loadData() {
        viewModelScope.launch {
            combine(
                userRepository.getCurrentUser(),
                ticketRepository.getActiveTickets(getCurrentUserId())
            ) { user, tickets ->
                HomeUiState(
                    isLoading = false,
                    activeTickets = tickets,
                    statistics = PassengerStatistics(
                        totalTrips = 0, // Cargar desde API
                        totalSpent = 0.0,
                        averageTripsPerWeek = 0.0,
                        co2Saved = 0.0
                    )
                )
            }.catch { error ->
                _uiState.value = HomeUiState(
                    isLoading = false,
                    error = error.message
                )
            }.collect { state ->
                _uiState.value = state
            }
        }
    }
    
    private fun getCurrentUserId(): String {
        // Obtener del usuario actual de Firebase Auth
        return "user123" // Placeholder
    }
    
    fun refresh() {
        loadData()
    }
}
