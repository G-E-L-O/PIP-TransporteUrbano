package com.pip.transport.core.domain.model

import java.time.Instant

/**
 * Modelo de dominio para logs de auditoría
 */
data class AuditLog(
    val id: String,
    val userId: String,
    val action: AuditAction,
    val entityType: String,
    val entityId: String,
    val timestamp: Instant,
    val details: Map<String, Any>,
    val ipAddress: String?,
    val deviceId: String,
    val location: Location?,
    val signature: String,
    val previousState: String?,
    val newState: String?,
    val success: Boolean
)

enum class AuditAction {
    CREATE,
    READ,
    UPDATE,
    DELETE,
    VALIDATE,
    PURCHASE,
    REFUND,
    LOGIN,
    LOGOUT,
    PAYMENT,
    SHIFT_START,
    SHIFT_END,
    FRAUD_DETECTED,
    EMERGENCY_TRIGGERED,
    DATA_SYNC,
    CONFIG_CHANGE
}

data class SystemMetric(
    val id: String,
    val metricType: MetricType,
    val value: Double,
    val unit: String,
    val timestamp: Instant,
    val source: String,
    val tags: Map<String, String> = emptyMap()
)

enum class MetricType {
    ACTIVE_USERS,
    TICKETS_SOLD,
    VALIDATIONS,
    REVENUE,
    GPS_ACCURACY,
    BATTERY_USAGE,
    FRAUD_RATE,
    REFUND_RATE,
    SYNC_SUCCESS_RATE,
    API_RESPONSE_TIME,
    APP_CRASH_RATE
}
