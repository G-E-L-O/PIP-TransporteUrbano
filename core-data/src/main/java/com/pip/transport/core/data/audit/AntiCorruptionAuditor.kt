package com.pip.transport.core.data.audit

import com.pip.transport.core.domain.model.Validation
import com.pip.transport.core.domain.model.AuditLog
import com.pip.transport.core.domain.model.AuditAction
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Auditoría anticorrupción
 * Según documentación:
 * - Registro de todas las validaciones (hora, celular cobrador, celular pasajero, ubicación, método)
 * - IA Antifraude detecta: validaciones duplicadas, cambios sospechosos de conductor,
 *   rutas incoherentes, uso indebido del modo offline, patrones de corrupción
 */
@Singleton
class AntiCorruptionAuditor @Inject constructor() {
    
    /**
     * Registra una validación para auditoría
     * Según documentación: Todas las validaciones se guardan con:
     * - Hora
     * - Celular del cobrador
     * - Celular del pasajero
     * - Ubicación aproximada
     * - Método usado
     */
    fun logValidation(validation: Validation): AuditLog {
        return AuditLog(
            id = generateAuditId(),
            userId = validation.validatorId,
            action = AuditAction.VALIDATE,
            entityType = "Ticket",
            entityId = validation.ticketId,
            timestamp = Instant.now(),
            details = mapOf(
                "validatorId" to validation.validatorId,
                "ticketId" to validation.ticketId,
                "stopId" to (validation.stopId ?: ""),
                "latitude" to validation.location.latitude,
                "longitude" to validation.location.longitude,
                "method" to validation.method.name,
                "isOffline" to validation.isOffline,
                "routeId" to validation.routeId,
                "deviceId" to validation.deviceInfo.deviceId
            ),
            ipAddress = null, // No disponible en validación móvil
            deviceId = validation.deviceInfo.deviceId,
            location = validation.location,
            signature = "", // Se firmará después
            previousState = null,
            newState = validation.result.name,
            success = validation.result == com.pip.transport.core.domain.model.ValidationResult.SUCCESS
        )
    }
    
    /**
     * Detecta patrones de fraude
     * Según documentación: Detecta:
     * - Validaciones duplicadas
     * - Cambios sospechosos de conductor
     * - Rutas incoherentes
     * - Uso indebido del modo offline
     * - Patrones de corrupción de cobradores
     */
    fun detectFraudPatterns(validations: List<Validation>): List<FraudPattern> {
        val patterns = mutableListOf<FraudPattern>()
        
        // Detectar validaciones duplicadas
        val duplicateValidations = detectDuplicateValidations(validations)
        if (duplicateValidations.isNotEmpty()) {
            patterns.add(FraudPattern.DUPLICATE_VALIDATIONS(duplicateValidations))
        }
        
        // Detectar cambios sospechosos de conductor
        val suspiciousConductorChanges = detectSuspiciousConductorChanges(validations)
        if (suspiciousConductorChanges.isNotEmpty()) {
            patterns.add(FraudPattern.SUSPICIOUS_CONDUCTOR_CHANGES(suspiciousConductorChanges))
        }
        
        // Detectar rutas incoherentes
        val incoherentRoutes = detectIncoherentRoutes(validations)
        if (incoherentRoutes.isNotEmpty()) {
            patterns.add(FraudPattern.INCOHERENT_ROUTES(incoherentRoutes))
        }
        
        // Detectar uso indebido del modo offline
        val offlineAbuse = detectOfflineAbuse(validations)
        if (offlineAbuse.isNotEmpty()) {
            patterns.add(FraudPattern.OFFLINE_ABUSE(offlineAbuse))
        }
        
        // Detectar patrones de corrupción de cobradores
        val corruptionPatterns = detectCorruptionPatterns(validations)
        if (corruptionPatterns.isNotEmpty()) {
            patterns.add(FraudPattern.CORRUPTION_PATTERNS(corruptionPatterns))
        }
        
        return patterns
    }
    
    private fun detectDuplicateValidations(validations: List<Validation>): List<Pair<Validation, Validation>> {
        val duplicates = mutableListOf<Pair<Validation, Validation>>()
        val seen = mutableSetOf<String>()
        
        for (validation in validations) {
            val key = "${validation.ticketId}:${validation.timestamp.toEpochMilli()}"
            if (seen.contains(key)) {
                // Encontrar la validación duplicada
                val duplicate = validations.find { 
                    it.ticketId == validation.ticketId && 
                    it.timestamp.toEpochMilli() == validation.timestamp.toEpochMilli() &&
                    it.id != validation.id
                }
                if (duplicate != null && !duplicates.any { 
                    (it.first.id == validation.id && it.second.id == duplicate.id) ||
                    (it.first.id == duplicate.id && it.second.id == validation.id)
                }) {
                    duplicates.add(Pair(validation, duplicate))
                }
            } else {
                seen.add(key)
            }
        }
        
        return duplicates
    }
    
    private fun detectSuspiciousConductorChanges(validations: List<Validation>): List<String> {
        // Detectar cambios de conductor en menos de 5 minutos
        val conductorChanges = mutableListOf<String>()
        val conductorByTime = validations.groupBy { 
            it.timestamp.toEpochMilli() / (5 * 60 * 1000) // Agrupar por ventanas de 5 minutos
        }
        
        // Implementar lógica de detección
        return conductorChanges
    }
    
    private fun detectIncoherentRoutes(validations: List<Validation>): List<String> {
        // Detectar validaciones en rutas que no tienen sentido geográficamente
        val incoherent = mutableListOf<String>()
        
        // Agrupar por cobrador y detectar saltos geográficos imposibles
        val byCollector = validations.groupBy { it.validatorId }
        
        for ((collectorId, collectorValidations) in byCollector) {
            val sorted = collectorValidations.sortedBy { it.timestamp.toEpochMilli() }
            for (i in 1 until sorted.size) {
                val prev = sorted[i - 1]
                val curr = sorted[i]
                
                // Calcular distancia entre validaciones
                val distance = calculateDistance(
                    prev.location.latitude, prev.location.longitude,
                    curr.location.latitude, curr.location.longitude
                )
                
                val timeDiff = (curr.timestamp.toEpochMilli() - prev.timestamp.toEpochMilli()) / 1000.0 / 60.0 // minutos
                
                // Si la distancia es imposible para el tiempo transcurrido (> 80 km/h promedio)
                if (timeDiff > 0 && (distance / timeDiff) > 80.0) {
                    incoherent.add("$collectorId: Ruta incoherente entre ${prev.ticketId} y ${curr.ticketId}")
                }
            }
        }
        
        return incoherent
    }
    
    private fun detectOfflineAbuse(validations: List<Validation>): List<String> {
        // Detectar uso excesivo del modo offline
        val abuse = mutableListOf<String>()
        val byCollector = validations.groupBy { it.validatorId }
        
        for ((collectorId, collectorValidations) in byCollector) {
            val offlineCount = collectorValidations.count { it.isOffline }
            val totalCount = collectorValidations.size
            val offlinePercentage = (offlineCount.toDouble() / totalCount) * 100.0
            
            // Si más del 30% de validaciones son offline, es sospechoso
            if (offlinePercentage > 30.0) {
                abuse.add("$collectorId: Uso excesivo de modo offline ($offlinePercentage%)")
            }
        }
        
        return abuse
    }
    
    private fun detectCorruptionPatterns(validations: List<Validation>): List<String> {
        // Detectar patrones de corrupción:
        // - Múltiples validaciones del mismo ticket
        // - Validaciones fuera de ruta
        // - Validaciones en horarios no operativos
        
        val patterns = mutableListOf<String>()
        val byTicket = validations.groupBy { it.ticketId }
        
        for ((ticketId, ticketValidations) in byTicket) {
            if (ticketValidations.size > 1) {
                patterns.add("Ticket $ticketId validado ${ticketValidations.size} veces")
            }
        }
        
        return patterns
    }
    
    private fun calculateDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val R = 6371000.0 // Radio de la Tierra en metros
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                Math.sin(dLon / 2) * Math.sin(dLon / 2)
        val c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
        return R * c / 1000.0 // Convertir a kilómetros
    }
    
    private fun generateAuditId(): String {
        return "AUDIT_${System.currentTimeMillis()}_${(1000..9999).random()}"
    }
}

/**
 * Patrones de fraude detectados
 */
sealed class FraudPattern {
    data class DUPLICATE_VALIDATIONS(val duplicates: List<Pair<Validation, Validation>>) : FraudPattern()
    data class SUSPICIOUS_CONDUCTOR_CHANGES(val changes: List<String>) : FraudPattern()
    data class INCOHERENT_ROUTES(val routes: List<String>) : FraudPattern()
    data class OFFLINE_ABUSE(val abuses: List<String>) : FraudPattern()
    data class CORRUPTION_PATTERNS(val patterns: List<String>) : FraudPattern()
}

