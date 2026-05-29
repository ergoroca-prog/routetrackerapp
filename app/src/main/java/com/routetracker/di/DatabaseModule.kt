package com.routetracker.di

import android.content.Context
import com.routetracker.data.RouteTrackerDatabase
import com.routetracker.data.dao.RouteDao
import com.routetracker.data.dao.RoutePhotoDao
import com.routetracker.data.dao.RoutePointDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): RouteTrackerDatabase {
        return RouteTrackerDatabase.getDatabase(context)
    }
    
    @Provides
    fun provideRouteDao(database: RouteTrackerDatabase): RouteDao {
        return database.routeDao()
    }
    
    @Provides
    fun provideRoutePointDao(database: RouteTrackerDatabase): RoutePointDao {
        return database.routePointDao()
    }
    
    @Provides
    fun provideRoutePhotoDao(database: RouteTrackerDatabase): RoutePhotoDao {
        return database.routePhotoDao()
    }
}
