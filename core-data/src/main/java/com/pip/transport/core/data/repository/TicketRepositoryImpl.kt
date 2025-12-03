package com.pip.transport.core.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.pip.transport.core.domain.model.Stop
import com.pip.transport.core.domain.model.Ticket
import com.pip.transport.core.domain.model.TicketStatus
import com.pip.transport.core.domain.repository.RouteRepository
import com.pip.transport.core.domain.repository.TicketRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.tasks.await
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementación de TicketRepository con Firestore
 */
@Singleton
class TicketRepositoryImpl @Inject constructor(
    private val routeRepository: RouteRepository,
    private val firestore: FirebaseFirestore
) : TicketRepository {
    
    // Cache local para fallback si Firestore no está disponible
    private val mockTickets = mutableListOf<Ticket>()
    
    override suspend fun purchaseTicket(
        userId: String,
        routeId: String,
        originStopId: String,
        destinationStopId: String?,
        amount: Double
    ): Result<Ticket> {
        // Obtener paradas desde el repositorio
        val originStopResult = routeRepository.getStopById(originStopId)
        val originStop = originStopResult.getOrNull() ?: return Result.failure(
            Exception("Parada de origen no encontrada: $originStopId")
        )
        
        val destinationStop = destinationStopId?.let { destId ->
            routeRepository.getStopById(destId).getOrNull()
        }
        
        // Crear ticket mock para pruebas
        val ticketId = "ticket_${System.currentTimeMillis()}"
        val offlineCode = generateMockOfflineCode()
        val qrData = "QR_${ticketId}_${System.currentTimeMillis()}"
        val nfcToken = "NFC_${ticketId}_${System.currentTimeMillis()}"
        val signature = "SIG_${ticketId}_${System.currentTimeMillis()}"
        
        val ticket = Ticket(
            id = ticketId,
            userId = userId,
            routeId = routeId,
            amount = amount,
            purchaseDate = Instant.now(),
            expirationDate = Instant.now().plusSeconds(3600), // Válido por 1 hora
            status = TicketStatus.ACTIVE,
            qrData = qrData,
            nfcToken = nfcToken,
            offlineCode = offlineCode,
            originStop = originStop,
            destinationStop = destinationStop,
            actualStopValidated = null,
            validationDate = null,
            validatedBy = null,
            signature = signature
        )
        
        // Guardar en Firestore
        try {
            firestore.collection("tickets")
                .document(ticketId)
                .set(ticket.toFirestoreMap())
                .await()
        } catch (e: Exception) {
            // Si Firestore falla, usar cache local como fallback
            mockTickets.add(ticket)
            // Continuar con éxito usando cache local
        }
        
        return Result.success(ticket)
    }
    
    override suspend fun getTicket(ticketId: String): Result<Ticket> {
        return try {
            // Intentar cargar desde Firestore
            val document = firestore.collection("tickets")
                .document(ticketId)
                .get()
                .await()
            
            if (document.exists()) {
                val ticket = document.toTicket(routeRepository)
                Result.success(ticket)
            } else {
                // Fallback a cache local
                val ticket = mockTickets.find { it.id == ticketId }
                if (ticket != null) {
                    Result.success(ticket)
                } else {
                    Result.failure(Exception("Ticket no encontrado"))
                }
            }
        } catch (e: Exception) {
            // Fallback a cache local
            val ticket = mockTickets.find { it.id == ticketId }
            if (ticket != null) {
                Result.success(ticket)
            } else {
                Result.failure(Exception("Error al cargar ticket: ${e.message}"))
            }
        }
    }
    
    override fun getActiveTickets(userId: String): Flow<List<Ticket>> {
        return flow {
            try {
                val snapshot = firestore.collection("tickets")
                    .whereEqualTo("userId", userId)
                    .whereEqualTo("status", TicketStatus.ACTIVE.name)
                    .orderBy("purchaseDate", Query.Direction.DESCENDING)
                    .get()
                    .await()
                
                val tickets = snapshot.documents.mapNotNull { doc ->
                    try {
                        doc.toTicket(routeRepository)
                    } catch (e: Exception) {
                        null
                    }
                }
                emit(tickets)
            } catch (e: Exception) {
                // Fallback a cache local
                val userTickets = mockTickets.filter { 
                    it.userId == userId && it.status == TicketStatus.ACTIVE 
                }
                emit(userTickets)
            }
        }
    }
    
    private fun generateMockOfflineCode(): String {
        // Generar código de 6 dígitos aleatorio
        return (100000..999999).random().toString()
    }
    
    override fun getTicketHistory(userId: String, limit: Int): Flow<List<Ticket>> {
        return flow {
            try {
                val snapshot = firestore.collection("tickets")
                    .whereEqualTo("userId", userId)
                    .orderBy("purchaseDate", Query.Direction.DESCENDING)
                    .limit(limit.toLong())
                    .get()
                    .await()
                
                val tickets = snapshot.documents.mapNotNull { doc ->
                    try {
                        doc.toTicket(routeRepository)
                    } catch (e: Exception) {
                        null
                    }
                }
                emit(tickets)
            } catch (e: Exception) {
                // Fallback a cache local
                val history = mockTickets
                    .filter { it.userId == userId }
                    .sortedByDescending { it.purchaseDate }
                    .take(limit)
                emit(history)
            }
        }
    }
    
    override suspend fun validateTicket(
        ticketId: String,
        validatorId: String,
        stopId: String,
        latitude: Double,
        longitude: Double
    ): Result<Ticket> {
        return try {
            val stopResult = routeRepository.getStopById(stopId)
            val stop = stopResult.getOrNull() ?: return Result.failure(Exception("Parada no encontrada"))
            
            val ticketResult = getTicket(ticketId)
            val ticket = ticketResult.getOrNull() ?: return Result.failure(Exception("Ticket no encontrado"))
            
            val updatedTicket = ticket.copy(
                status = TicketStatus.VALIDATED,
                actualStopValidated = stop,
                validationDate = Instant.now(),
                validatedBy = validatorId
            )
            
            // Actualizar en Firestore
            firestore.collection("tickets")
                .document(ticketId)
                .update(
                    "status", TicketStatus.VALIDATED.name,
                    "actualStopValidated", stop.id,
                    "validationDate", com.google.firebase.Timestamp.now(),
                    "validatedBy", validatorId
                )
                .await()
            
            Result.success(updatedTicket)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun updateTicketStatus(ticketId: String, status: TicketStatus): Result<Unit> {
        return try {
            firestore.collection("tickets")
                .document(ticketId)
                .update("status", status.name)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun generateDynamicQR(ticketId: String): Result<String> {
        return Result.failure(Exception("Not implemented yet"))
    }
    
    override suspend fun generateOfflineCode(ticketId: String): Result<String> {
        return Result.failure(Exception("Not implemented yet"))
    }
    
    override suspend fun syncOfflineTickets(): Result<Int> {
        return Result.success(0)
    }
    
    override suspend fun verifyTicketValidity(ticketId: String, qrData: String): Result<Boolean> {
        return try {
            val ticketResult = getTicket(ticketId)
            val ticket = ticketResult.getOrNull() ?: return Result.success(false)
            
            // Verificar que el QR data coincida y el ticket esté activo
            val isValid = ticket.qrData == qrData && 
                         ticket.status == TicketStatus.ACTIVE &&
                         ticket.expirationDate.isAfter(Instant.now())
            
            Result.success(isValid)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Convertir DocumentSnapshot a Ticket
     */
    private suspend fun com.google.firebase.firestore.DocumentSnapshot.toTicket(
        routeRepository: RouteRepository
    ): Ticket {
        val originStopId = getString("originStopId") ?: ""
        val destinationStopId = getString("destinationStopId")
        val actualStopValidatedId = getString("actualStopValidatedId")
        
        val originStop = routeRepository.getStopById(originStopId).getOrNull()
            ?: throw Exception("Parada de origen no encontrada")
        
        val destinationStop = destinationStopId?.let { 
            routeRepository.getStopById(it).getOrNull() 
        }
        
        val actualStopValidated = actualStopValidatedId?.let {
            routeRepository.getStopById(it).getOrNull()
        }
        
        val validationDate = getTimestamp("validationDate")?.let {
            Instant.ofEpochSecond(it.seconds)
        }
        
        val refundDate = getTimestamp("refundDate")?.let {
            Instant.ofEpochSecond(it.seconds)
        }
        
        return Ticket(
            id = id,
            userId = getString("userId") ?: "",
            routeId = getString("routeId") ?: "",
            amount = getDouble("amount") ?: 0.0,
            purchaseDate = getTimestamp("purchaseDate")?.let {
                Instant.ofEpochSecond(it.seconds)
            } ?: Instant.now(),
            expirationDate = getTimestamp("expirationDate")?.let {
                Instant.ofEpochSecond(it.seconds)
            } ?: Instant.now(),
            status = TicketStatus.valueOf(getString("status") ?: "ACTIVE"),
            qrData = getString("qrData") ?: "",
            nfcToken = getString("nfcToken") ?: "",
            offlineCode = getString("offlineCode") ?: "",
            originStop = originStop,
            destinationStop = destinationStop,
            actualStopValidated = actualStopValidated,
            validationDate = validationDate,
            validatedBy = getString("validatedBy"),
            refundAmount = getDouble("refundAmount") ?: 0.0,
            refundDate = refundDate,
            isOfflineGenerated = getBoolean("isOfflineGenerated") ?: false,
            signature = getString("signature") ?: ""
        )
    }
    
    /**
     * Convertir Ticket a Map para Firestore
     */
    private fun Ticket.toFirestoreMap(): Map<String, Any> {
        return mapOf(
            "userId" to userId,
            "routeId" to routeId,
            "amount" to amount,
            "purchaseDate" to com.google.firebase.Timestamp(
                purchaseDate.epochSecond,
                (purchaseDate.nano / 1_000_000).toInt()
            ),
            "expirationDate" to com.google.firebase.Timestamp(
                expirationDate.epochSecond,
                (expirationDate.nano / 1_000_000).toInt()
            ),
            "status" to status.name,
            "qrData" to qrData,
            "nfcToken" to nfcToken,
            "offlineCode" to offlineCode,
            "originStopId" to originStop.id,
            "destinationStopId" to (destinationStop?.id ?: ""),
            "actualStopValidatedId" to (actualStopValidated?.id ?: ""),
            "validationDate" to (validationDate?.let {
                com.google.firebase.Timestamp(it.epochSecond, (it.nano / 1_000_000).toInt())
            } ?: com.google.firebase.Timestamp(0, 0)),
            "validatedBy" to (validatedBy ?: ""),
            "refundAmount" to refundAmount,
            "refundDate" to (refundDate?.let {
                com.google.firebase.Timestamp(it.epochSecond, (it.nano / 1_000_000).toInt())
            } ?: com.google.firebase.Timestamp(0, 0)),
            "isOfflineGenerated" to isOfflineGenerated,
            "signature" to signature
        )
    }
}

