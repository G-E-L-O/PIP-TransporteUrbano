package com.pip.transport.pasajero.ui.screens.collector

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pip.transport.core.domain.repository.TicketRepository
import com.pip.transport.core.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ValidationUiState(
    val validationMethod: ValidationMethod = ValidationMethod.QR,
    val offlineCode: String = "",
    val nfcReady: Boolean = false,
    val validationResult: ValidationResult? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

data class ValidationResult(
    val isValid: Boolean,
    val message: String,
    val ticketId: String? = null
)

@HiltViewModel
class ValidationViewModel @Inject constructor(
    private val ticketRepository: TicketRepository,
    private val userRepository: UserRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(ValidationUiState())
    val uiState: StateFlow<ValidationUiState> = _uiState.asStateFlow()
    
    fun selectMethod(method: ValidationMethod) {
        _uiState.value = _uiState.value.copy(
            validationMethod = method,
            validationResult = null,
            offlineCode = ""
        )
    }
    
    fun updateOfflineCode(code: String) {
        // Solo permitir números y máximo 6 dígitos
        val filtered = code.filter { it.isDigit() }.take(6)
        _uiState.value = _uiState.value.copy(offlineCode = filtered)
    }
    
    fun startQRScan() {
        // TODO: Abrir cámara para escanear QR
        // Por ahora, simular validación
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            kotlinx.coroutines.delay(1000)
            
            // Simular validación exitosa
            _uiState.value = _uiState.value.copy(
                isLoading = false,
                validationResult = ValidationResult(
                    isValid = true,
                    message = "Boleto validado correctamente",
                    ticketId = "ticket_demo"
                )
            )
        }
    }
    
    fun validateOfflineCode() {
        val code = _uiState.value.offlineCode
        if (code.length != 6) return
        
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            // TODO: Validar código offline real
            // Por ahora, simular validación
            kotlinx.coroutines.delay(500)
            
            val isValid = code.toIntOrNull() != null // Validación simple para demo
            
            _uiState.value = _uiState.value.copy(
                isLoading = false,
                validationResult = if (isValid) {
                    ValidationResult(
                        isValid = true,
                        message = "Código validado correctamente",
                        ticketId = "ticket_offline_$code"
                    )
                } else {
                    ValidationResult(
                        isValid = false,
                        message = "Código inválido o expirado"
                    )
                }
            )
        }
    }
    
    fun clearResult() {
        _uiState.value = _uiState.value.copy(validationResult = null)
    }
    
    fun onNfcDetected(ticketId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            // Validar ticket
            ticketRepository.getTicket(ticketId)
                .fold(
                    onSuccess = { ticket ->
                        // TODO: Llamar a validateTicket con ubicación GPS
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            validationResult = ValidationResult(
                                isValid = true,
                                message = "Boleto validado por NFC",
                                ticketId = ticketId
                            )
                        )
                    },
                    onFailure = {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            validationResult = ValidationResult(
                                isValid = false,
                                message = "Boleto no encontrado"
                            )
                        )
                    }
                )
        }
    }
}

