package com.routetracker.di

import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    // Add Hilt module bindings here as needed
    // For example: LocationRepository, Database, etc.
}