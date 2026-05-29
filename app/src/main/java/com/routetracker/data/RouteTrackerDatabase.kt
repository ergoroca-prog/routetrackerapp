package com.routetracker.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.routetracker.data.dao.RouteDao
import com.routetracker.data.dao.RoutePhotoDao
import com.routetracker.data.dao.RoutePointDao
import com.routetracker.data.model.Route
import com.routetracker.data.model.RoutePhoto
import com.routetracker.data.model.RoutePoint
import com.routetracker.utils.Converters

@Database(
    entities = [Route::class, RoutePoint::class, RoutePhoto::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class RouteTrackerDatabase : RoomDatabase() {
    
    abstract fun routeDao(): RouteDao
    abstract fun routePointDao(): RoutePointDao
    abstract fun routePhotoDao(): RoutePhotoDao
    
    companion object {
        @Volatile
        private var INSTANCE: RouteTrackerDatabase? = null
        
        fun getDatabase(context: Context): RouteTrackerDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    RouteTrackerDatabase::class.java,
                    "route_tracker.db"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
