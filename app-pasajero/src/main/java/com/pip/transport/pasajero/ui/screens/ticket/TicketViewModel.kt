package com.pip.transport.pasajero.ui.screens.ticket

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pip.transport.core.domain.model.Ticket
import com.pip.transport.core.domain.repository.TicketRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TicketViewModel @Inject constructor(
    private val ticketRepository: TicketRepository
) : ViewModel() {
    
    private val _ticket = MutableStateFlow<Ticket?>(null)
    val ticket: StateFlow<Ticket?> = _ticket.asStateFlow()
    
    private val _qrCode = MutableStateFlow<String?>(null)
    val qrCode: StateFlow<String?> = _qrCode.asStateFlow()
    
    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()
    
    fun loadTicket(ticketId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            ticketRepository.getTicket(ticketId)
                .onSuccess { ticket ->
                    _ticket.value = ticket
                    // TODO: Generar QR dinámico cuando se implemente completamente
                    // Por ahora, usar código offline como placeholder
                    _qrCode.value = ticket.offlineCode
                }
                .onFailure { exception ->
                    _error.value = exception.message ?: "Error al cargar boleto"
                }
            
            _isLoading.value = false
        }
    }
}

