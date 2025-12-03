package com.pip.transport.core.domain.model

import java.time.Instant

/**
 * Modelo de dominio para un boleto de transporte
 */
data class Ticket(
    val id: String,
    val userId: String,
    val routeId: String,
    val amount: Double,
    val purchaseDate: Instant,
    val expirationDate: Instant,
    val status: TicketStatus,
    val qrData: String,
    val nfcToken: String,
    val offlineCode: String,
    val originStop: Stop,
    val destinationStop: Stop?,
    val actualStopValidated: Stop?,
    val validationDate: Instant?,
    val validatedBy: String?,
    val refundAmount: Double = 0.0,
    val refundDate: Instant? = null,
    val isOfflineGenerated: Boolean = false,
    val signature: String
)

enum class TicketStatus {
    PENDING,
    ACTIVE,
    VALIDATED,
    EXPIRED,
    REFUNDED,
    CANCELLED,
    FRAUD_SUSPECTED
}

data class Stop(
    val id: String,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val routeId: String,
    val sequence: Int,
    val isInformalZone: Boolean = false
)
