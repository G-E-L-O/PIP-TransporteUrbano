package com.pip.transport.core.data.passengers

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.pip.transport.core.domain.model.TicketStatus
import com.pip.transport.core.domain.repository.RouteRepository
import com.pip.transport.core.domain.repository.TicketRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Gestor de pasajeros esperando
 * Según documentación: El conductor ve puntos donde hay pasajeros con boleto activo
 */
@Singleton
class WaitingPassengersManager @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val ticketRepository: TicketRepository,
    private val routeRepository: RouteRepository
) {
    
    /**
     * Obtiene pasajeros esperando en una ruta específica
     */
    fun getWaitingPassengersByRoute(routeId: String): Flow<List<WaitingPassenger>> = flow {
        try {
            // Obtener todos los boletos activos para esta ruta
            val tickets = firestore.collection("tickets")
                .whereEqualTo("routeId", routeId)
                .whereEqualTo("status", TicketStatus.ACTIVE.name)
                .get()
                .await()
            
            // Agrupar por parada
            val passengersByStop = tickets.documents
                .mapNotNull { doc ->
                    try {
                        val stopId = doc.getString("originStopId") ?: return@mapNotNull null
                        val userId = doc.getString("userId") ?: return@mapNotNull null
                        val ticketId = doc.id
                        
                        Triple(stopId, userId, ticketId)
                    } catch (e: Exception) {
                        null
                    }
                }
                .groupBy { it.first } // Agrupar por stopId
            
            // Obtener información de paradas y crear lista de pasajeros esperando
            val waitingPassengers = passengersByStop.mapNotNull { (stopId, passengers) ->
                try {
                    val stopResult = routeRepository.getStopById(stopId)
                    val stop = stopResult.getOrNull() ?: return@mapNotNull null
                    
                    WaitingPassenger(
                        stopId = stopId,
                        stopName = stop.name,
                        latitude = stop.latitude,
                        longitude = stop.longitude,
                        count = passengers.size,
                        distanceKm = 0.0, // Se calculará después si se necesita
                        ticketIds = passengers.map { it.third }
                    )
                } catch (e: Exception) {
                    null
                }
            }
            
            emit(waitingPassengers)
        } catch (e: Exception) {
            emit(emptyList())
        }
    }
    
    /**
     * Obtiene pasajeros esperando cerca de una ubicación
     */
    fun getWaitingPassengersNearby(
        routeId: String,
        latitude: Double,
        longitude: Double,
        radiusKm: Double = 5.0
    ): Flow<List<WaitingPassenger>> = flow {
        try {
            val allPassengers = getWaitingPassengersByRoute(routeId)
            
            allPassengers.collect { passengers ->
                val nearbyPassengers = passengers.mapNotNull { passenger ->
                    val distance = calculateDistance(
                        latitude, longitude,
                        passenger.latitude, passenger.longitude
                    )
                    
                    if (distance <= radiusKm) {
                        passenger.copy(distanceKm = distance)
                    } else {
                        null
                    }
                }
                
                emit(nearbyPassengers.sortedBy { it.distanceKm })
            }
        } catch (e: Exception) {
            emit(emptyList())
        }
    }
    
    /**
     * Obtiene todos los pasajeros esperando (todas las rutas)
     */
    fun getAllWaitingPassengers(): Flow<List<WaitingPassenger>> = flow {
        try {
            // Obtener todas las rutas activas
            val routes = routeRepository.getAllRoutes()
            
            routes.collect { routeList ->
                val allPassengers = mutableListOf<WaitingPassenger>()
                
                routeList.forEach { route ->
                    getWaitingPassengersByRoute(route.id).collect { passengers ->
                        allPassengers.addAll(passengers)
                    }
                }
                
                emit(allPassengers)
            }
        } catch (e: Exception) {
            emit(emptyList())
        }
    }
    
    /**
     * Calcula distancia entre dos puntos (Haversine)
     */
    private fun calculateDistance(
        lat1: Double, lon1: Double,
        lat2: Double, lon2: Double
    ): Double {
        val R = 6371.0 // Radio de la Tierra en kilómetros
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                Math.sin(dLon / 2) * Math.sin(dLon / 2)
        val c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
        return R * c
    }
}

/**
 * Pasajero esperando en una parada
 */
data class WaitingPassenger(
    val stopId: String,
    val stopName: String,
    val latitude: Double,
    val longitude: Double,
    val count: Int,
    val distanceKm: Double,
    val ticketIds: List<String> = emptyList()
)

