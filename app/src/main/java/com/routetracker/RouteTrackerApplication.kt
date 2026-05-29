package com.routetracker

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class RouteTrackerApplication : Application() {
    // Hilt will initialize the dependency injection here
}
