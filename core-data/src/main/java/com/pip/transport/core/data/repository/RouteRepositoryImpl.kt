package com.pip.transport.core.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.pip.transport.core.domain.model.Route
import com.pip.transport.core.domain.model.RouteSegment
import com.pip.transport.core.domain.model.Stop
import com.pip.transport.core.domain.repository.RouteRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.tasks.await
import java.time.LocalTime
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementación de RouteRepository con Firestore
 */
@Singleton
class RouteRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : RouteRepository {
    
    // Datos mock para pruebas
    private val mockStops = listOf(
        Stop(
            id = "stop1",
            name = "Paradero Centro",
            latitude = -12.0464,
            longitude = -77.0428,
            routeId = "route1",
            sequence = 1,
            isInformalZone = false
        ),
        Stop(
            id = "stop2",
            name = "Paradero San Isidro",
            latitude = -12.0983,
            longitude = -77.0300,
            routeId = "route1",
            sequence = 2,
            isInformalZone = false
        ),
        Stop(
            id = "stop3",
            name = "Paradero Miraflores",
            latitude = -12.1224,
            longitude = -77.0300,
            routeId = "route1",
            sequence = 3,
            isInformalZone = true
        )
    )
    
    private val mockRoutes = listOf(
        Route(
            id = "route1",
            name = "Ruta Centro - Miraflores",
            code = "R001",
            description = "Ruta principal del centro a Miraflores",
            stops = mockStops,
            basePrice = 2.50,
            pricePerKm = 0.50,
            estimatedDurationMinutes = 45,
            operatingHours = com.pip.transport.core.domain.model.OperatingHours(
                startTime = LocalTime.of(5, 0),
                endTime = LocalTime.of(23, 0),
                daysOfWeek = listOf(1, 2, 3, 4, 5, 6, 7)
            ),
            isActive = true,
            distanceKm = 12.5,
            vehicleType = com.pip.transport.core.domain.model.VehicleType.BUS,
            maxCapacity = 50
        )
    )
    
    override fun getAllRoutes(): Flow<List<Route>> {
        return flow {
            try {
                val snapshot = firestore.collection("routes")
                    .get()
                    .await()
                
                val routes = snapshot.documents.mapNotNull { doc ->
                    try {
                        doc.toRoute()
                    } catch (e: Exception) {
                        null
                    }
                }
                emit(if (routes.isNotEmpty()) routes else mockRoutes)
            } catch (e: Exception) {
                // Fallback a datos mock
                emit(mockRoutes)
            }
        }
    }
    
    override suspend fun getRouteById(routeId: String): Result<Route> {
        return try {
            val document = firestore.collection("routes")
                .document(routeId)
                .get()
                .await()
            
            if (document.exists()) {
                Result.success(document.toRoute())
            } else {
                // Fallback a mock
                val route = mockRoutes.find { it.id == routeId }
                if (route != null) {
                    Result.success(route)
                } else {
                    Result.failure(Exception("Ruta no encontrada"))
                }
            }
        } catch (e: Exception) {
            // Fallback a mock
            val route = mockRoutes.find { it.id == routeId }
            if (route != null) {
                Result.success(route)
            } else {
                Result.failure(Exception("Error al cargar ruta: ${e.message}"))
            }
        }
    }
    
    override fun getActiveRoutes(): Flow<List<Route>> {
        return flow {
            try {
                val snapshot = firestore.collection("routes")
                    .whereEqualTo("isActive", true)
                    .get()
                    .await()
                
                val routes = snapshot.documents.mapNotNull { doc ->
                    try {
                        doc.toRoute()
                    } catch (e: Exception) {
                        null
                    }
                }
                emit(if (routes.isNotEmpty()) routes else mockRoutes.filter { it.isActive })
            } catch (e: Exception) {
                // Fallback a datos mock
                emit(mockRoutes.filter { it.isActive })
            }
        }
    }
    
    override suspend fun getStopById(stopId: String): Result<Stop> {
        return try {
            val document = firestore.collection("stops")
                .document(stopId)
                .get()
                .await()
            
            if (document.exists()) {
                Result.success(document.toStop())
            } else {
                // Fallback a mock
                val stop = mockStops.find { it.id == stopId }
                if (stop != null) {
                    Result.success(stop)
                } else {
                    Result.failure(Exception("Parada no encontrada"))
                }
            }
        } catch (e: Exception) {
            // Fallback a mock
            val stop = mockStops.find { it.id == stopId }
            if (stop != null) {
                Result.success(stop)
            } else {
                Result.failure(Exception("Error al cargar parada: ${e.message}"))
            }
        }
    }
    
    override suspend fun getStopsByRoute(routeId: String): Result<List<Stop>> {
        return try {
            val snapshot = firestore.collection("stops")
                .whereEqualTo("routeId", routeId)
                .orderBy("sequence")
                .get()
                .await()
            
            val stops = snapshot.documents.mapNotNull { doc ->
                try {
                    doc.toStop()
                } catch (e: Exception) {
                    null
                }
            }
            Result.success(if (stops.isNotEmpty()) stops else mockStops.filter { it.routeId == routeId })
        } catch (e: Exception) {
            // Fallback a mock
            Result.success(mockStops.filter { it.routeId == routeId })
        }
    }
    
    override suspend fun getNearbyStops(
        latitude: Double,
        longitude: Double,
        radiusMeters: Int
    ): Result<List<Stop>> {
        // Simplificado: retornar todas las paradas
        return Result.success(mockStops)
    }
    
    override suspend fun calculateRouteSegment(
        routeId: String,
        originStopId: String,
        destinationStopId: String
    ): Result<RouteSegment> {
        val origin = mockStops.find { it.id == originStopId }
        val destination = mockStops.find { it.id == destinationStopId }
        
        if (origin == null || destination == null) {
            return Result.failure(Exception("Paradas no encontradas"))
        }
        
        // Calcular distancia
        val distance = calculateDistance(
            origin.latitude, origin.longitude,
            destination.latitude, destination.longitude
        )
        
        val segment = RouteSegment(
            routeId = routeId,
            startStop = origin,
            endStop = destination,
            distanceKm = distance,
            estimatedMinutes = (distance * 3).toInt(), // Aproximado
            price = 2.50 + (distance * 0.50),
            isInformalZone = origin.isInformalZone || destination.isInformalZone
        )
        
        return Result.success(segment)
    }
    
    override suspend fun getRoutesByOriginDestination(
        originLat: Double,
        originLng: Double,
        destLat: Double,
        destLng: Double
    ): Result<List<Route>> {
        // Simplificado: retornar todas las rutas activas
        return Result.success(mockRoutes.filter { it.isActive })
    }
    
    override fun getRouteDemand(routeId: String): Flow<Int> {
        // Mock: demanda aleatoria entre 20-80
        return flowOf((20..80).random())
    }
    
    override suspend fun updateRouteDemand(routeId: String, passengerCount: Int): Result<Unit> {
        // TODO: Implementar actualización real
        return Result.success(Unit)
    }
    
    private fun calculateDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val R = 6371.0 // Radio de la Tierra en km
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                Math.sin(dLon / 2) * Math.sin(dLon / 2)
        val c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
        return R * c
    }
    
    /**
     * Convertir DocumentSnapshot a Route
     */
    private suspend fun com.google.firebase.firestore.DocumentSnapshot.toRoute(): Route {
        val routeId = id
        val stopsResult = getStopsByRoute(routeId)
        val stops = stopsResult.getOrNull() ?: emptyList()
        
        val operatingHoursMap = get("operatingHours") as? Map<*, *>
        val operatingHours = if (operatingHoursMap != null) {
            val startTimeStr = operatingHoursMap["startTime"] as? String ?: "05:00"
            val endTimeStr = operatingHoursMap["endTime"] as? String ?: "23:00"
            val daysOfWeek = (operatingHoursMap["daysOfWeek"] as? List<*>)?.mapNotNull { 
                (it as? Number)?.toInt() 
            } ?: listOf(1, 2, 3, 4, 5, 6, 7)
            
            com.pip.transport.core.domain.model.OperatingHours(
                startTime = LocalTime.parse(startTimeStr),
                endTime = LocalTime.parse(endTimeStr),
                daysOfWeek = daysOfWeek
            )
        } else {
            com.pip.transport.core.domain.model.OperatingHours(
                startTime = LocalTime.of(5, 0),
                endTime = LocalTime.of(23, 0),
                daysOfWeek = listOf(1, 2, 3, 4, 5, 6, 7)
            )
        }
        
        return Route(
            id = routeId,
            name = getString("name") ?: "",
            code = getString("code") ?: "",
            description = getString("description") ?: "",
            stops = stops,
            basePrice = getDouble("basePrice") ?: 2.50,
            pricePerKm = getDouble("pricePerKm") ?: 0.50,
            estimatedDurationMinutes = (getLong("estimatedDurationMinutes") ?: 45).toInt(),
            operatingHours = operatingHours,
            isActive = getBoolean("isActive") ?: true,
            distanceKm = getDouble("distanceKm") ?: 0.0,
            vehicleType = com.pip.transport.core.domain.model.VehicleType.valueOf(
                getString("vehicleType") ?: "BUS"
            ),
            maxCapacity = (getLong("maxCapacity") ?: 50).toInt()
        )
    }
    
    /**
     * Convertir DocumentSnapshot a Stop
     */
    private fun com.google.firebase.firestore.DocumentSnapshot.toStop(): Stop {
        return Stop(
            id = id,
            name = getString("name") ?: "",
            latitude = getDouble("latitude") ?: 0.0,
            longitude = getDouble("longitude") ?: 0.0,
            routeId = getString("routeId") ?: "",
            sequence = (getLong("sequence") ?: 0).toInt(),
            isInformalZone = getBoolean("isInformalZone") ?: false
        )
    }
}

