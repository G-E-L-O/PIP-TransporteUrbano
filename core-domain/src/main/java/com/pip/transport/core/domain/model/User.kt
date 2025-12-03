package com.pip.transport.core.domain.model

import java.time.Instant

/**
 * Modelo de dominio para usuarios del sistema
 */
data class User(
    val id: String,
    val email: String,
    val name: String,
    val phone: String,
    val role: UserRole,
    val documentNumber: String,
    val registrationDate: Instant,
    val isActive: Boolean,
    val walletBalance: Double = 0.0,
    val profileImageUrl: String? = null,
    val deviceToken: String? = null,
    val biometricEnabled: Boolean = false
)

enum class UserRole {
    PASSENGER,
    COLLECTOR,
    DRIVER,
    ADMIN,
    OWNER
}

data class Passenger(
    val user: User,
    val preferences: PassengerPreferences,
    val statistics: PassengerStatistics
)

data class PassengerPreferences(
    val favoriteRoutes: List<String> = emptyList(),
    val notificationsEnabled: Boolean = true,
    val voiceCommandsEnabled: Boolean = false,
    val aiRecommendationsEnabled: Boolean = true,
    val autoRefundEnabled: Boolean = true
)

data class PassengerStatistics(
    val totalTrips: Int = 0,
    val totalSpent: Double = 0.0,
    val averageTripsPerWeek: Double = 0.0,
    val mostUsedRoute: String? = null,
    val co2Saved: Double = 0.0
)

data class Collector(
    val user: User,
    val assignedDriverId: String?,
    val assignedRouteId: String?,
    val currentShiftId: String?,
    val statistics: CollectorStatistics
)

data class CollectorStatistics(
    val totalValidations: Int = 0,
    val totalCashCollected: Double = 0.0,
    val fraudDetections: Int = 0,
    val averageValidationsPerShift: Double = 0.0,
    val accuracyRate: Double = 100.0
)

data class Driver(
    val user: User,
    val licenseNumber: String,
    val vehicleId: String,
    val currentRouteId: String?,
    val currentShiftId: String?,
    val rating: Double = 5.0,
    val statistics: DriverStatistics
)

data class DriverStatistics(
    val totalShifts: Int = 0,
    val totalDistanceKm: Double = 0.0,
    val totalPassengers: Int = 0,
    val averageRating: Double = 5.0,
    val safetyScore: Double = 100.0
)
