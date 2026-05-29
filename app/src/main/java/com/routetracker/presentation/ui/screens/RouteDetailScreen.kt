package com.routetracker.presentation.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color as ComposeColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.routetracker.data.model.Route
import com.routetracker.data.model.RoutePoint
import com.routetracker.presentation.viewmodel.RouteViewModel
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline
import org.osmdroid.views.overlay.ScaleBarOverlay
import android.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlin.math.*

@Composable
fun RouteDetailScreen(
    onNavigateBack: () -> Unit,
    viewModel: RouteViewModel = viewModel()
) {
    val route by viewModel.selectedRoute.collectAsState()
    val context = LocalContext.current

    if (route == null) {
        Box(modifier = Modifier.fillMaxSize().background(ComposeColor(0xFF1A1A2E)),
            contentAlignment = Alignment.Center) {
            Text("Selecciona una ruta primero", color = ComposeColor.Gray)
        }
        return
    }

    val currentRoute = route!!
    val points = currentRoute.points
    var selectedPointAIndex by remember { mutableStateOf(0) }
    var selectedPointBIndex by remember { mutableStateOf(points.size - 1) }

    // Ensure indices are valid
    if (selectedPointBIndex >= points.size) selectedPointBIndex = points.size - 1
    if (selectedPointAIndex >= selectedPointBIndex) selectedPointAIndex = 0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ComposeColor(0xFF1A1A2E))
    ) {
        // Top bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = {
                viewModel.clearSelectedRoute()
                onNavigateBack()
            }) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Volver", tint = ComposeColor.White)
            }
            Text(
                text = currentRoute.name,
                color = ComposeColor.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }

        // Map showing the route
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
        ) {
            val mapView = remember {
                MapView(context).apply {
                    setTileSource(TileSourceFactory.USGS_SAT)
                    setMultiTouchControls(true)
                    isTilesScaledToDpi = true
                    controller.setZoom(15.0)
                    val scaleBar = ScaleBarOverlay(this)
                    scaleBar.setAlignBottom(true)
                    scaleBar.setAlignRight(true)
                    overlays.add(scaleBar)
                    minZoomLevel = 3.0
                    maxZoomLevel = 19.0
                }
            }

            LaunchedEffect(currentRoute) {
                mapView.overlays.clear()
                // Add scale bar back
                val scaleBar = ScaleBarOverlay(mapView)
                scaleBar.setAlignBottom(true)
                scaleBar.setAlignRight(true)
                mapView.overlays.add(scaleBar)

                if (points.isNotEmpty()) {
                    val geoPoints = points.map { GeoPoint(it.lat, it.lng) }

                    val polyline = Polyline().apply {
                        setPoints(geoPoints)
                        outlinePaint.color = Color.rgb(76, 175, 80)
                        outlinePaint.strokeWidth = 6f
                        outlinePaint.isAntiAlias = true
                    }
                    mapView.overlays.add(polyline)

                    // Start marker
                    val startMarker = Marker(mapView).apply {
                        position = geoPoints.first()
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                        title = "Inicio: ${currentRoute.name}"
                        icon = context.resources.getDrawable(
                            org.osmdroid.library.R.drawable.marker_default, null
                        )
                    }
                    mapView.overlays.add(startMarker)

                    // End marker
                    val endMarker = Marker(mapView).apply {
                        position = geoPoints.last()
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                        title = "Fin"
                        icon = context.resources.getDrawable(
                            org.osmdroid.library.R.drawable.marker_default, null
                        )
                    }
                    mapView.overlays.add(endMarker)

                    // Center on route
                    val center = geoPoints[geoPoints.size / 2]
                    mapView.controller.setCenter(center)
                    mapView.controller.setZoom(14.0)
                }
                mapView.invalidate()
            }

            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { mapView }
            )
        }

        // Route info section
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // General stats
            Text(
                text = "Resumen de la ruta",
                color = ComposeColor.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))

            StatRow("Distancia total:", String.format("%.2f km", currentRoute.distanceKm))
            StatRow("Duracion total:", formatDurationLong(currentRoute.durationSeconds))
            StatRow("Tiempo en movimiento:", formatDurationLong(currentRoute.movingTimeSeconds))
            StatRow("Velocidad media:", String.format("%.1f km/h", currentRoute.averageSpeedKmh))
            StatRow("Ritmo medio:", currentRoute.averagePaceMinPerKm)
            StatRow("Elevacion maxima:", String.format("%.0f m", currentRoute.maxElevation))
            StatRow("Elevacion minima:", String.format("%.0f m", currentRoute.minElevation))
            StatRow("Desnivel total:", String.format("%.0f m", currentRoute.elevationGain))
            StatRow("Puntos registrados:", "${points.size}")
            StatRow("Fecha:", currentRoute.formattedDate)

            Spacer(modifier = Modifier.height(24.dp))

            // Point A/B Analysis
            if (points.size >= 2) {
                Text(
                    text = "Analisis punto A → B",
                    color = ComposeColor.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))

                // Point A selector
                Text("Punto A (inicio):", color = ComposeColor.Gray, fontSize = 14.sp)
                Text(
                    text = "Punto #${selectedPointAIndex + 1}",
                    color = ComposeColor.White,
                    fontSize = 14.sp
                )
                Slider(
                    value = selectedPointAIndex.toFloat(),
                    onValueChange = {
                        selectedPointAIndex = it.toInt().coerceIn(0, selectedPointBIndex - 1)
                    },
                    valueRange = 0f..(points.size - 1).toFloat(),
                    steps = (points.size - 1).coerceAtLeast(1),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(4.dp))

                // Point B selector
                Text("Punto B (fin):", color = ComposeColor.Gray, fontSize = 14.sp)
                Text(
                    text = "Punto #${selectedPointBIndex + 1}",
                    color = ComposeColor.White,
                    fontSize = 14.sp
                )
                Slider(
                    value = selectedPointBIndex.toFloat(),
                    onValueChange = {
                        selectedPointBIndex = it.toInt().coerceIn(selectedPointAIndex + 1, points.size - 1)
                    },
                    valueRange = 0f..(points.size - 1).toFloat(),
                    steps = (points.size - 1).coerceAtLeast(1),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Calculate A→B stats
                val pointA = points[selectedPointAIndex]
                val pointB = points[selectedPointBIndex]
                val segmentPoints = points.subList(selectedPointAIndex, selectedPointBIndex + 1)

                val segDistance = calculateSegmentDistance(segmentPoints)
                val segElevA = pointA.elevationM ?: 0.0
                val segElevB = pointB.elevationM ?: 0.0
                val segElevDiff = segElevB - segElevA
                val segIncline = if (segDistance > 0) (segElevDiff / (segDistance * 1000)) * 100 else 0.0
                val segTimeSec = (pointB.timestamp - pointA.timestamp) / 1000
                val segSpeed = if (segTimeSec > 0) (segDistance / (segTimeSec / 3600.0)) else 0.0
                val segPace = if (segDistance > 0) {
                    val paceMin = (segTimeSec.toDouble() / 60.0) / segDistance
                    val mins = paceMin.toInt()
                    val secs = ((paceMin - mins) * 60).toInt()
                    "$mins:$secs min/km"
                } else {
                    "--:--"
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = ComposeColor(0xFF16213E)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        StatRow("Distancia A→B:", String.format("%.3f km", segDistance))
                        StatRow("Tiempo A→B:", formatDurationLong(segTimeSec))
                        StatRow("Velocidad A→B:", String.format("%.1f km/h", segSpeed))
                        StatRow("Ritmo A→B:", segPace)
                        StatRow("Elevacion A:", String.format("%.1f m", segElevA))
                        StatRow("Elevacion B:", String.format("%.1f m", segElevB))
                        StatRow("Desnivel A→B:", String.format("%+.1f m", segElevDiff))
                        val inclineColor = when {
                            segIncline > 5 -> ComposeColor(0xFFF44336) // steep
                            segIncline > 2 -> ComposeColor(0xFFFF9800) // moderate
                            segIncline > 0 -> ComposeColor(0xFF4CAF50) // slight
                            else -> ComposeColor(0xFF2196F3) // downhill
                        }
                        Text(
                            text = "Inclinacion promedio:",
                            color = ComposeColor.Gray,
                            fontSize = 13.sp
                        )
                        Text(
                            text = "${String.format("%.1f", segIncline)}%",
                            color = inclineColor,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = when {
                                segIncline > 10 -> "Puerto de montaña"
                                segIncline > 5 -> "Subida exigente"
                                segIncline > 2 -> "Subida moderada"
                                segIncline > 0 -> "Subida suave"
                                segIncline > -2 -> "Descenso suave"
                                else -> "Descenso pronunciado"
                            },
                            color = ComposeColor.Gray,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun StatRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, color = ComposeColor.Gray, fontSize = 14.sp)
        Text(text = value, color = ComposeColor.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}

private fun calculateSegmentDistance(points: List<RoutePoint>): Double {
    if (points.size < 2) return 0.0
    var total = 0.0
    for (i in 1 until points.size) {
        total += haversineDistance(points[i - 1].lat, points[i - 1].lng, points[i].lat, points[i].lng)
    }
    return total
}

private fun haversineDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
    val r = 6371.0
    val dLat = Math.toRadians(lat2 - lat1)
    val dLon = Math.toRadians(lon2 - lon1)
    val a = sin(dLat / 2.0).pow(2.0) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2.0).pow(2.0)
    val c = 2.0 * atan2(sqrt(a), sqrt(1.0 - a))
    return r * c
}

private fun formatDurationLong(seconds: Long): String {
    if (seconds <= 0) return "00:00:00"
    val hrs = seconds / 3600
    val mins = (seconds % 3600) / 60
    val secs = seconds % 60
    return String.format("%02d:%02d:%02d", hrs, mins, secs)
}