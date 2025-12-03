package com.pip.transport.core.data.gps

import android.Manifest
import android.content.Context
import android.location.Location
import android.os.Looper
import androidx.annotation.RequiresPermission
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.pip.transport.core.domain.model.Route
import com.pip.transport.core.domain.model.Stop
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.Dispatchers
import kotlin.coroutines.resume
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.sqrt

/**
 * GPS Inteligente según documentación:
 * - Activación mínima: solo 1-3 segundos por validación
 * - Consumo extremadamente bajo
 * - Identifica tramo de ruta
 * - Verifica que el boleto corresponde a la ruta
 * - Detecta paraderos informales
 */
@Singleton
class IntelligentGPSManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    
    private val fusedLocationClient: FusedLocationProviderClient by lazy {
        LocationServices.getFusedLocationProviderClient(context)
    }
    
    private val locationRequest: LocationRequest by lazy {
        LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, GPS_ACTIVATION_TIME_MS)
            .setMaxUpdateDelayMillis(1000)
            .setMinUpdateIntervalMillis(500)
            .build()
    }
    
    companion object {
        // Tiempo de activación GPS: 1-3 segundos según documentación
        private const val GPS_ACTIVATION_TIME_MS = 2000L
        // Radio de detección de paraderos informales (metros)
        private const val INFORMAL_STOP_RADIUS_M = 50.0
        // Precisión mínima requerida (metros)
        private const val MIN_ACCURACY_M = 20.0
    }
    
    /**
     * Obtiene ubicación con activación mínima (1-3 segundos)
     * Usa Google Location Services (FusedLocationProviderClient) para mejor eficiencia
     * Consumo extremadamente bajo según documentación
     */
    @RequiresPermission(Manifest.permission.ACCESS_FINE_LOCATION)
    suspend fun getLocationQuick(): Location? {
        return try {
            // Intentar obtener última ubicación conocida primero (más rápido)
            val lastKnownLocation = fusedLocationClient.lastLocation.await()
            
            // Si la última ubicación es reciente (< 5 segundos) y precisa, usarla
            if (lastKnownLocation != null) {
                val age = System.currentTimeMillis() - lastKnownLocation.time
                if (age < 5000 && lastKnownLocation.accuracy <= MIN_ACCURACY_M) {
                    return lastKnownLocation
                }
            }
            
            // Si no, solicitar nueva ubicación con timeout de 2-3 segundos
            suspendCancellableCoroutine { continuation ->
                val callback = object : LocationCallback() {
                    override fun onLocationResult(result: LocationResult) {
                        fusedLocationClient.removeLocationUpdates(this)
                        continuation.resume(result.lastLocation)
                    }
                }
                
                fusedLocationClient.requestLocationUpdates(
                    locationRequest,
                    callback,
                    Looper.getMainLooper()
                )
                
                // Timeout después de 2 segundos
                kotlinx.coroutines.CoroutineScope(Dispatchers.IO).launch {
                    kotlinx.coroutines.delay(GPS_ACTIVATION_TIME_MS)
                    fusedLocationClient.removeLocationUpdates(callback)
                    if (continuation.isActive) {
                        continuation.resume(lastKnownLocation)
                    }
                }
                
                continuation.invokeOnCancellation {
                    fusedLocationClient.removeLocationUpdates(callback)
                }
            }
        } catch (e: Exception) {
            null
        }
    }
    
    /**
     * Identifica en qué tramo de ruta se encuentra la ubicación
     * Según documentación: identifica tramo y verifica que el boleto corresponde
     */
    fun identifyRouteSegment(
        location: Location,
        route: Route
    ): RouteSegment? {
        val routeStops = route.stops.sortedBy { it.sequence }
        
        // Encontrar el tramo más cercano
        var closestSegment: Pair<Stop, Stop>? = null
        var minDistance = Double.MAX_VALUE
        
        for (i in 0 until routeStops.size - 1) {
            val stop1 = routeStops[i]
            val stop2 = routeStops[i + 1]
            
            val distance = distanceToSegment(
                location.latitude,
                location.longitude,
                stop1.latitude,
                stop1.longitude,
                stop2.latitude,
                stop2.longitude
            )
            
            if (distance < minDistance) {
                minDistance = distance
                closestSegment = Pair(stop1, stop2)
            }
        }
        
        return closestSegment?.let { (stop1, stop2) ->
            RouteSegment(
                originStop = stop1,
                destinationStop = stop2,
                distanceFromRoute = minDistance,
                isOnRoute = minDistance <= INFORMAL_STOP_RADIUS_M
            )
        }
    }
    
    /**
     * Detecta si la ubicación está en un paradero informal
     * Según documentación: GPS detecta subidas en cualquier punto
     */
    fun detectInformalStop(
        location: Location,
        route: Route
    ): InformalStopDetection {
        val segment = identifyRouteSegment(location, route)
        
        return if (segment != null && segment.isOnRoute) {
            InformalStopDetection.Detected(
                segment = segment,
                latitude = location.latitude,
                longitude = location.longitude,
                accuracy = location.accuracy
            )
        } else {
            InformalStopDetection.NotDetected
        }
    }
    
    /**
     * Verifica que un boleto corresponde a la ruta actual
     * Según documentación: verifica que el boleto corresponde a la ruta
     */
    fun verifyTicketRoute(
        ticketRouteId: String,
        currentRouteId: String,
        currentLocation: Location,
        route: Route
    ): RouteVerificationResult {
        // Verificar que el ticket es para esta ruta
        if (ticketRouteId != currentRouteId) {
            return RouteVerificationResult.InvalidRoute
        }
        
        // Verificar que la ubicación está en la ruta
        val segment = identifyRouteSegment(currentLocation, route)
        return if (segment != null && segment.isOnRoute) {
            RouteVerificationResult.Valid(segment)
        } else {
            RouteVerificationResult.OffRoute
        }
    }
    
    /**
     * Calcula distancia desde un punto a un segmento de línea
     */
    private fun distanceToSegment(
        px: Double, py: Double,
        x1: Double, y1: Double,
        x2: Double, y2: Double
    ): Double {
        val A = px - x1
        val B = py - y1
        val C = x2 - x1
        val D = y2 - y1
        
        val dot = A * C + B * D
        val lenSq = C * C + D * D
        val param = if (lenSq != 0.0) dot / lenSq else -1.0
        
        val xx: Double
        val yy: Double
        
        when {
            param < 0 -> {
                xx = x1
                yy = y1
            }
            param > 1 -> {
                xx = x2
                yy = y2
            }
            else -> {
                xx = x1 + param * C
                yy = y1 + param * D
            }
        }
        
        val dx = px - xx
        val dy = py - yy
        return sqrt(dx * dx + dy * dy) * 111000 // Convertir a metros (aproximado)
    }
}

/**
 * Segmento de ruta identificado
 */
data class RouteSegment(
    val originStop: Stop,
    val destinationStop: Stop,
    val distanceFromRoute: Double,
    val isOnRoute: Boolean
)

/**
 * Detección de paradero informal
 */
sealed class InformalStopDetection {
    data class Detected(
        val segment: RouteSegment,
        val latitude: Double,
        val longitude: Double,
        val accuracy: Float
    ) : InformalStopDetection()
    
    object NotDetected : InformalStopDetection()
}

/**
 * Resultado de verificación de ruta
 */
sealed class RouteVerificationResult {
    data class Valid(val segment: RouteSegment) : RouteVerificationResult()
    object InvalidRoute : RouteVerificationResult()
    object OffRoute : RouteVerificationResult()
}

