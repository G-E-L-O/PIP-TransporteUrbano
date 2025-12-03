package com.pip.transport.core.domain.model

import java.time.Instant

/**
 * Modelo de dominio para pagos
 */
data class Payment(
    val id: String,
    val userId: String,
    val ticketId: String?,
    val amount: Double,
    val method: PaymentMethod,
    val status: PaymentStatus,
    val timestamp: Instant,
    val externalReference: String?,
    val distribution: PaymentDistribution?,
    val refundId: String? = null
)

enum class PaymentMethod {
    YAPE,
    PLIN,
    WALLET,
    CASH,
    CARD
}

enum class PaymentStatus {
    PENDING,
    PROCESSING,
    COMPLETED,
    FAILED,
    REFUNDED,
    CANCELLED
}

data class PaymentDistribution(
    val driverId: String,
    val collectorId: String?,
    val companyId: String,
    val ownerId: String,
    val driverAmount: Double,
    val collectorAmount: Double,
    val companyAmount: Double,
    val ownerAmount: Double,
    val driverPercentage: Double,
    val collectorPercentage: Double,
    val companyPercentage: Double,
    val ownerPercentage: Double
)

data class Refund(
    val id: String,
    val ticketId: String,
    val userId: String,
    val originalAmount: Double,
    val refundAmount: Double,
    val reason: RefundReason,
    val status: RefundStatus,
    val requestDate: Instant,
    val processedDate: Instant?,
    val segmentUsed: RouteSegment?,
    val calculationDetails: RefundCalculation
)

enum class RefundReason {
    NOT_USED,
    PARTIAL_TRIP,
    DRIVER_ISSUE,
    SERVICE_FAILURE,
    DUPLICATE_PURCHASE,
    USER_REQUEST
}

enum class RefundStatus {
    PENDING,
    APPROVED,
    REJECTED,
    COMPLETED
}

data class RefundCalculation(
    val originalPrice: Double,
    val distanceTotal: Double,
    val distanceUsed: Double,
    val percentageUsed: Double,
    val refundPercentage: Double,
    val refundAmount: Double,
    val processingFee: Double = 0.0
)
