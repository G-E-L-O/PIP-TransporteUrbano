package com.pip.transport.core.domain.repository

import com.pip.transport.core.domain.model.Route
import com.pip.transport.core.domain.model.RouteSegment
import com.pip.transport.core.domain.model.Stop
import kotlinx.coroutines.flow.Flow

interface RouteRepository {
    fun getAllRoutes(): Flow<List<Route>>
    suspend fun getRouteById(routeId: String): Result<Route>
    fun getActiveRoutes(): Flow<List<Route>>
    
    suspend fun getStopById(stopId: String): Result<Stop>
    suspend fun getStopsByRoute(routeId: String): Result<List<Stop>>
    suspend fun getNearbyStops(latitude: Double, longitude: Double, radiusMeters: Int): Result<List<Stop>>
    
    suspend fun calculateRouteSegment(
        routeId: String,
        originStopId: String,
        destinationStopId: String
    ): Result<RouteSegment>
    
    suspend fun getRoutesByOriginDestination(
        originLat: Double,
        originLng: Double,
        destLat: Double,
        destLng: Double
    ): Result<List<Route>>
    
    fun getRouteDemand(routeId: String): Flow<Int>
    suspend fun updateRouteDemand(routeId: String, passengerCount: Int): Result<Unit>
}
