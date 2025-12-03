package com.pip.transport.core.domain.model

import java.time.Instant

/**
 * Modelo de dominio para validación de boletos
 */
data class Validation(
    val id: String,
    val ticketId: String,
    val validatorId: String,
    val validatorType: ValidatorType,
    val method: ValidationMethod,
    val timestamp: Instant,
    val location: Location,
    val stopId: String?,
    val routeId: String,
    val result: ValidationResult,
    val fraudScore: Double = 0.0,
    val isOffline: Boolean = false,
    val syncedAt: Instant? = null,
    val deviceInfo: DeviceInfo
)

enum class ValidatorType {
    COLLECTOR,
    DRIVER,
    TERMINAL,
    MOBILE_APP
}

enum class ValidationMethod {
    QR_SCAN,
    NFC_TAP,
    OFFLINE_CODE,
    MANUAL
}

enum class ValidationResult {
    SUCCESS,
    EXPIRED,
    ALREADY_USED,
    INVALID_TICKET,
    FRAUD_DETECTED,
    OFFLINE_PENDING,
    SYNC_ERROR
}

data class Location(
    val latitude: Double,
    val longitude: Double,
    val accuracy: Float,
    val timestamp: Instant,
    val provider: String
)

data class DeviceInfo(
    val deviceId: String,
    val model: String,
    val osVersion: String,
    val appVersion: String
)

data class FraudDetection(
    val validationId: String,
    val ticketId: String,
    val userId: String,
    val fraudType: FraudType,
    val score: Double,
    val indicators: List<FraudIndicator>,
    val timestamp: Instant,
    val status: FraudStatus,
    val resolvedBy: String? = null,
    val resolvedAt: Instant? = null
)

enum class FraudType {
    DUPLICATE_VALIDATION,
    LOCATION_INCONSISTENCY,
    TIME_ANOMALY,
    PATTERN_SUSPICIOUS,
    DEVICE_CLONING,
    CODE_MANIPULATION,
    MULTIPLE_DEVICES
}

data class FraudIndicator(
    val type: String,
    val description: String,
    val severity: FraudSeverity,
    val evidence: Map<String, Any>
)

enum class FraudSeverity {
    LOW,
    MEDIUM,
    HIGH,
    CRITICAL
}

enum class FraudStatus {
    DETECTED,
    INVESTIGATING,
    CONFIRMED,
    FALSE_POSITIVE,
    RESOLVED
}
