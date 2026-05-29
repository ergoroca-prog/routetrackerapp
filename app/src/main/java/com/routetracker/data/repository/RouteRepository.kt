package com.routetracker.data.repository

import com.routetracker.data.dao.RouteDao
import com.routetracker.data.dao.RoutePhotoDao
import com.routetracker.data.dao.RoutePointDao
import com.routetracker.data.model.*
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RouteRepository @Inject constructor(
    private val routeDao: RouteDao,
    private val routePointDao: RoutePointDao,
    private val routePhotoDao: RoutePhotoDao
) {
    
    // Route operations
    suspend fun insertRoute(route: Route): Long = routeDao.insertRoute(route)
    suspend fun updateRoute(route: Route) = routeDao.updateRoute(route)
    suspend fun deleteRoute(route: Route) = routeDao.deleteRoute(route)
    suspend fun getRouteById(routeId: Long): Route? = routeDao.getRouteById(routeId)
    fun getAllRoutes(): Flow<List<Route>> = routeDao.getAllRoutes()
    fun getRoutesByType(type: RouteType): Flow<List<Route>> = routeDao.getRoutesByType(type)
    fun searchRoutes(query: String): Flow<List<Route>> = routeDao.searchRoutes(query)
    suspend fun getRouteCount(): Int = routeDao.getRouteCount()
    suspend fun getTotalDistanceByType(type: RouteType): Double = 
        routeDao.getTotalDistanceByType(type) ?: 0.0
    
    // RoutePoint operations
    suspend fun insertPoint(point: RoutePoint): Long = routePointDao.insertPoint(point)
    suspend fun insertPoints(points: List<RoutePoint>) = routePointDao.insertPoints(points)
    fun getPointsByRouteId(routeId: Long): Flow<List<RoutePoint>> = 
        routePointDao.getPointsByRouteId(routeId)
    suspend fun getPointsByRouteIdSync(routeId: Long): List<RoutePoint> = 
        routePointDao.getPointsByRouteIdSync(routeId)
    suspend fun deletePointsByRouteId(routeId: Long) = routePointDao.deletePointsByRouteId(routeId)
    suspend fun getElevationGain(routeId: Long): Double = 
        routePointDao.getElevationGain(routeId) ?: 0.0
    suspend fun getAverageElevation(routeId: Long): Double = 
        routePointDao.getAverageElevation(routeId) ?: 0.0
    
    // RoutePhoto operations
    suspend fun insertPhoto(photo: RoutePhoto): Long = routePhotoDao.insertPhoto(photo)
    fun getPhotosByRouteId(routeId: Long): Flow<List<RoutePhoto>> = 
        routePhotoDao.getPhotosByRouteId(routeId)
    suspend fun getPhotosByRouteIdSync(routeId: Long): List<RoutePhoto> = 
        routePhotoDao.getPhotosByRouteIdSync(routeId)
    suspend fun deletePhotosByRouteId(routeId: Long) = routePhotoDao.deletePhotosByRouteId(routeId)
    suspend fun getPhotoCount(routeId: Long): Int = routePhotoDao.getPhotoCount(routeId)
    
    // Complete route deletion with cascade
    suspend fun deleteRouteComplete(routeId: Long) {
        deletePhotosByRouteId(routeId)
        deletePointsByRouteId(routeId)
        routeDao.getRouteById(routeId)?.let { routeDao.deleteRoute(it) }
    }
}
