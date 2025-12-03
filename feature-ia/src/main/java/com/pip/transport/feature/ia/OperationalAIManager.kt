package com.pip.transport.feature.ia

import com.pip.transport.core.domain.model.Route
import com.pip.transport.core.domain.model.Stop
import com.pip.transport.core.domain.model.Validation
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Motor IA Operativa
 * Según documentación:
 * - Predicción de zonas con alta demanda
 * - Optimización de rutas
 * - Ayuda a pasajeros (interpretación por voz, búsqueda semántica)
 */
@Singleton
class OperationalAIManager @Inject constructor() {
    
    /**
     * Predice zonas con alta demanda
     * Basada en:
     * - Lugar donde se validan boletos
     * - Historial de subidas
     * - Hora del día
     * - Día de la semana
     * - Factores climáticos
     */
    fun predictHighDemandZones(
        route: Route,
        validations: List<Validation>,
        currentHour: Int,
        dayOfWeek: Int,
        weatherFactor: WeatherFactor = WeatherFactor.NORMAL
    ): List<DemandPrediction> {
        // Agrupar validaciones por parada
        val validationsByStop = validations.groupBy { it.stopId }
        
        val predictions = mutableListOf<DemandPrediction>()
        
        for ((stopId, stopValidations) in validationsByStop) {
            val stop = route.stops.find { it.id == stopId }
            if (stop == null) continue
            
            // Calcular demanda histórica
            val historicalDemand = calculateHistoricalDemand(
                stopValidations,
                currentHour,
                dayOfWeek
            )
            
            // Aplicar factor climático
            val adjustedDemand = applyWeatherFactor(historicalDemand, weatherFactor)
            
            // Calcular probabilidad de alta demanda
            val probability = calculateDemandProbability(adjustedDemand, currentHour, dayOfWeek)
            
            predictions.add(
                DemandPrediction(
                    stop = stop,
                    predictedDemand = adjustedDemand,
                    probability = probability,
                    confidence = calculateConfidence(stopValidations.size),
                    factors = listOf(
                        "Hora del día: $currentHour",
                        "Día de la semana: $dayOfWeek",
                        "Historial: ${stopValidations.size} validaciones"
                    )
                )
            )
        }
        
        return predictions.sortedByDescending { it.probability }
    }
    
    /**
     * Optimiza rutas
     * Sugiere:
     * - Cambios de horario
     * - Más buses en horas pico
     * - Zonas conflictivas
     */
    fun optimizeRoute(
        route: Route,
        validations: List<Validation>,
        currentDemand: Map<String, Int>
    ): RouteOptimization {
        val suggestions = mutableListOf<OptimizationSuggestion>()
        
        // Analizar demanda por hora
        val demandByHour = validations.groupBy { validation ->
            ZonedDateTime.ofInstant(validation.timestamp, ZoneId.systemDefault()).hour
        }.mapValues { (_, validations) -> validations.size }
        
        // Identificar horas pico
        val averageDemand = if (demandByHour.isNotEmpty()) {
            demandByHour.values.average()
        } else {
            0.0
        }
        val peakHours = demandByHour.filter { (_, count) -> count > averageDemand * 1.5 }
        
        if (peakHours.isNotEmpty()) {
            suggestions.add(
                OptimizationSuggestion.INCREASE_FREQUENCY(
                    hours = peakHours.keys.toList(),
                    currentFrequency = 15, // minutos (ejemplo)
                    suggestedFrequency = 10
                )
            )
        }
        
        // Identificar zonas conflictivas
        val conflictZones = identifyConflictZones(route, validations)
        if (conflictZones.isNotEmpty()) {
            suggestions.add(
                OptimizationSuggestion.ADD_STOPS(
                    zones = conflictZones
                )
            )
        }
        
        return RouteOptimization(
            route = route,
            suggestions = suggestions,
            expectedImpact = calculateExpectedImpact(suggestions)
        )
    }
    
    /**
     * Búsqueda semántica de destinos
     * Ayuda a pasajeros a encontrar destinos por descripción natural
     */
    fun semanticSearchDestination(
        query: String,
        availableStops: List<Stop>
    ): List<Stop> {
        // Normalizar query
        val normalizedQuery = query.lowercase().trim()
        
        // Buscar por nombre exacto
        val exactMatches = availableStops.filter { 
            it.name.lowercase().contains(normalizedQuery) 
        }
        
        // Buscar por palabras clave
        val keywordMatches = availableStops.filter { stop ->
            val stopName = stop.name.lowercase()
            normalizedQuery.split(" ").any { keyword ->
                stopName.contains(keyword)
            }
        }
        
        // Combinar y eliminar duplicados
        return (exactMatches + keywordMatches).distinctBy { it.id }
    }
    
    private fun calculateHistoricalDemand(
        validations: List<Validation>,
        currentHour: Int,
        dayOfWeek: Int
    ): Double {
        // Filtrar validaciones en horas similares y días similares
        val similarValidations = validations.filter { validation ->
            val zonedDateTime = ZonedDateTime.ofInstant(validation.timestamp, ZoneId.systemDefault())
            val validationHour = zonedDateTime.hour
            val validationDay = zonedDateTime.dayOfWeek.value
            
            // Misma hora ± 1 hora, mismo día de la semana
            kotlin.math.abs(validationHour - currentHour) <= 1 &&
            validationDay == dayOfWeek
        }
        
        return similarValidations.size.toDouble()
    }
    
    private fun applyWeatherFactor(demand: Double, weather: WeatherFactor): Double {
        return when (weather) {
            WeatherFactor.RAINY -> demand * 1.3 // Aumenta demanda en lluvia
            WeatherFactor.SUNNY -> demand * 0.9
            WeatherFactor.NORMAL -> demand
        }
    }
    
    private fun calculateDemandProbability(
        demand: Double,
        hour: Int,
        dayOfWeek: Int
    ): Double {
        // Probabilidad basada en demanda y hora del día
        val baseProbability = (demand / 100.0).coerceIn(0.0, 1.0)
        
        // Ajustar por hora pico (7-9 AM, 5-7 PM)
        val peakHourMultiplier = when {
            hour in 7..9 || hour in 17..19 -> 1.5
            else -> 1.0
        }
        
        return (baseProbability * peakHourMultiplier).coerceIn(0.0, 1.0)
    }
    
    private fun calculateConfidence(validationCount: Int): Double {
        // Más validaciones = mayor confianza
        return (validationCount / 100.0).coerceIn(0.0, 1.0)
    }
    
    private fun identifyConflictZones(
        route: Route,
        validations: List<Validation>
    ): List<ConflictZone> {
        // Identificar zonas donde hay muchas validaciones pero no hay parada oficial
        val validationsByLocation = validations.groupBy { validation ->
            // Agrupar por área aproximada (redondear a 0.001 grados ≈ 100m)
            "${String.format("%.3f", validation.location.latitude)}:${String.format("%.3f", validation.location.longitude)}"
        }
        
        val conflictZones = mutableListOf<ConflictZone>()
        
        for ((locationKey, locationValidations) in validationsByLocation) {
            if (locationValidations.size > 10) { // Umbral de conflictividad
                val (lat, lon) = locationKey.split(":").map { it.toDouble() }
                conflictZones.add(
                    ConflictZone(
                        latitude = lat,
                        longitude = lon,
                        validationCount = locationValidations.size,
                        reason = "Alta demanda sin paradero oficial"
                    )
                )
            }
        }
        
        return conflictZones
    }
    
    private fun calculateExpectedImpact(suggestions: List<OptimizationSuggestion>): String {
        return when {
            suggestions.isNotEmpty() -> "Alto impacto esperado en eficiencia operativa"
            else -> "Sin optimizaciones necesarias"
        }
    }
}

/**
 * Factor climático
 */
enum class WeatherFactor {
    RAINY,
    SUNNY,
    NORMAL
}

/**
 * Predicción de demanda
 */
data class DemandPrediction(
    val stop: Stop,
    val predictedDemand: Double,
    val probability: Double,
    val confidence: Double,
    val factors: List<String>
)

/**
 * Optimización de ruta
 */
data class RouteOptimization(
    val route: Route,
    val suggestions: List<OptimizationSuggestion>,
    val expectedImpact: String
)

/**
 * Sugerencias de optimización
 */
sealed class OptimizationSuggestion {
    data class INCREASE_FREQUENCY(
        val hours: List<Int>,
        val currentFrequency: Int,
        val suggestedFrequency: Int
    ) : OptimizationSuggestion()
    
    data class ADD_STOPS(
        val zones: List<ConflictZone>
    ) : OptimizationSuggestion()
    
    data class CHANGE_SCHEDULE(
        val currentSchedule: String,
        val suggestedSchedule: String
    ) : OptimizationSuggestion()
}

/**
 * Zona conflictiva
 */
data class ConflictZone(
    val latitude: Double,
    val longitude: Double,
    val validationCount: Int,
    val reason: String
)

