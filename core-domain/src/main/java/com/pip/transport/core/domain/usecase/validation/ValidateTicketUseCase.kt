package com.pip.transport.core.domain.usecase.validation

import com.pip.transport.core.domain.model.Validation
import com.pip.transport.core.domain.model.ValidationMethod
import com.pip.transport.core.domain.repository.ValidationRepository
import javax.inject.Inject

/**
 * Caso de uso para validar boletos
 */
class ValidateTicketUseCase @Inject constructor(
    private val validationRepository: ValidationRepository
) {
    suspend fun validateWithQR(
        ticketId: String,
        qrData: String,
        validatorId: String,
        latitude: Double,
        longitude: Double
    ): Result<Validation> {
        return validationRepository.validateWithQR(ticketId, qrData, validatorId, latitude, longitude)
    }
    
    suspend fun validateWithNFC(
        nfcToken: String,
        validatorId: String,
        latitude: Double,
        longitude: Double
    ): Result<Validation> {
        return validationRepository.validateWithNFC(nfcToken, validatorId, latitude, longitude)
    }
    
    suspend fun validateWithOfflineCode(
        offlineCode: String,
        validatorId: String,
        latitude: Double,
        longitude: Double
    ): Result<Validation> {
        return validationRepository.validateWithOfflineCode(offlineCode, validatorId, latitude, longitude)
    }
}
