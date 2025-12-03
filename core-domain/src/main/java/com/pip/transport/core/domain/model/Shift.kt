package com.pip.transport.core.domain.model

import java.time.Instant

/**
 * Modelo de dominio para turnos de trabajo
 */
data class Shift(
    val id: String,
    val driverId: String,
    val collectorId: String?,
    val vehicleId: String,
    val routeId: String,
    val startTime: Instant,
    val endTime: Instant?,
    val status: ShiftStatus,
    val startLocation: Location,
    val endLocation: Location?,
    val totalDistance: Double = 0.0,
    val totalPassengers: Int = 0,
    val totalRevenue: Double = 0.0,
    val gpsTrack: List<GpsPoint> = emptyList(),
    val incidents: List<Incident> = emptyList()
)

enum class ShiftStatus {
    SCHEDULED,
    ACTIVE,
    PAUSED,
    COMPLETED,
    CANCELLED,
    EMERGENCY
}

data class GpsPoint(
    val latitude: Double,
    val longitude: Double,
    val accuracy: Float,
    val speed: Float,
    val bearing: Float,
    val timestamp: Instant,
    val isInformalZone: Boolean = false,
    val nearbyStopId: String? = null
)

data class Incident(
    val id: String,
    val shiftId: String,
    val type: IncidentType,
    val description: String,
    val location: Location,
    val timestamp: Instant,
    val reportedBy: String,
    val status: IncidentStatus,
    val severity: IncidentSeverity,
    val evidenceUrls: List<String> = emptyList()
)

enum class IncidentType {
    EMERGENCY,
    ACCIDENT,
    MECHANICAL_FAILURE,
    PASSENGER_COMPLAINT,
    ROUTE_DEVIATION,
    TRAFFIC_ISSUE,
    SECURITY_ALERT,
    OTHER
}

enum class IncidentStatus {
    REPORTED,
    IN_PROGRESS,
    RESOLVED,
    ESCALATED
}

enum class IncidentSeverity {
    LOW,
    MEDIUM,
    HIGH,
    CRITICAL
}
