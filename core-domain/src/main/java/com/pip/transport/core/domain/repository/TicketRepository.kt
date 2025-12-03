package com.pip.transport.core.domain.repository

import com.pip.transport.core.domain.model.Ticket
import com.pip.transport.core.domain.model.TicketStatus
import kotlinx.coroutines.flow.Flow

/**
 * Repositorio para operaciones de boletos
 */
interface TicketRepository {
    
    /**
     * Compra un nuevo boleto
     */
    suspend fun purchaseTicket(
        userId: String,
        routeId: String,
        originStopId: String,
        destinationStopId: String?,
        amount: Double
    ): Result<Ticket>
    
    /**
     * Obtiene un boleto por ID
     */
    suspend fun getTicket(ticketId: String): Result<Ticket>
    
    /**
     * Obtiene boletos activos del usuario
     */
    fun getActiveTickets(userId: String): Flow<List<Ticket>>
    
    /**
     * Obtiene historial de boletos
     */
    fun getTicketHistory(userId: String, limit: Int = 50): Flow<List<Ticket>>
    
    /**
     * Valida un boleto
     */
    suspend fun validateTicket(
        ticketId: String,
        validatorId: String,
        stopId: String,
        latitude: Double,
        longitude: Double
    ): Result<Ticket>
    
    /**
     * Actualiza el estado de un boleto
     */
    suspend fun updateTicketStatus(ticketId: String, status: TicketStatus): Result<Unit>
    
    /**
     * Genera código QR dinámico
     */
    suspend fun generateDynamicQR(ticketId: String): Result<String>
    
    /**
     * Genera código offline
     */
    suspend fun generateOfflineCode(ticketId: String): Result<String>
    
    /**
     * Sincroniza boletos offline
     */
    suspend fun syncOfflineTickets(): Result<Int>
    
    /**
     * Verifica validez del boleto
     */
    suspend fun verifyTicketValidity(ticketId: String, qrData: String): Result<Boolean>
}
