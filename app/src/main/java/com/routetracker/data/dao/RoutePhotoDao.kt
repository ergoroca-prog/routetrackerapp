package com.routetracker.data.dao

import androidx.room.*
import com.routetracker.data.model.RoutePhoto
import kotlinx.coroutines.flow.Flow

@Dao
interface RoutePhotoDao {
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPhoto(photo: RoutePhoto): Long
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPhotos(photos: List<RoutePhoto>): List<Long>
    
    @Update
    suspend fun updatePhoto(photo: RoutePhoto)
    
    @Delete
    suspend fun deletePhoto(photo: RoutePhoto)
    
    @Query("DELETE FROM route_photos WHERE route_id = :routeId")
    suspend fun deletePhotosByRouteId(routeId: Long)
    
    @Query("SELECT * FROM route_photos WHERE route_id = :routeId ORDER BY order_index ASC")
    fun getPhotosByRouteId(routeId: Long): Flow<List<RoutePhoto>>
    
    @Query("SELECT * FROM route_photos WHERE route_id = :routeId ORDER BY order_index ASC")
    suspend fun getPhotosByRouteIdSync(routeId: Long): List<RoutePhoto>
    
    @Query("SELECT COUNT(*) FROM route_photos WHERE route_id = :routeId")
    suspend fun getPhotoCount(routeId: Long): Int
}
