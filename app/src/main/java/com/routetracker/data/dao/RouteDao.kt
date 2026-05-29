package com.routetracker.data.dao

import androidx.room.*
import com.routetracker.data.model.Route
import com.routetracker.data.model.RouteType
import kotlinx.coroutines.flow.Flow

@Dao
interface RouteDao {
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoute(route: Route): Long
    
    @Update
    suspend fun updateRoute(route: Route)
    
    @Delete
    suspend fun deleteRoute(route: Route)
    
    @Query("SELECT * FROM routes WHERE id = :routeId")
    suspend fun getRouteById(routeId: Long): Route?
    
    @Query("SELECT * FROM routes ORDER BY created_at DESC")
    fun getAllRoutes(): Flow<List<Route>>
    
    @Query("SELECT * FROM routes WHERE type = :type ORDER BY created_at DESC")
    fun getRoutesByType(type: RouteType): Flow<List<Route>>
    
    @Query("SELECT * FROM routes WHERE is_completed = :completed ORDER BY created_at DESC")
    fun getRoutesByCompletion(completed: Boolean): Flow<List<Route>>
    
    @Query("""
        SELECT * FROM routes 
        WHERE name LIKE '%' || :query || '%' 
        OR description LIKE '%' || :query || '%'
        ORDER BY created_at DESC
    """)
    fun searchRoutes(query: String): Flow<List<Route>>
    
    @Query("SELECT COUNT(*) FROM routes")
    suspend fun getRouteCount(): Int
    
    @Query("""
        SELECT SUM(distance_km) FROM routes 
        WHERE type = :type AND is_completed = 1
    """)
    suspend fun getTotalDistanceByType(type: RouteType): Double?
}
