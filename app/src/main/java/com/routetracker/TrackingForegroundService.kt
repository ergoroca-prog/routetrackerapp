package com.routetracker

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.routetracker.presentation.viewmodel.RouteViewModel

/**
 * Foreground Service that keeps GPS tracking alive even when the app is in background.
 * Communicates location updates to RouteViewModel via a companion object callback.
 */
class TrackingForegroundService : Service() {

    private lateinit var locationManager: LocationManager
    private var locationListener: LocationListener? = null

    companion object {
        const val CHANNEL_ID = "route_tracker_channel"
        const val NOTIFICATION_ID = 1
        const val ACTION_START = "com.routetracker.ACTION_START"
        const val ACTION_STOP = "com.routetracker.ACTION_STOP"

        // Callback to send locations to ViewModel
        var onLocationUpdate: ((lat: Double, lng: Double, altitude: Double?, speed: Float?) -> Unit)? = null
        var onFallbackLocation: ((lat: Double, lng: Double) -> Unit)? = null

        fun start(context: Context) {
            val intent = Intent(context, TrackingForegroundService::class.java).apply {
                action = ACTION_START
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            val intent = Intent(context, TrackingForegroundService::class.java).apply {
                action = ACTION_STOP
            }
            context.startService(intent)
        }
    }

    override fun onCreate() {
        super.onCreate()
        locationManager = getSystemService(Context.LOCATION_SERVICE) as LocationManager
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                val notification = createNotification()
                startForeground(NOTIFICATION_ID, notification)
                startLocationUpdates()
            }
            ACTION_STOP -> {
                stopLocationUpdates()
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
        }
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        stopLocationUpdates()
        super.onDestroy()
    }

    private fun startLocationUpdates() {
        locationListener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                onLocationUpdate?.invoke(
                    location.latitude,
                    location.longitude,
                    location.altitude,
                    location.speed
                )
                // Also send fallback location for map marker (even when not tracking)
                onFallbackLocation?.invoke(location.latitude, location.longitude)
            }

            @Deprecated("Deprecated in API 29")
            override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}

            override fun onProviderEnabled(provider: String) {}

            override fun onProviderDisabled(provider: String) {}
        }

        val minTimeMs = 3000L  // 3 seconds between updates
        val minDistanceM = 5f   // 5 meters minimum

        try {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED
            ) {
                // Request GPS updates
                locationManager.requestLocationUpdates(
                    LocationManager.GPS_PROVIDER, minTimeMs, minDistanceM, locationListener!!
                )
                // Also use network provider as fallback for faster first fix
                if (locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                    locationManager.requestLocationUpdates(
                        LocationManager.NETWORK_PROVIDER, minTimeMs, minDistanceM, locationListener!!
                    )
                }
            }
        } catch (e: SecurityException) {
            e.printStackTrace()
        }
    }

    private fun stopLocationUpdates() {
        locationListener?.let { locationManager.removeUpdates(it) }
        locationListener = null
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "RouteTracker",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Notificacion para tracking de rutas en segundo plano"
                setShowBadge(false)
            }
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    private fun createNotification(): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("RouteTracker")
            .setContentText("Registrando ruta...")
            .setSmallIcon(android.R.drawable.ic_menu_mylocation)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOngoing(true)
            .build()
    }
}