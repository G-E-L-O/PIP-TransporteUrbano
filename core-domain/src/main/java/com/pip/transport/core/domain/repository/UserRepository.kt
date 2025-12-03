package com.pip.transport.core.domain.repository

import com.pip.transport.core.domain.model.User
import com.pip.transport.core.domain.model.Passenger
import com.pip.transport.core.domain.model.Collector
import com.pip.transport.core.domain.model.Driver
import kotlinx.coroutines.flow.Flow

/**
 * Repositorio para operaciones de usuarios
 */
interface UserRepository {
    
    /**
     * Obtiene el usuario actual
     */
    fun getCurrentUser(): Flow<User?>
    
    /**
     * Obtiene usuario por ID
     */
    suspend fun getUserById(userId: String): Result<User>
    
    /**
     * Actualiza perfil de usuario
     */
    suspend fun updateUserProfile(user: User): Result<Unit>
    
    /**
     * Actualiza saldo de wallet
     */
    suspend fun updateWalletBalance(userId: String, amount: Double): Result<Double>
    
    /**
     * Obtiene datos de pasajero
     */
    suspend fun getPassengerData(userId: String): Result<Passenger>
    
    /**
     * Actualiza preferencias de pasajero
     */
    suspend fun updatePassengerPreferences(userId: String, preferences: Map<String, Any>): Result<Unit>
    
    /**
     * Obtiene datos de cobrador
     */
    suspend fun getCollectorData(userId: String): Result<Collector>
    
    /**
     * Asigna conductor a cobrador
     */
    suspend fun assignDriverToCollector(collectorId: String, driverId: String): Result<Unit>
    
    /**
     * Obtiene datos de conductor
     */
    suspend fun getDriverData(userId: String): Result<Driver>
    
    /**
     * Actualiza ubicación del conductor
     */
    suspend fun updateDriverLocation(driverId: String, latitude: Double, longitude: Double): Result<Unit>
    
    /**
     * Habilita/deshabilita biometría
     */
    suspend fun setBiometricEnabled(userId: String, enabled: Boolean): Result<Unit>
}
