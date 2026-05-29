package com.routetracker.presentation.viewmodel

import android.location.Location
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.routetracker.data.model.*
import com.routetracker.domain.usecase.CalculateRouteUseCase
import com.routetracker.domain.usecase.GetAllRoutesUseCase
import com.routetracker.domain.usecase.SaveRouteUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Date
import javax.inject.Inject
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

@HiltViewModel
class RouteViewModel @Inject constructor(
    private val getAllRoutesUseCase: GetAllRoutesUseCase,
    private val saveRouteUseCase: SaveRouteUseCase,
    private val calculateRouteUseCase: CalculateRouteUseCase,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {
    
    // State for routes list
    private val _routes = getAllRoutesUseCase()
    val routes: StateFlow<List<Route>> = _routes.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )
    
    // State for tracking - con persistencia
    private val _trackingState = MutableStateFlow(
        savedStateHandle.get<TrackingState>("tracking_state") ?: TrackingState()
    )
    val trackingState: StateFlow<TrackingState> = _trackingState
    
    // State for route planning
    private val _planningState = MutableStateFlow(PlanningState())
    val planningState: StateFlow<PlanningState> = _planningState
    
    // State for UI messages
    private val _uiMessage = MutableStateFlow<String?>(null)
    val uiMessage: StateFlow<String?> = _uiMessage
    
    // Timer variables
    private var timerJob: Job? = null
    private var totalStartTime: Long = 0
    private var lastLocationTime: Long = 0
    private var lastKnownLocation: Location? = null

    init {
        // Si estábamos rastreando, reanudamos el timer
        if (_trackingState.value.isTracking && !_trackingState.value.isPaused) {
            startTimers()
        }
        // Guardar estado inicial
        savedStateHandle["tracking_state"] = _trackingState.value
    }

    // ==================== TRACKING FUNCTIONS ====================
    
    fun startTracking(routeType: RouteType) {
        try {
            val now = System.currentTimeMillis()
            // Si es nuevo, reseteamos; si es reanudado, mantenemos el offset
            if (!_trackingState.value.isTracking) {
                totalStartTime = now
                lastLocationTime = now
                lastKnownLocation = null
            }

            _trackingState.update { 
                it.copy(
                    isTracking = true, 
                    isPaused = false, 
                    routeType = routeType, 
                    lastUpdatedTime = now
                ) 
            }
            savedStateHandle["tracking_state"] = _trackingState.value
            startTimers()
        } catch (e: Exception) {
            _uiMessage.value = "Error al iniciar: ${e.message}"
        }
    }
    
    fun pauseTracking() {
        try {
            _trackingState.update { it.copy(isPaused = true) }
            timerJob?.cancel()
            savedStateHandle["tracking_state"] = _trackingState.value
        } catch (e: Exception) {
            _uiMessage.value = "Error al pausar"
        }
    }
    
    fun resumeTracking() {
        try {
            _trackingState.update { it.copy(isPaused = false) }
            savedStateHandle["tracking_state"] = _trackingState.value
            startTimers()
        } catch (e: Exception) {
            _uiMessage.value = "Error al reanudar"
        }
    }
    
    /**
     * Recibe actualización de ubicación desde el mapa/GPS.
     * Calcula distancia, elevación actual y tiempo en movimiento.
     */
    fun updateLocation(lat: Double, lng: Double, altitude: Double?, speed: Float?) {
        if (!_trackingState.value.isTracking || _trackingState.value.isPaused) return

        val currentState = _trackingState.value
        val lastPoint = currentState.points.lastOrNull()
        val now = System.currentTimeMillis()

        var distanceAdded = 0.0
        var isMoving = false

        // Calcular distancia desde último punto
        if (lastPoint != null) {
            distanceAdded = haversineDistance(lastPoint.latitude, lastPoint.longitude, lat, lng)
            // Consideramos "en movimiento" si velocidad > 1m/s o si avanzó > 5 metros
            val speedMs = speed ?: 0f
            if (speedMs > 1.0 || distanceAdded > 0.005) isMoving = true
        } else {
            isMoving = true // Primer punto siempre cuenta como movimiento
            lastLocationTime = now
        }

        // Calcular tiempo en movimiento
        var newMovingTime = currentState.movingTimeSeconds
        if (isMoving && lastLocationTime > 0) {
            val movingInterval = (now - lastLocationTime) / 1000
            newMovingTime += movingInterval
        }

        // Crear nuevo punto
        val newPoint = RoutePoint(
            routeId = -1,
            latitude = lat,
            longitude = lng,
            elevationM = altitude ?: 0.0,
            speedKmh = (speed?.toDouble() ?: 0.0) * 3.6,
            timestamp = now,
            accuracyM = null,
            orderIndex = currentState.points.size
        )

        lastLocationTime = now
        lastKnownLocation = Location("").apply {
            this.latitude = lat
            this.longitude = lng
            if (altitude != null) this.altitude = altitude
            if (speed != null) this.speed = speed
        }

        _trackingState.update {
            it.copy(
                points = it.points + newPoint,
                distanceKm = (it.distanceKm + distanceAdded).coerceAtLeast(0.0),
                currentElevation = altitude ?: 0.0,
                movingTimeSeconds = newMovingTime,
                lastUpdatedTime = now,
                currentLocation = lastKnownLocation
            )
        }
        savedStateHandle["tracking_state"] = _trackingState.value
    }
    
    /**
     * Finaliza el tracking y guarda la ruta.
     */
    fun finishTracking(): Route? {
        return try {
            val current = _trackingState.value
            
            if (!current.isTracking || current.points.isEmpty()) {
                _uiMessage.value = "No hay datos para guardar"
                return null
            }
            
            val distance = calculateTotalDistance(current.points)
            val duration = (System.currentTimeMillis() - current.startTime) / 60000
            val elevations = current.points.mapNotNull { it.elevationM }
            val elevationGain = if (elevations.isNotEmpty()) {
                elevations.maxOrNull()!! - elevations.minOrNull()!!
            } else 0.0
            val elevationAvg = if (elevations.isNotEmpty()) elevations.average() else 0.0
            
            val route = Route(
                id = 0,
                name = "Ruta del ${java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault()).format(java.util.Date())}",
                description = null,
                type = current.routeType,
                startLatitude = current.points.firstOrNull()?.latitude ?: 0.0,
                startLongitude = current.points.firstOrNull()?.longitude ?: 0.0,
                endLatitude = current.points.lastOrNull()?.latitude ?: 0.0,
                endLongitude = current.points.lastOrNull()?.longitude ?: 0.0,
                distanceKm = distance,
                durationMinutes = duration,
                elevationGainM = elevationGain,
                elevationAvgM = elevationAvg,
                difficulty = calculateRouteUseCase(
                    current.points.firstOrNull()?.latitude ?: 0.0,
                    current.points.firstOrNull()?.longitude ?: 0.0,
                    current.points.lastOrNull()?.latitude ?: 0.0,
                    current.points.lastOrNull()?.longitude ?: 0.0,
                    current.routeType
                ).difficulty,
                isCompleted = true,
                createdAt = Date()
            )
            
            viewModelScope.launch {
                try {
                    saveRouteUseCase(route)
                    _trackingState.value = TrackingState()
                    savedStateHandle["tracking_state"] = TrackingState()
                    _uiMessage.value = "✅ Ruta guardada: %.2f km".format(distance)
                } catch (e: Exception) {
                    _uiMessage.value = "❌ Error al guardar: ${e.message}"
                }
            }
            
            route
        } catch (e: Exception) {
            _uiMessage.value = "Error al finalizar: ${e.message}"
            null
        }
    }
    
    // Timer para tiempo total (siempre corre cuando está activo)
    private fun startTimers() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch(Dispatchers.Main) {
            while (_trackingState.value.isTracking && !_trackingState.value.isPaused) {
                val now = System.currentTimeMillis()
                val elapsed = (now - totalStartTime) / 1000
                
                _trackingState.update { it.copy(totalTimeSeconds = elapsed) }
                savedStateHandle["tracking_state"] = _trackingState.value
                delay(1000)
            }
        }
    }
    
    private fun calculateTotalDistance(points: List<RoutePoint>): Double {
        if (points.size < 2) return 0.0
        var total = 0.0
        for (i in 1 until points.size) {
            total += haversineDistance(
                points[i-1].latitude, points[i-1].longitude,
                points[i].latitude, points[i].longitude
            )
        }
        return total.coerceAtLeast(0.0)
    }
    
    private fun haversineDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        return try {
            val earthRadius = 6371.0
            val dLat = Math.toRadians(lat2 - lat1)
            val dLon = Math.toRadians(lon2 - lon1)
            val aLat = Math.toRadians(lat1)
            val aLon = Math.toRadians(lat2)
            
            val a = sin(dLat / 2.0).pow(2.0) + 
                    cos(aLat) * cos(aLon) * 
                    sin(dLon / 2.0).pow(2.0)
            
            earthRadius * 2.0 * atan2(sqrt(a), sqrt(1.0 - a))
        } catch (e: Exception) {
            0.0
        }
    }
    
    // ==================== PLANNING FUNCTIONS ====================
    
    fun setStartPoint(lat: Double, lon: Double, elevation: Double = 0.0) {
        _planningState.value = _planningState.value.copy(
            startPoint = PointWithElevation(lat, lon, elevation)
        )
        calculatePlannedRoute()
    }
    
    fun setEndPoint(lat: Double, lon: Double, elevation: Double = 0.0) {
        _planningState.value = _planningState.value.copy(
            endPoint = PointWithElevation(lat, lon, elevation)
        )
        calculatePlannedRoute()
    }
    
    fun setRouteType(type: RouteType) {
        _planningState.value = _planningState.value.copy(routeType = type)
        calculatePlannedRoute()
    }
    
    private fun calculatePlannedRoute() {
        try {
            val state = _planningState.value
            if (state.startPoint != null && state.endPoint != null) {
                val result = calculateRouteUseCase(
                    state.startPoint!!.lat, state.startPoint!!.lon,
                    state.endPoint!!.lat, state.endPoint!!.lon,
                    state.routeType,
                    state.startPoint!!.elevation,
                    state.endPoint!!.elevation
                )
                _planningState.value = state.copy(
                    calculatedDistance = result.distanceKm,
                    calculatedDuration = result.estimatedDurationMin,
                    calculatedElevation = result.elevationGainM,
                    calculatedDifficulty = result.difficulty
                )
            }
        } catch (e: Exception) {
            _uiMessage.value = "Error al calcular ruta"
        }
    }
    
    fun savePlannedRoute(name: String, description: String? = null) {
        try {
            val state = _planningState.value
            if (state.startPoint == null || state.endPoint == null) {
                _uiMessage.value = "Selecciona punto A y B para guardar"
                return
            }
            
            val route = Route(
                id = 0,
                name = name,
                description = description,
                type = state.routeType,
                startLatitude = state.startPoint!!.lat,
                startLongitude = state.startPoint!!.lon,
                endLatitude = state.endPoint!!.lat,
                endLongitude = state.endPoint!!.lon,
                distanceKm = state.calculatedDistance ?: 0.0,
                durationMinutes = state.calculatedDuration ?: 0,
                elevationGainM = state.calculatedElevation ?: 0.0,
                elevationAvgM = (state.startPoint!!.elevation + state.endPoint!!.elevation) / 2,
                difficulty = state.calculatedDifficulty ?: Difficulty.MEDIUM,
                isCompleted = false,
                createdAt = Date()
            )
            
            viewModelScope.launch {
                saveRouteUseCase(route)
                _uiMessage.value = "🗺️ Ruta planificada guardada"
                _planningState.value = PlanningState()
            }
        } catch (e: Exception) {
            _uiMessage.value = "Error al guardar ruta planificada"
        }
    }
    
    // ==================== UI MESSAGE FUNCTIONS ====================
    
    fun updateMessage(message: String) {
        _uiMessage.value = message
    }
    
    fun clearMessage() {
        _uiMessage.value = null
    }
    
    // ==================== DATA CLASSES ====================
    
    data class TrackingState(
        val isTracking: Boolean = false,
        val isPaused: Boolean = false,
        val routeType: RouteType = RouteType.BIKE,
        val routeId: Long? = null,
        val startTime: Long = 0L,
        val points: List<RoutePoint> = emptyList(),
        val currentLocation: Location? = null,
        val distanceKm: Double = 0.0,
        val durationMinutes: Long = 0L,
        // Nuevos campos para tiempos y elevación
        val totalTimeSeconds: Long = 0L,
        val movingTimeSeconds: Long = 0L,
        val currentElevation: Double = 0.0,
        val lastUpdatedTime: Long = 0L
    )
    
    data class PointWithElevation(
        val lat: Double,
        val lon: Double,
        val elevation: Double = 0.0
    )
    
    data class PlanningState(
        val startPoint: PointWithElevation? = null,
        val endPoint: PointWithElevation? = null,
        val routeType: RouteType = RouteType.BIKE,
        val calculatedDistance: Double? = null,
        val calculatedDuration: Long? = null,
        val calculatedElevation: Double? = null,
        val calculatedDifficulty: Difficulty? = null
    )
}