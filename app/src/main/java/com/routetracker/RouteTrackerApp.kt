package com.routetracker

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import dagger.hilt.android.HiltAndroidApp
import org.osmdroid.config.Configuration

@HiltAndroidApp
class RouteTrackerApp : Application() {
    override fun onCreate() {
        super.onCreate()

        // Global OSMDroid configuration
        Configuration.getInstance().apply {
            userAgentValue = "RouteTracker/1.0"
            osmdroidBasePath = cacheDir
            osmdroidTileCache = cacheDir
            isMapViewHardwareAccelerated = true
        }

        // Create notification channel for foreground service
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                TrackingForegroundService.CHANNEL_ID,
                "RouteTracker",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Notificacion para tracking de rutas en segundo plano"
                setShowBadge(false)
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }
}