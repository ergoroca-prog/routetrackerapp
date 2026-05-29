package com.routetracker.data.dao

import androidx.room.*
import com.routetracker.data.model.RoutePoint
import kotlinx.coroutines.flow.Flow

@Dao
interface RoutePointDao {
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPoint(point: RoutePoint): Long
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPoints(points: List<RoutePoint>): List<Long>
    
    @Update
    suspend fun updatePoint(point: RoutePoint)
    
    @Delete
    suspend fun deletePoint(point: RoutePoint)
    
    @Query("DELETE FROM route_points WHERE route_id = :routeId")
    suspend fun deletePointsByRouteId(routeId: Long)
    
    @Query("SELECT * FROM route_points WHERE route_id = :routeId ORDER BY order_index ASC")
    fun getPointsByRouteId(routeId: Long): Flow<List<RoutePoint>>
    
    @Query("SELECT * FROM route_points WHERE route_id = :routeId ORDER BY order_index ASC")
    suspend fun getPointsByRouteIdSync(routeId: Long): List<RoutePoint>
    
    @Query("""
        SELECT MAX(elevation_m) - MIN(elevation_m) as elevation_gain
        FROM route_points 
        WHERE route_id = :routeId AND elevation_m IS NOT NULL
    """)
    suspend fun getElevationGain(routeId: Long): Double?
    
    @Query("""
        SELECT AVG(elevation_m) as avg_elevation
        FROM route_points 
        WHERE route_id = :routeId AND elevation_m IS NOT NULL
    """)
    suspend fun getAverageElevation(routeId: Long): Double?
}
