package com.pip.transport.core.data.reports

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.pip.transport.core.domain.model.PaymentMethod
import com.pip.transport.core.domain.model.TicketStatus
import kotlinx.coroutines.tasks.await
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Generador de reportes automáticos
 * Según documentación:
 * - Dinero por turno
 * - Pasajeros por hora
 * - Validaciones offline
 */
@Singleton
class ReportGenerator @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    
    /**
     * Genera reporte de dinero por turno
     */
    suspend fun generateShiftRevenueReport(
        shiftId: String,
        startTime: Instant,
        endTime: Instant
    ): ShiftRevenueReport {
        return try {
            // Obtener todos los pagos del turno
            val payments = firestore.collection("payments")
                .whereEqualTo("shiftId", shiftId)
                .whereGreaterThanOrEqualTo("timestamp", com.google.firebase.Timestamp(
                    startTime.epochSecond,
                    (startTime.nano / 1_000_000).toInt()
                ))
                .whereLessThanOrEqualTo("timestamp", com.google.firebase.Timestamp(
                    endTime.epochSecond,
                    (endTime.nano / 1_000_000).toInt()
                ))
                .get()
                .await()
            
            val totalRevenue = payments.documents.sumOf { doc ->
                doc.getDouble("amount") ?: 0.0
            }
            
            val revenueByMethod = payments.documents.groupBy { doc ->
                doc.getString("method") ?: "UNKNOWN"
            }.mapValues { (_, docs) ->
                docs.sumOf { it.getDouble("amount") ?: 0.0 }
            }
            
            ShiftRevenueReport(
                shiftId = shiftId,
                startTime = startTime,
                endTime = endTime,
                totalRevenue = totalRevenue,
                revenueByMethod = revenueByMethod,
                paymentCount = payments.size()
            )
        } catch (e: Exception) {
            ShiftRevenueReport(
                shiftId = shiftId,
                startTime = startTime,
                endTime = endTime,
                totalRevenue = 0.0,
                revenueByMethod = emptyMap(),
                paymentCount = 0
            )
        }
    }
    
    /**
     * Genera reporte de pasajeros por hora
     */
    suspend fun generatePassengersPerHourReport(
        routeId: String?,
        date: LocalDate
    ): PassengersPerHourReport {
        return try {
            val startOfDay = date.atStartOfDay(ZoneId.systemDefault()).toInstant()
            val endOfDay = date.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant()
            
            val query = firestore.collection("tickets")
                .whereGreaterThanOrEqualTo("purchaseDate", com.google.firebase.Timestamp(
                    startOfDay.epochSecond,
                    (startOfDay.nano / 1_000_000).toInt()
                ))
                .whereLessThan("purchaseDate", com.google.firebase.Timestamp(
                    endOfDay.epochSecond,
                    (endOfDay.nano / 1_000_000).toInt()
                ))
            
            val tickets = if (routeId != null) {
                query.whereEqualTo("routeId", routeId).get().await()
            } else {
                query.get().await()
            }
            
            // Agrupar por hora
            val passengersByHour = tickets.documents.groupBy { doc ->
                val timestamp = doc.getTimestamp("purchaseDate")
                if (timestamp != null) {
                    Instant.ofEpochSecond(timestamp.seconds)
                        .atZone(ZoneId.systemDefault())
                        .hour
                } else {
                    0
                }
            }.mapValues { (_, docs) -> docs.size }
            
            PassengersPerHourReport(
                date = date,
                routeId = routeId,
                passengersByHour = passengersByHour,
                totalPassengers = tickets.size()
            )
        } catch (e: Exception) {
            PassengersPerHourReport(
                date = date,
                routeId = routeId,
                passengersByHour = emptyMap(),
                totalPassengers = 0
            )
        }
    }
    
    /**
     * Genera reporte de validaciones offline
     */
    suspend fun generateOfflineValidationsReport(
        shiftId: String?,
        startTime: Instant,
        endTime: Instant
    ): OfflineValidationsReport {
        return try {
            val query = firestore.collection("validations")
                .whereEqualTo("isOffline", true)
                .whereGreaterThanOrEqualTo("timestamp", com.google.firebase.Timestamp(
                    startTime.epochSecond,
                    (startTime.nano / 1_000_000).toInt()
                ))
                .whereLessThanOrEqualTo("timestamp", com.google.firebase.Timestamp(
                    endTime.epochSecond,
                    (endTime.nano / 1_000_000).toInt()
                ))
            
            val validations = if (shiftId != null) {
                query.whereEqualTo("shiftId", shiftId).get().await()
            } else {
                query.get().await()
            }
            
            val syncedCount = validations.documents.count { doc ->
                doc.getTimestamp("syncedAt") != null
            }
            
            val pendingCount = validations.size() - syncedCount
            
            OfflineValidationsReport(
                shiftId = shiftId,
                startTime = startTime,
                endTime = endTime,
                totalOfflineValidations = validations.size(),
                syncedCount = syncedCount,
                pendingCount = pendingCount
            )
        } catch (e: Exception) {
            OfflineValidationsReport(
                shiftId = shiftId,
                startTime = startTime,
                endTime = endTime,
                totalOfflineValidations = 0,
                syncedCount = 0,
                pendingCount = 0
            )
        }
    }
}

/**
 * Reporte de ingresos por turno
 */
data class ShiftRevenueReport(
    val shiftId: String,
    val startTime: Instant,
    val endTime: Instant,
    val totalRevenue: Double,
    val revenueByMethod: Map<String, Double>,
    val paymentCount: Int
)

/**
 * Reporte de pasajeros por hora
 */
data class PassengersPerHourReport(
    val date: LocalDate,
    val routeId: String?,
    val passengersByHour: Map<Int, Int>,
    val totalPassengers: Int
)

/**
 * Reporte de validaciones offline
 */
data class OfflineValidationsReport(
    val shiftId: String?,
    val startTime: Instant,
    val endTime: Instant,
    val totalOfflineValidations: Int,
    val syncedCount: Int,
    val pendingCount: Int
)

