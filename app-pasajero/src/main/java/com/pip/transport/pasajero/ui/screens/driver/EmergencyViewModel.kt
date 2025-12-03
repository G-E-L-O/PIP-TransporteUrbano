package com.pip.transport.pasajero.ui.screens.driver

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pip.transport.core.data.emergency.EmergencyReporter
import com.pip.transport.core.data.emergency.EmergencyType
import com.pip.transport.core.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class EmergencyUiState(
    val emergencyType: EmergencyType? = null,
    val description: String = "",
    val isLoading: Boolean = false,
    val result: EmergencyResult? = null
)

data class EmergencyResult(
    val success: Boolean,
    val message: String
)

@HiltViewModel
class EmergencyViewModel @Inject constructor(
    private val emergencyReporter: EmergencyReporter,
    private val userRepository: UserRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(EmergencyUiState())
    val uiState: StateFlow<EmergencyUiState> = _uiState.asStateFlow()
    
    private var currentRouteId: String? = null
    
    fun setRouteId(routeId: String?) {
        currentRouteId = routeId
    }
    
    fun selectType(type: EmergencyType) {
        _uiState.value = _uiState.value.copy(emergencyType = type)
    }
    
    fun updateDescription(description: String) {
        _uiState.value = _uiState.value.copy(description = description)
    }
    
    fun reportEmergency() {
        val type = _uiState.value.emergencyType ?: return
        val description = _uiState.value.description
        
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, result = null)
            
            try {
                // Obtener usuario actual
                val currentUser = userRepository.getCurrentUser()
                    .firstOrNull()
                
                if (currentUser == null) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        result = EmergencyResult(
                            success = false,
                            message = "Error: Usuario no autenticado"
                        )
                    )
                    return@launch
                }
                
                // Reportar emergencia
                val result = emergencyReporter.reportEmergency(
                    emergencyType = type,
                    description = description,
                    userId = currentUser.id,
                    userRole = currentUser.role.name,
                    routeId = currentRouteId
                )
                
                if (result.isSuccess) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        result = EmergencyResult(
                            success = true,
                            message = "Emergencia reportada exitosamente. Se ha notificado a la empresa, autoridades y otros buses del sistema. Tu ubicación ha sido compartida."
                        )
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        result = EmergencyResult(
                            success = false,
                            message = "Error al reportar emergencia: ${result.exceptionOrNull()?.message ?: "Error desconocido"}"
                        )
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    result = EmergencyResult(
                        success = false,
                        message = "Error: ${e.message ?: "Error desconocido"}"
                    )
                )
            }
        }
    }
}

