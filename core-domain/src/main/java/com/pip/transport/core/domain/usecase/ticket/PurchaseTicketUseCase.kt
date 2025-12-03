package com.pip.transport.core.domain.usecase.ticket

import com.pip.transport.core.domain.model.Ticket
import com.pip.transport.core.domain.repository.TicketRepository
import com.pip.transport.core.domain.repository.RouteRepository
import com.pip.transport.core.domain.repository.PaymentRepository
import javax.inject.Inject

/**
 * Caso de uso para comprar un boleto
 */
class PurchaseTicketUseCase @Inject constructor(
    private val ticketRepository: TicketRepository,
    private val routeRepository: RouteRepository,
    private val paymentRepository: PaymentRepository
) {
    suspend operator fun invoke(
        userId: String,
        routeId: String,
        originStopId: String,
        destinationStopId: String?,
        paymentMethodValue: String
    ): Result<Ticket> {
        return try {
            // Calcular precio del segmento
            val segment = if (destinationStopId != null) {
                routeRepository.calculateRouteSegment(routeId, originStopId, destinationStopId)
                    .getOrThrow()
            } else {
                // Precio completo de la ruta
                val route = routeRepository.getRouteById(routeId).getOrThrow()
                null
            }
            
            val amount = segment?.price ?: routeRepository.getRouteById(routeId).getOrThrow().basePrice
            
            // Procesar pago
            val paymentMethod = when(paymentMethodValue.uppercase()) {
                "YAPE" -> com.pip.transport.core.domain.model.PaymentMethod.YAPE
                "PLIN" -> com.pip.transport.core.domain.model.PaymentMethod.PLIN
                "WALLET" -> com.pip.transport.core.domain.model.PaymentMethod.WALLET
                else -> com.pip.transport.core.domain.model.PaymentMethod.WALLET
            }
            
            val payment = paymentRepository.processPayment(userId, amount, paymentMethod, null)
                .getOrThrow()
            
            // Crear boleto
            val ticket = ticketRepository.purchaseTicket(
                userId = userId,
                routeId = routeId,
                originStopId = originStopId,
                destinationStopId = destinationStopId,
                amount = amount
            ).getOrThrow()
            
            Result.success(ticket)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
