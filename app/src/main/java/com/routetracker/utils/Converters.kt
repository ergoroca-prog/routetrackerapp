package com.routetracker.utils

import androidx.room.TypeConverter
import com.routetracker.data.model.Difficulty
import com.routetracker.data.model.RouteType
import java.util.Date

class Converters {
    
    @TypeConverter
    fun fromTimestamp(value: Long?): Date? {
        return value?.let { Date(it) }
    }
    
    @TypeConverter
    fun dateToTimestamp(date: Date?): Long? {
        return date?.time
    }
    
    @TypeConverter
    fun fromRouteType(type: RouteType): String {
        return type.name
    }
    
    @TypeConverter
    fun toRouteType(value: String): RouteType {
        return RouteType.valueOf(value)
    }
    
    @TypeConverter
    fun fromDifficulty(difficulty: Difficulty): String {
        return difficulty.name
    }
    
    @TypeConverter
    fun toDifficulty(value: String): Difficulty {
        return Difficulty.valueOf(value)
    }
}
