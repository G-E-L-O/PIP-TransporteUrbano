package com.pip.transport.core.domain.model

import java.time.LocalTime

/**
 * Modelo de dominio para rutas de transporte
 */
data class Route(
    val id: String,
    val name: String,
    val code: String,
    val description: String,
    val stops: List<Stop>,
    val basePrice: Double,
    val pricePerKm: Double,
    val estimatedDurationMinutes: Int,
    val operatingHours: OperatingHours,
    val isActive: Boolean,
    val distanceKm: Double,
    val vehicleType: VehicleType,
    val maxCapacity: Int,
    val currentDemand: DemandLevel = DemandLevel.NORMAL
)

data class OperatingHours(
    val startTime: LocalTime,
    val endTime: LocalTime,
    val daysOfWeek: List<Int> // 1-7 (Lunes-Domingo)
)

enum class VehicleType {
    BUS,
    MINIBUS,
    COMBI,
    COASTER
}

enum class DemandLevel {
    LOW,
    NORMAL,
    HIGH,
    CRITICAL
}

data class RouteSegment(
    val routeId: String,
    val startStop: Stop,
    val endStop: Stop,
    val distanceKm: Double,
    val estimatedMinutes: Int,
    val price: Double,
    val isInformalZone: Boolean = false,
    val trafficLevel: TrafficLevel = TrafficLevel.NORMAL
)

enum class TrafficLevel {
    CLEAR,
    NORMAL,
    MODERATE,
    HEAVY,
    BLOCKED
}
