package com.routetracker.presentation.ui.screens

import android.content.Intent
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.routetracker.data.model.RouteType
import com.routetracker.presentation.ui.components.OsmdroidMapView
import com.routetracker.presentation.viewmodel.RouteViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrackingScreen(
    onBack: () -> Unit,
    onFinish: (routeId: Long?) -> Unit,
    viewModel: RouteViewModel = hiltViewModel()
) {
    val trackingState by viewModel.trackingState.collectAsState()
    val context = LocalContext.current
    
    var isRunning by remember { mutableStateOf(false) }

    // Sincronizar estado local con ViewModel
    LaunchedEffect(trackingState.isTracking) {
        isRunning = trackingState.isTracking
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        viewModel.updateMessage("Foto capturada")
    }

    val openCamera = {
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        if (intent.resolveActivity(context.packageManager) != null) {
            cameraLauncher.launch(intent)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // BARRA SUPERIOR
        TopAppBar(
            title = { Text("Registrar Ruta") },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.primary
            )
        )

        // MAPA - Ahora con callback de ubicación
        Box(modifier = Modifier.weight(1f)) {
            OsmdroidMapView(
                modifier = Modifier.fillMaxSize(),
                onLocationUpdate = { location ->
                    viewModel.updateLocation(
                        lat = location.latitude,
                        lng = location.longitude,
                        altitude = if (location.hasAltitude()) location.altitude else null,
                        speed = if (location.hasSpeed()) location.speed else null
                    )
                }
            )
            
            if (isRunning) {
                Card(
                    modifier = Modifier.align(Alignment.TopCenter).padding(top = 8.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF4CAF50).copy(alpha = 0.9f))
                ) {
                    Text(
                        text = "● GRABANDO",
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }

        // PANEL DE ESTADÍSTICAS
        Card(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Fila 1: Distancia y Elevación Actual
                Row(horizontalArrangement = Arrangement.SpaceAround, modifier = Modifier.fillMaxWidth()) {
                    TrackingStatItem(
                        "Distancia", 
                        "%.3f km".format(trackingState.distanceKm)
                    )
                    // Elevación del punto actual (último registrado)
                    TrackingStatItem(
                        "Elevación", 
                        "%.0f m".format(trackingState.currentElevation)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                // Fila 2: Tiempos (Total y en Movimiento)
                Row(horizontalArrangement = Arrangement.SpaceAround, modifier = Modifier.fillMaxWidth()) {
                    TrackingStatItem(
                        "Tiempo Total", 
                        formatSeconds(trackingState.totalTimeSeconds)
                    )
                    TrackingStatItem(
                        "En Movimiento", 
                        formatSeconds(trackingState.movingTimeSeconds)
                    )
                }
            }
        }

        // CONTROLES
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Botón Foto
            IconButton(onClick = { openCamera() }) {
                Icon(Icons.Default.CameraAlt, contentDescription = "Foto", tint = MaterialTheme.colorScheme.primary)
            }

            // Botón Iniciar/Pausar
            Button(
                onClick = {
                    if (!isRunning) {
                        isRunning = true
                        viewModel.startTracking(RouteType.BIKE)
                    } else {
                        if (trackingState.isPaused) viewModel.resumeTracking()
                        else viewModel.pauseTracking()
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isRunning) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
                )
            ) {
                Text(text = if (!isRunning) "INICIAR" else if (trackingState.isPaused) "REANUDAR" else "PAUSAR")
            }

            // Botón Finalizar
            Button(
                onClick = {
                    isRunning = false
                    viewModel.finishTracking()
                    onFinish(null)
                },
                enabled = isRunning,
                colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
            ) {
                Icon(Icons.Default.Check, contentDescription = null)
            }
        }
    }
}

// Función auxiliar para convertir Segundos a MM:SS
fun formatSeconds(totalSeconds: Long): String {
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return "%02d:%02d".format(minutes, seconds)
}

@Composable
private fun TrackingStatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, style = MaterialTheme.typography.titleLarge)
        Text(text = label, style = MaterialTheme.typography.bodySmall)
    }
}