package com.pip.transport.core.domain.repository

import com.pip.transport.core.domain.model.Shift
import com.pip.transport.core.domain.model.GpsPoint
import com.pip.transport.core.domain.model.Incident
import kotlinx.coroutines.flow.Flow

interface ShiftRepository {
    suspend fun startShift(
        driverId: String,
        collectorId: String?,
        vehicleId: String,
        routeId: String,
        latitude: Double,
        longitude: Double
    ): Result<Shift>
    
    suspend fun endShift(shiftId: String, latitude: Double, longitude: Double): Result<Shift>
    suspend fun pauseShift(shiftId: String): Result<Unit>
    suspend fun resumeShift(shiftId: String): Result<Unit>
    
    fun getCurrentShift(userId: String): Flow<Shift?>
    suspend fun getShiftById(shiftId: String): Result<Shift>
    fun getShiftHistory(userId: String): Flow<List<Shift>>
    
    suspend fun addGpsPoint(shiftId: String, gpsPoint: GpsPoint): Result<Unit>
    suspend fun reportIncident(shiftId: String, incident: Incident): Result<Incident>
    suspend fun triggerEmergency(shiftId: String, latitude: Double, longitude: Double): Result<Unit>
}
