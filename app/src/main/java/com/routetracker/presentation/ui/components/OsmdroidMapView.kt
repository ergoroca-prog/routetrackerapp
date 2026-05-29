package com.routetracker.presentation.ui.components

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.app.ActivityCompat
import org.osmdroid.config.Configuration
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay

@Composable
fun OsmdroidMapView(
    modifier: Modifier = Modifier,
    onLocationUpdate: (Location) -> Unit
) {
    val context = LocalContext.current
    Configuration.getInstance().load(context, context.getSharedPreferences("osmdroid", Context.MODE_PRIVATE))
    Configuration.getInstance().userAgentValue = context.packageName

    val locationManager = remember { context.getSystemService(Context.LOCATION_SERVICE) as LocationManager }
    
    // Listener para enviar ubicación al ViewModel
    val locationListener = remember { LocationListener { location -> onLocationUpdate(location) } }

    DisposableEffect(Unit) {
        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            try {
                locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 1000L, 1f, locationListener)
                locationManager.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 1000L, 1f, locationListener)
            } catch (e: SecurityException) {
                // Permisos no concedidos
            }
        }
        onDispose { 
            try { locationManager.removeUpdates(locationListener) } catch (_: Exception) {}
        }
    }

    AndroidView(
        factory = { ctx ->
            MapView(ctx).apply {
                setMultiTouchControls(true)
                controller.setZoom(15.0)
                controller.setCenter(GeoPoint(4.6097, -74.0817))
                
                val overlay = MyLocationNewOverlay(this)
                overlay.enableMyLocation()
                overlays.add(overlay)
            }
        },
        modifier = modifier
    )
}