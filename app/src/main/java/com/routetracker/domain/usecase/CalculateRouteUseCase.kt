package com.routetracker.domain.usecase

import com.routetracker.data.model.Difficulty
import javax.inject.Inject
import kotlin.math.*

/**
 * Use case for calculating route metrics between two points
 * Uses Haversine formula for distance and simplified elevation estimation
 */
class CalculateRouteUseCase @Inject constructor() {
    
    data class RouteCalculation(
        val distanceKm: Double,
        val estimatedDurationMin: Long,
        val elevationGainM: Double,
        val avgElevationM: Double,
        val difficulty: Difficulty
    )
    
    operator fun invoke(
        startLat: Double,
        startLon: Double,
        endLat: Double,
        endLon: Double,
        routeType: com.routetracker.data.model.RouteType,
        elevationStart: Double = 0.0,
        elevationEnd: Double = 0.0
    ): RouteCalculation {
        // Calculate distance using Haversine formula
        val distanceKm = calculateHaversineDistance(
            startLat, startLon, endLat, endLon
        )
        
        // Estimate duration based on route type and distance
        val speedKmh = when (routeType) {
            com.routetracker.data.model.RouteType.BIKE -> 15.0 // Average cycling speed
            com.routetracker.data.model.RouteType.TREKKING -> 4.0 // Average walking speed
        }
        val estimatedDurationMin = ((distanceKm / speedKmh) * 60).toLong()
        
        // Calculate elevation metrics
        val elevationGainM = max(0.0, elevationEnd - elevationStart)
        val avgElevationM = (elevationStart + elevationEnd) / 2
        
        // Determine difficulty
        val difficulty = determineDifficulty(distanceKm, elevationGainM, routeType)
        
        return RouteCalculation(
            distanceKm = distanceKm,
            estimatedDurationMin = estimatedDurationMin,
            elevationGainM = elevationGainM,
            avgElevationM = avgElevationM,
            difficulty = difficulty
        )
    }
    
    private fun calculateHaversineDistance(
        lat1: Double, lon1: Double,
        lat2: Double, lon2: Double
    ): Double {
        val earthRadiusKm = 6371.0
        
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        
        val a = sin(dLat / 2).pow(2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLon / 2).pow(2)
        
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        
        return earthRadiusKm * c
    }
    
    private fun determineDifficulty(
        distanceKm: Double,
        elevationGainM: Double,
        routeType: com.routetracker.data.model.RouteType
    ): Difficulty {
        val difficultyScore = when (routeType) {
            com.routetracker.data.model.RouteType.BIKE -> {
                (distanceKm * 0.3) + (elevationGainM * 0.01)
            }
            com.routetracker.data.model.RouteType.TREKKING -> {
                (distanceKm * 0.5) + (elevationGainM * 0.02)
            }
        }
        
        return when {
            difficultyScore < 15 -> Difficulty.EASY
            difficultyScore < 40 -> Difficulty.MEDIUM
            else -> Difficulty.HARD
        }
    }
}
