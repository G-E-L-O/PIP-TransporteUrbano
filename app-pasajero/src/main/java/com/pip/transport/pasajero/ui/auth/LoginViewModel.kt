package com.pip.transport.pasajero.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pip.transport.core.domain.model.UserRole
import com.pip.transport.core.domain.repository.UserRepository
import com.pip.transport.core.data.repository.UserRepositoryImpl
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LoginUiState(
    val selectedRole: UserRole? = null,
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val useDemoMode: Boolean = true // Por defecto usar modo demo
)

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()
    
    fun selectRole(role: UserRole) {
        _uiState.value = _uiState.value.copy(
            selectedRole = role,
            error = null
        )
    }
    
    fun updateEmail(email: String) {
        _uiState.value = _uiState.value.copy(email = email)
    }
    
    fun updatePassword(password: String) {
        _uiState.value = _uiState.value.copy(password = password)
    }
    
    fun toggleDemoMode() {
        _uiState.value = _uiState.value.copy(useDemoMode = !_uiState.value.useDemoMode)
    }
    
    fun login(onSuccess: (UserRole) -> Unit) {
        val role = _uiState.value.selectedRole ?: return
        
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            try {
                if (_uiState.value.useDemoMode) {
                    // Modo demo: establecer usuario según rol
                    kotlinx.coroutines.delay(500)
                    
                    if (userRepository is UserRepositoryImpl) {
                        userRepository.setCurrentUserByRole(role)
                    }
                    
                    _uiState.value = _uiState.value.copy(isLoading = false)
                    onSuccess(role)
                } else {
                    // Modo real: usar Firebase Auth
                    val email = _uiState.value.email
                    val password = _uiState.value.password
                    
                    if (email.isBlank() || password.isBlank()) {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = "Email y contraseña son requeridos"
                        )
                        return@launch
                    }
                    
                    if (userRepository is UserRepositoryImpl) {
                        val result = userRepository.loginWithEmail(email, password)
                        result.fold(
                            onSuccess = { user ->
                                _uiState.value = _uiState.value.copy(isLoading = false)
                                onSuccess(user.role)
                            },
                            onFailure = { error ->
                                _uiState.value = _uiState.value.copy(
                                    isLoading = false,
                                    error = error.message ?: "Error al iniciar sesión"
                                )
                            }
                        )
                    } else {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = "Firebase Auth no disponible"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Error al iniciar sesión"
                )
            }
        }
    }
    
    fun register(
        name: String,
        phone: String,
        documentNumber: String,
        onSuccess: (UserRole) -> Unit
    ) {
        val role = _uiState.value.selectedRole ?: return
        
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            try {
                val email = _uiState.value.email
                val password = _uiState.value.password
                
                if (email.isBlank() || password.isBlank()) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = "Email y contraseña son requeridos"
                    )
                    return@launch
                }
                
                if (userRepository is UserRepositoryImpl) {
                    val result = userRepository.registerUser(
                        email = email,
                        password = password,
                        name = name,
                        phone = phone,
                        documentNumber = documentNumber,
                        role = role
                    )
                    result.fold(
                        onSuccess = { user ->
                            _uiState.value = _uiState.value.copy(isLoading = false)
                            onSuccess(user.role)
                        },
                        onFailure = { error ->
                            _uiState.value = _uiState.value.copy(
                                isLoading = false,
                                error = error.message ?: "Error al registrar usuario"
                            )
                        }
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = "Firebase Auth no disponible"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Error al registrar usuario"
                )
            }
        }
    }
}

