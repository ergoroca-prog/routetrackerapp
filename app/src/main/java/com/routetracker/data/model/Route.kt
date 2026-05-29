package com.routetracker.data.model

import android.os.Parcelable
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.parcelize.Parcelize
import java.util.Date

@Parcelize
@Entity(tableName = "routes")
data class Route(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    @ColumnInfo(name = "name")
    val name: String,
    
    @ColumnInfo(name = "description")
    val description: String? = null,
    
    @ColumnInfo(name = "type")
    val type: RouteType, // BIKE or TREKKING
    
    @ColumnInfo(name = "start_latitude")
    val startLatitude: Double,
    
    @ColumnInfo(name = "start_longitude")
    val startLongitude: Double,
    
    @ColumnInfo(name = "end_latitude")
    val endLatitude: Double,
    
    @ColumnInfo(name = "end_longitude")
    val endLongitude: Double,
    
    @ColumnInfo(name = "distance_km")
    val distanceKm: Double,
    
    @ColumnInfo(name = "duration_minutes")
    val durationMinutes: Long,
    
    @ColumnInfo(name = "elevation_gain_m")
    val elevationGainM: Double,
    
    @ColumnInfo(name = "elevation_avg_m")
    val elevationAvgM: Double,
    
    @ColumnInfo(name = "difficulty")
    val difficulty: Difficulty, // EASY, MEDIUM, HARD
    
    @ColumnInfo(name = "created_at")
    val createdAt: Date = Date(),
    
    @ColumnInfo(name = "updated_at")
    val updatedAt: Date = Date(),
    
    @ColumnInfo(name = "is_completed")
    val isCompleted: Boolean = false,
    
    @ColumnInfo(name = "photo_count")
    val photoCount: Int = 0
) : Parcelable

enum class RouteType {
    BIKE,
    TREKKING
}

enum class Difficulty {
    EASY,
    MEDIUM,
    HARD
}
