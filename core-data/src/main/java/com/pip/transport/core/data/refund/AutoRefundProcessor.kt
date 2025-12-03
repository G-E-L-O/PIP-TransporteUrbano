package com.pip.transport.core.data.refund

import com.google.firebase.firestore.FirebaseFirestore
import com.pip.transport.core.domain.model.PaymentMethod
import com.pip.transport.core.domain.model.Refund
import com.pip.transport.core.domain.model.RefundReason as DomainRefundReason
import com.pip.transport.core.domain.model.RefundStatus
import com.pip.transport.core.domain.model.Ticket
import com.pip.transport.core.domain.repository.PaymentRepository
import com.pip.transport.core.domain.repository.RouteRepository
import com.pip.transport.core.domain.repository.TicketRepository
import com.pip.transport.core.domain.repository.UserRepository
import kotlinx.coroutines.tasks.await
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

// RefundReason y RefundCalculation están en el mismo paquete, accesibles directamente

/**
 * Procesador de reembolsos automáticos
 * Según documentación: Se devuelve automáticamente
 */
@Singleton
class AutoRefundProcessor @Inject constructor(
    private val refundCalculator: IntelligentRefundCalculator,
    private val paymentRepository: PaymentRepository,
    private val ticketRepository: TicketRepository,
    private val routeRepository: RouteRepository,
    private val userRepository: UserRepository,
    private val firestore: FirebaseFirestore
) {
    
    /**
     * Procesa un reembolso automático
     * 1. Calcula el reembolso
     * 2. Crea el registro de reembolso
     * 3. Procesa el pago de devolución
     * 4. Actualiza el ticket
     */
    suspend fun processAutoRefund(
        ticketId: String,
        actualStopId: String,
        refundReason: RefundReason, // Enum de core-data.refund
        userId: String
    ): Result<Refund> {
        return try {
            // 1. Obtener ticket
            val ticketResult = ticketRepository.getTicket(ticketId)
            val ticket = ticketResult.getOrNull() ?: return Result.failure(
                Exception("Ticket no encontrado: $ticketId")
            )
            
            // 2. Obtener ruta
            val routeResult = routeRepository.getRouteById(ticket.routeId)
            val route = routeResult.getOrNull() ?: return Result.failure(
                Exception("Ruta no encontrada: ${ticket.routeId}")
            )
            
            // 3. Obtener parada actual
            val actualStopResult = routeRepository.getStopById(actualStopId)
            val actualStop = actualStopResult.getOrNull() ?: return Result.failure(
                Exception("Parada no encontrada: $actualStopId")
            )
            
            // 4. Crear segmento GPS actual
            val actualSegment = com.pip.transport.core.data.gps.RouteSegment(
                originStop = ticket.originStop,
                destinationStop = actualStop,
                distanceFromRoute = 0.0,
                isOnRoute = true
            )
            
            // 5. Verificar elegibilidad
            if (!refundCalculator.isRefundEligible(ticket, actualSegment, refundReason)) {
                return Result.failure(Exception("El reembolso no es elegible según las reglas"))
            }
            
            // 6. Calcular reembolso
            val calculation = refundCalculator.calculateRefund(
                ticket = ticket,
                route = route,
                actualSegment = actualSegment,
                refundReason = refundReason
            )
            
            when (calculation) {
                is RefundCalculation.Success -> {
                    // 7. Crear registro de reembolso
                    val refund = createRefundRecord(
                        ticket = ticket,
                        calculation = calculation,
                        actualStop = actualStop,
                        userId = userId
                    )
                    
                    // 8. Procesar devolución según método de pago original
                    val refundResult = processRefundPayment(
                        ticket = ticket,
                        refund = refund,
                        amount = calculation.refundAmount
                    )
                    
                    if (refundResult.isSuccess) {
                        // 9. Actualizar ticket
                        ticketRepository.updateTicketStatus(
                            ticketId = ticketId,
                            status = com.pip.transport.core.domain.model.TicketStatus.REFUNDED
                        )
                        
                        // 10. Actualizar estado del reembolso
                        updateRefundStatus(refund.id, RefundStatus.COMPLETED)
                        
                        Result.success(refund.copy(status = RefundStatus.COMPLETED))
                    } else {
                        // Si el pago falla, marcar como pendiente
                        updateRefundStatus(refund.id, RefundStatus.PENDING)
                        Result.failure(Exception("Error al procesar el pago: ${refundResult.exceptionOrNull()?.message}"))
                    }
                }
                is RefundCalculation.Error -> {
                    Result.failure(Exception(calculation.message))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Crea un registro de reembolso en Firestore
     */
    private suspend fun createRefundRecord(
        ticket: Ticket,
        calculation: RefundCalculation.Success,
        actualStop: com.pip.transport.core.domain.model.Stop,
        userId: String
    ): Refund {
        val refundId = "refund_${System.currentTimeMillis()}_${(1000..9999).random()}"
        
        val refund = Refund(
            id = refundId,
            ticketId = ticket.id,
            userId = userId,
            originalAmount = calculation.originalAmount,
            refundAmount = calculation.refundAmount,
            reason = when (calculation.reason) {
                RefundReason.VEHICLE_BREAKDOWN -> DomainRefundReason.DRIVER_ISSUE
                RefundReason.ROUTE_PROBLEM -> DomainRefundReason.SERVICE_FAILURE
                RefundReason.EARLY_DISEMBARKATION -> DomainRefundReason.PARTIAL_TRIP
                RefundReason.OTHER -> DomainRefundReason.USER_REQUEST
            },
            status = RefundStatus.PENDING,
            requestDate = Instant.now(),
            processedDate = null,
            segmentUsed = com.pip.transport.core.domain.model.RouteSegment(
                routeId = ticket.routeId,
                startStop = ticket.originStop,
                endStop = actualStop,
                distanceKm = calculation.traveledDistance,
                estimatedMinutes = 0,
                price = calculation.refundAmount,
                isInformalZone = false
            ),
            calculationDetails = com.pip.transport.core.domain.model.RefundCalculation(
                originalPrice = calculation.originalAmount,
                distanceTotal = calculation.paidDistance,
                distanceUsed = calculation.traveledDistance,
                percentageUsed = calculation.usagePercentage,
                refundPercentage = 1.0 - calculation.usagePercentage,
                refundAmount = calculation.refundAmount,
                processingFee = calculation.processingFee
            )
        )
        
        // Guardar en Firestore
        try {
            firestore.collection("refunds")
                .document(refundId)
                .set(refund.toFirestoreMap())
                .await()
        } catch (e: Exception) {
            // Log error pero continuar
        }
        
        return refund
    }
    
    /**
     * Procesa el pago de devolución según el método de pago original
     */
    private suspend fun processRefundPayment(
        ticket: Ticket,
        refund: Refund,
        amount: Double
    ): Result<Unit> {
        return try {
            // Obtener método de pago original del ticket
            // Por ahora, intentar devolver al wallet del usuario
            val userResult = userRepository.getUserById(ticket.userId)
            val user = userResult.getOrNull() ?: return Result.failure(
                Exception("Usuario no encontrado")
            )
            
            // Actualizar wallet del usuario
            val updateResult = userRepository.updateWalletBalance(
                userId = ticket.userId,
                amount = amount
            )
            
            if (updateResult.isSuccess) {
                // Registrar el pago de reembolso
                paymentRepository.processPayment(
                    userId = ticket.userId,
                    amount = amount,
                    method = PaymentMethod.WALLET,
                    ticketId = ticket.id
                )
                
                Result.success(Unit)
            } else {
                Result.failure(Exception("Error al actualizar wallet"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Actualiza el estado del reembolso en Firestore
     */
    private suspend fun updateRefundStatus(refundId: String, status: RefundStatus) {
        try {
            firestore.collection("refunds")
                .document(refundId)
                .update(
                    mapOf(
                        "status" to status.name,
                        "processedDate" to com.google.firebase.Timestamp.now()
                    )
                )
                .await()
        } catch (e: Exception) {
            // Log error
        }
    }
}

/**
 * Extensiones para convertir a Firestore
 */
private fun Refund.toFirestoreMap(): Map<String, Any> {
    return mapOf(
        "id" to id,
        "ticketId" to ticketId,
        "userId" to userId,
        "originalAmount" to originalAmount,
        "refundAmount" to refundAmount,
        "reason" to reason.name,
        "status" to status.name,
        "requestDate" to com.google.firebase.Timestamp(
            requestDate.epochSecond,
            (requestDate.nano / 1_000_000).toInt()
        ),
        "processedDate" to (processedDate?.let {
            com.google.firebase.Timestamp(it.epochSecond, (it.nano / 1_000_000).toInt())
        } ?: com.google.firebase.Timestamp.now()),
        "segmentUsed" to (segmentUsed?.let {
            mapOf(
                "routeId" to it.routeId,
                "startStopId" to it.startStop.id,
                "endStopId" to it.endStop.id,
                "distanceKm" to it.distanceKm,
                "price" to it.price
            )
        } ?: mapOf<String, Any>()),
        "calculationDetails" to mapOf(
            "originalPrice" to calculationDetails.originalPrice,
            "distanceTotal" to calculationDetails.distanceTotal,
            "distanceUsed" to calculationDetails.distanceUsed,
            "percentageUsed" to calculationDetails.percentageUsed,
            "refundPercentage" to calculationDetails.refundPercentage,
            "refundAmount" to calculationDetails.refundAmount,
            "processingFee" to calculationDetails.processingFee
        )
    )
}

