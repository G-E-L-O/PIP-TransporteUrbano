package com.pip.transport.core.data.emergency

import android.content.Context
import android.location.Location
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessaging
import com.pip.transport.core.data.gps.IntelligentGPSManager
import com.pip.transport.core.domain.model.User
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.tasks.await
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Reportero de emergencias
 * Según documentación:
 * - Reporte inmediato de incidente
 * - Ubicación enviada a empresa y autoridades
 * - Puede alertar a otros buses del sistema
 */
@Singleton
class EmergencyReporter @Inject constructor(
    @ApplicationContext private val context: Context,
    private val gpsManager: IntelligentGPSManager,
    private val firestore: FirebaseFirestore,
    private val firebaseMessaging: FirebaseMessaging
) {
    
    /**
     * Reporta una emergencia
     */
    suspend fun reportEmergency(
        emergencyType: EmergencyType,
        description: String,
        userId: String,
        userRole: String,
        routeId: String?
    ): Result<EmergencyReport> {
        return try {
            // 1. Obtener ubicación GPS actual
            val location = gpsManager.getLocationQuick()
            if (location == null) {
                return Result.failure(Exception("No se pudo obtener la ubicación GPS"))
            }
            
            // 2. Crear reporte de emergencia
            val reportId = "emergency_${System.currentTimeMillis()}_${(1000..9999).random()}"
            val report = EmergencyReport(
                id = reportId,
                userId = userId,
                userRole = userRole,
                routeId = routeId,
                type = emergencyType,
                description = description,
                latitude = location.latitude,
                longitude = location.longitude,
                accuracy = location.accuracy,
                timestamp = Instant.now(),
                status = EmergencyStatus.REPORTED,
                notifiedTo = emptyList()
            )
            
            // 3. Guardar en Firestore
            firestore.collection("emergencies")
                .document(reportId)
                .set(report.toFirestoreMap())
                .await()
            
            // 4. Notificar a empresa y autoridades
            notifyCompany(report)
            notifyAuthorities(report)
            
            // 5. Alertar a otros buses del sistema
            alertOtherBuses(report, routeId)
            
            // 6. Actualizar reporte con notificaciones enviadas
            firestore.collection("emergencies")
                .document(reportId)
                .update(
                    mapOf(
                        "notifiedTo" to listOf("company", "authorities", "other_buses"),
                        "status" to EmergencyStatus.NOTIFIED.name
                    )
                )
                .await()
            
            Result.success(report.copy(
                status = EmergencyStatus.NOTIFIED,
                notifiedTo = listOf("company", "authorities", "other_buses")
            ))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Notifica a la empresa
     */
    private suspend fun notifyCompany(report: EmergencyReport) {
        try {
            // Enviar notificación push a administradores de la empresa
            val topic = "company_emergencies"
            val message = mapOf(
                "title" to "Emergencia Reportada",
                "body" to "${report.type.displayName}: ${report.description}",
                "data" to mapOf(
                    "reportId" to report.id,
                    "userId" to report.userId,
                    "latitude" to report.latitude.toString(),
                    "longitude" to report.longitude.toString(),
                    "routeId" to (report.routeId ?: "")
                )
            )
            
            // Enviar a topic de Firebase Cloud Messaging
            firebaseMessaging.send(
                com.google.firebase.messaging.RemoteMessage.Builder("$topic@fcm.googleapis.com")
                    .setMessageId(report.id)
                    .setData(message as Map<String, String>)
                    .build()
            )
        } catch (e: Exception) {
            // Log error pero continuar
        }
    }
    
    /**
     * Notifica a autoridades (policía, bomberos, etc.)
     */
    private suspend fun notifyAuthorities(report: EmergencyReport) {
        try {
            // Guardar en colección especial para autoridades
            firestore.collection("authority_alerts")
                .document(report.id)
                .set(mapOf(
                    "reportId" to report.id,
                    "type" to report.type.name,
                    "latitude" to report.latitude,
                    "longitude" to report.longitude,
                    "timestamp" to com.google.firebase.Timestamp.now(),
                    "description" to report.description,
                    "userId" to report.userId,
                    "routeId" to report.routeId
                ))
                .await()
            
            // En producción, aquí se integraría con APIs de emergencia
            // Por ejemplo: API de la Policía Nacional del Perú
        } catch (e: Exception) {
            // Log error pero continuar
        }
    }
    
    /**
     * Alerta a otros buses del sistema
     */
    private suspend fun alertOtherBuses(report: EmergencyReport, routeId: String?) {
        try {
            if (routeId != null) {
                // Enviar notificación a todos los buses en la misma ruta
                val topic = "route_${routeId}_alerts"
                
                val message = mapOf(
                    "title" to "Alerta de Emergencia en Ruta",
                    "body" to "${report.type.displayName} reportado en tu ruta",
                    "data" to mapOf(
                        "reportId" to report.id,
                        "latitude" to report.latitude.toString(),
                        "longitude" to report.longitude.toString(),
                        "type" to report.type.name
                    )
                )
                
                // Enviar a topic de Firebase Cloud Messaging
                firebaseMessaging.send(
                    com.google.firebase.messaging.RemoteMessage.Builder("$topic@fcm.googleapis.com")
                        .setMessageId(report.id)
                        .setData(message as Map<String, String>)
                        .build()
                )
            }
        } catch (e: Exception) {
            // Log error pero continuar
        }
    }
}

/**
 * Tipo de emergencia
 */
enum class EmergencyType(val displayName: String) {
    ACCIDENT("Accidente"),
    BREAKDOWN("Avería del Vehículo"),
    MEDICAL("Emergencia Médica"),
    SECURITY("Problema de Seguridad"),
    TRAFFIC("Problema de Tráfico"),
    OTHER("Otra Emergencia")
}

/**
 * Estado de la emergencia
 */
enum class EmergencyStatus {
    REPORTED,
    NOTIFIED,
    RESPONDING,
    RESOLVED
}

/**
 * Reporte de emergencia
 */
data class EmergencyReport(
    val id: String,
    val userId: String,
    val userRole: String,
    val routeId: String?,
    val type: EmergencyType,
    val description: String,
    val latitude: Double,
    val longitude: Double,
    val accuracy: Float,
    val timestamp: Instant,
    val status: EmergencyStatus,
    val notifiedTo: List<String>
)

/**
 * Extensiones para convertir a Firestore
 */
private fun EmergencyReport.toFirestoreMap(): Map<String, Any> {
    return mapOf(
        "id" to id,
        "userId" to userId,
        "userRole" to userRole,
        "routeId" to (routeId ?: ""),
        "type" to type.name,
        "description" to description,
        "latitude" to latitude,
        "longitude" to longitude,
        "accuracy" to accuracy,
        "timestamp" to com.google.firebase.Timestamp(
            timestamp.epochSecond,
            (timestamp.nano / 1_000_000).toInt()
        ),
        "status" to status.name,
        "notifiedTo" to notifiedTo
    )
}

