package com.pip.transport.core.domain.repository

import com.pip.transport.core.domain.model.Validation
import com.pip.transport.core.domain.model.ValidationMethod
import com.pip.transport.core.domain.model.FraudDetection
import kotlinx.coroutines.flow.Flow

/**
 * Repositorio para operaciones de validación
 */
interface ValidationRepository {
    
    /**
     * Valida boleto con QR
     */
    suspend fun validateWithQR(
        ticketId: String,
        qrData: String,
        validatorId: String,
        latitude: Double,
        longitude: Double
    ): Result<Validation>
    
    /**
     * Valida boleto con NFC
     */
    suspend fun validateWithNFC(
        nfcToken: String,
        validatorId: String,
        latitude: Double,
        longitude: Double
    ): Result<Validation>
    
    /**
     * Valida boleto con código offline
     */
    suspend fun validateWithOfflineCode(
        offlineCode: String,
        validatorId: String,
        latitude: Double,
        longitude: Double
    ): Result<Validation>
    
    /**
     * Valida manualmente
     */
    suspend fun validateManually(
        ticketId: String,
        validatorId: String,
        latitude: Double,
        longitude: Double,
        reason: String
    ): Result<Validation>
    
    /**
     * Obtiene validaciones del validador
     */
    fun getValidationsByValidator(validatorId: String): Flow<List<Validation>>
    
    /**
     * Obtiene validaciones pendientes de sincronización
     */
    suspend fun getPendingSyncValidations(): Result<List<Validation>>
    
    /**
     * Sincroniza validaciones offline
     */
    suspend fun syncValidations(): Result<Int>
    
    /**
     * Detecta fraude en validación
     */
    suspend fun detectFraud(validation: Validation): Result<FraudDetection?>
    
    /**
     * Obtiene detecciones de fraude
     */
    fun getFraudDetections(): Flow<List<FraudDetection>>
}
