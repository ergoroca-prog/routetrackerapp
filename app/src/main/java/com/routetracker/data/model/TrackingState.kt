package com.routetracker.data.model

import java.io.Serializable

data class TrackingState(
    val isTracking: Boolean = false,
    val isPaused: Boolean = false,
    val distanceKm: Double = 0.0,
    val durationSeconds: Long = 0L,         // Total time (including pauses)
    val movingTimeSeconds: Long = 0L,        // Moving time (excluding pauses)
    val points: List<RoutePoint> = emptyList(),
    val currentElevation: Double = 0.0,
    val maxElevation: Double = 0.0,
    val lastUpdatedTime: Long? = null
) : Serializable

data class RoutePoint(
    val lat: Double,
    val lng: Double,
    val elevationM: Double?,
    val speedKmh: Double?,
    val timestamp: Long
) : Serializable