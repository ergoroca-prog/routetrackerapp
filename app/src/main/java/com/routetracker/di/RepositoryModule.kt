package com.routetracker.di

import com.routetracker.data.dao.RouteDao
import com.routetracker.data.dao.RoutePhotoDao
import com.routetracker.data.dao.RoutePointDao
import com.routetracker.data.repository.RouteRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {
    
    @Provides
    @Singleton
    fun provideRouteRepository(
        routeDao: RouteDao,
        routePointDao: RoutePointDao,
        routePhotoDao: RoutePhotoDao
    ): RouteRepository {
        return RouteRepository(routeDao, routePointDao, routePhotoDao)
    }
}
