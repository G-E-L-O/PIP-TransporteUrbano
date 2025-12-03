package com.pip.transport.pasajero.ui.screens.collector

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ManualPaymentUiState(
    val amount: String = "",
    val routeName: String = "",
    val stopName: String = "",
    val notes: String = "",
    val isLoading: Boolean = false,
    val result: PaymentResult? = null
)

data class PaymentResult(
    val success: Boolean,
    val message: String
)

@HiltViewModel
class ManualPaymentViewModel @Inject constructor() : ViewModel() {
    
    private val _uiState = MutableStateFlow(ManualPaymentUiState())
    val uiState: StateFlow<ManualPaymentUiState> = _uiState.asStateFlow()
    
    fun updateAmount(amount: String) {
        // Solo permitir números y punto decimal
        val filtered = amount.filter { it.isDigit() || it == '.' }
        _uiState.value = _uiState.value.copy(amount = filtered)
    }
    
    fun updateRoute(route: String) {
        _uiState.value = _uiState.value.copy(routeName = route)
    }
    
    fun updateStop(stop: String) {
        _uiState.value = _uiState.value.copy(stopName = stop)
    }
    
    fun updateNotes(notes: String) {
        _uiState.value = _uiState.value.copy(notes = notes)
    }
    
    fun registerPayment() {
        val amount = _uiState.value.amount.toDoubleOrNull() ?: return
        
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            // TODO: Registrar pago en backend/auditoría
            // Por ahora, simular registro
            kotlinx.coroutines.delay(1000)
            
            _uiState.value = _uiState.value.copy(
                isLoading = false,
                result = PaymentResult(
                    success = true,
                    message = "Pago de S/ ${"%.2f".format(amount)} registrado correctamente"
                )
            )
            
            // Limpiar formulario después de 2 segundos
            kotlinx.coroutines.delay(2000)
            clearForm()
        }
    }
    
    fun clearResult() {
        _uiState.value = _uiState.value.copy(result = null)
    }
    
    private fun clearForm() {
        _uiState.value = ManualPaymentUiState()
    }
}

