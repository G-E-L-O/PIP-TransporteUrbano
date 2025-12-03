package com.pip.transport.core.data.refund

import com.pip.transport.core.domain.model.Ticket
import com.pip.transport.core.domain.model.Route
import com.pip.transport.core.data.gps.RouteSegment as GPSRouteSegment
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Calculador de reembolsos inteligentes
 * Según documentación:
 * - Si el pasajero se baja antes por avería o problema
 * - GPS detecta tramo no usado
 * - Se calcula devolución proporcional
 * - Se devuelve automáticamente
 */
@Singleton
class IntelligentRefundCalculator @Inject constructor() {
    
    /**
     * Calcula reembolso basado en tramo recorrido vs tramo pagado
     */
    fun calculateRefund(
        ticket: Ticket,
        route: Route,
        actualSegment: GPSRouteSegment,
        refundReason: RefundReason
    ): RefundCalculation {
        // Obtener segmento original pagado
        val paidSegment = findPaidSegment(ticket, route)
        
        if (paidSegment == null) {
            return RefundCalculation.Error("No se pudo determinar el segmento pagado")
        }
        
        // Calcular distancia recorrida vs distancia pagada
        val paidDistance = calculateSegmentDistance(paidSegment)
        val traveledDistance = calculateSegmentDistance(actualSegment)
        
        // Calcular porcentaje usado
        val usagePercentage = if (paidDistance > 0) {
            (traveledDistance / paidDistance).coerceIn(0.0, 1.0)
        } else {
            0.0
        }
        
        // Calcular reembolso proporcional
        val unusedPercentage = 1.0 - usagePercentage
        val refundAmount = ticket.amount * unusedPercentage
        
        // Aplicar tarifa de procesamiento según documentación (2.5%)
        val processingFee = refundAmount * 0.025
        val finalRefund = refundAmount - processingFee
        
        return RefundCalculation.Success(
            originalAmount = ticket.amount,
            traveledDistance = traveledDistance,
            paidDistance = paidDistance,
            usagePercentage = usagePercentage,
            refundAmount = finalRefund,
            processingFee = processingFee,
            reason = refundReason
        )
    }
    
    /**
     * Determina si un reembolso es válido según las reglas
     */
    fun isRefundEligible(
        ticket: Ticket,
        actualSegment: GPSRouteSegment,
        refundReason: RefundReason
    ): Boolean {
        // Reembolsos válidos según documentación:
        // - Avería del vehículo
        // - Problema en la ruta
        // - Pasajero se baja antes del destino
        
        return when (refundReason) {
            RefundReason.VEHICLE_BREAKDOWN -> true
            RefundReason.ROUTE_PROBLEM -> true
            RefundReason.EARLY_DISEMBARKATION -> {
                // Verificar que no haya usado más del 80% del tramo
                val usagePercentage = calculateUsagePercentage(ticket, actualSegment)
                usagePercentage < 0.8
            }
            RefundReason.OTHER -> false // Requiere revisión manual
        }
    }
    
    private fun findPaidSegment(ticket: Ticket, route: Route): GPSRouteSegment? {
        val originStop = route.stops.find { it.id == ticket.originStop.id }
        val destinationStop = ticket.destinationStop?.let { 
            route.stops.find { it.id == it.id }
        }
        
        return if (originStop != null && destinationStop != null) {
            // Calcular distancia y precio del segmento
            val distance = calculateDistance(
                originStop.latitude, originStop.longitude,
                destinationStop.latitude, destinationStop.longitude
            )
            
            GPSRouteSegment(
                originStop = originStop,
                destinationStop = destinationStop,
                distanceFromRoute = 0.0,
                isOnRoute = true
            )
        } else {
            null
        }
    }
    
    private fun calculateSegmentDistance(segment: GPSRouteSegment): Double {
        return calculateDistance(
            segment.originStop.latitude, segment.originStop.longitude,
            segment.destinationStop.latitude, segment.destinationStop.longitude
        )
    }
    
    private fun calculateDistance(
        lat1: Double, lon1: Double,
        lat2: Double, lon2: Double
    ): Double {
        // Fórmula de Haversine para calcular distancia entre dos puntos
        val R = 6371000.0 // Radio de la Tierra en metros
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                Math.sin(dLon / 2) * Math.sin(dLon / 2)
        val c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
        return R * c / 1000.0 // Convertir a kilómetros
    }
    
    private fun calculateUsagePercentage(ticket: Ticket, actualSegment: GPSRouteSegment): Double {
        // Simplificado - en implementación real calcularía basado en GPS
        return 0.5 // 50% usado por defecto
    }
}

/**
 * Razón del reembolso
 */
enum class RefundReason {
    VEHICLE_BREAKDOWN,      // Avería del vehículo
    ROUTE_PROBLEM,          // Problema en la ruta
    EARLY_DISEMBARKATION,   // Pasajero se baja antes
    OTHER                   // Otra razón (requiere revisión)
}

/**
 * Resultado del cálculo de reembolso
 */
sealed class RefundCalculation {
    data class Success(
        val originalAmount: Double,
        val traveledDistance: Double,
        val paidDistance: Double,
        val usagePercentage: Double,
        val refundAmount: Double,
        val processingFee: Double,
        val reason: RefundReason
    ) : RefundCalculation()
    
    data class Error(val message: String) : RefundCalculation()
}

