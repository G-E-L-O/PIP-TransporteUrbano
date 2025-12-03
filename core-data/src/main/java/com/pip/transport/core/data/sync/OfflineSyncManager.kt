package com.pip.transport.core.data.sync

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.WriteBatch
import com.pip.transport.core.domain.model.Validation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Gestor de sincronización offline
 * Según documentación:
 * - Caché local completo
 * - Sincronización al final del turno
 * - Validación con firmas digitales offline
 */
@Singleton
class OfflineSyncManager @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    
    /**
     * Sincroniza todas las validaciones pendientes
     */
    suspend fun syncPendingValidations(validations: List<Validation>): SyncResult {
        return try {
            if (validations.isEmpty()) {
                return SyncResult.Success(0, "No hay validaciones pendientes")
            }
            
            // Crear batch para escribir múltiples documentos
            val batch = firestore.batch()
            var successCount = 0
            var errorCount = 0
            
            validations.forEach { validation ->
                try {
                    val docRef = firestore.collection("validations")
                        .document(validation.id)
                    
                    batch.set(docRef, validation.toFirestoreMap())
                    successCount++
                } catch (e: Exception) {
                    errorCount++
                }
            }
            
            // Ejecutar batch
            batch.commit().await()
            
            SyncResult.Success(
                syncedCount = successCount,
                message = "Sincronizadas $successCount validaciones. Errores: $errorCount"
            )
        } catch (e: Exception) {
            SyncResult.Error("Error al sincronizar: ${e.message}")
        }
    }
    
    /**
     * Obtiene validaciones pendientes de sincronización
     */
    fun getPendingValidations(shiftId: String): Flow<List<Validation>> = flow {
        // En una implementación real, esto leería de Room Database
        // Por ahora, retornamos lista vacía
        emit(emptyList())
    }
    
    /**
     * Marca una validación como sincronizada
     */
    suspend fun markAsSynced(validationId: String) {
        try {
            firestore.collection("validations")
                .document(validationId)
                .update("syncedAt", com.google.firebase.Timestamp.now())
                .await()
        } catch (e: Exception) {
            // Log error
        }
    }
    
    /**
     * Sincroniza al final del turno
     */
    suspend fun syncShiftEnd(shiftId: String): SyncResult {
        return try {
            val pendingValidations = getPendingValidations(shiftId)
            var allValidations = emptyList<Validation>()
            
            pendingValidations.collect { validations ->
                allValidations = validations
            }
            
            syncPendingValidations(allValidations)
        } catch (e: Exception) {
            SyncResult.Error("Error al sincronizar turno: ${e.message}")
        }
    }
}

/**
 * Resultado de sincronización
 */
sealed class SyncResult {
    data class Success(
        val syncedCount: Int,
        val message: String
    ) : SyncResult()
    
    data class Error(val message: String) : SyncResult()
}

/**
 * Extensiones para convertir Validation a Firestore
 */
private fun Validation.toFirestoreMap(): Map<String, Any> {
    return mapOf(
        "id" to id,
        "ticketId" to ticketId,
        "validatorId" to validatorId,
        "validatorType" to validatorType.name,
        "method" to method.name,
        "timestamp" to com.google.firebase.Timestamp(
            timestamp.epochSecond,
            (timestamp.nano / 1_000_000).toInt()
        ),
        "location" to mapOf(
            "latitude" to location.latitude,
            "longitude" to location.longitude,
            "accuracy" to location.accuracy,
            "timestamp" to com.google.firebase.Timestamp(
                location.timestamp.epochSecond,
                (location.timestamp.nano / 1_000_000).toInt()
            ),
            "provider" to location.provider
        ),
        "stopId" to (stopId ?: ""),
        "routeId" to routeId,
        "result" to result.name,
        "fraudScore" to fraudScore,
        "isOffline" to isOffline,
        "syncedAt" to (syncedAt?.let {
            com.google.firebase.Timestamp(it.epochSecond, (it.nano / 1_000_000).toInt())
        } ?: com.google.firebase.Timestamp.now()),
        "deviceInfo" to mapOf(
            "deviceId" to deviceInfo.deviceId,
            "model" to deviceInfo.model,
            "osVersion" to deviceInfo.osVersion,
            "appVersion" to deviceInfo.appVersion
        )
    )
}

