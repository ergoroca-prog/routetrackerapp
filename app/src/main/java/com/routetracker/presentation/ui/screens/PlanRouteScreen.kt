package com.routetracker.presentation.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.routetracker.R
import com.routetracker.data.model.Difficulty
import com.routetracker.data.model.RouteType
import com.routetracker.presentation.viewmodel.RouteViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlanRouteScreen(
    onBack: () -> Unit,
    onRouteSaved: () -> Unit,
    viewModel: RouteViewModel = hiltViewModel()
) {
    val planningState by viewModel.planningState.collectAsState()
    val uiMessage by viewModel.uiMessage.collectAsState()
    
    var routeName by remember { mutableStateOf("") }
    var routeDescription by remember { mutableStateOf("") }
    var startPointInput by remember { mutableStateOf("") }
    var endPointInput by remember { mutableStateOf("") }
    
    // Show snackbar for messages
    uiMessage?.let { message ->
        LaunchedEffect(message) {
            // TODO: Show Snackbar
            viewModel.clearMessage()
        }
    }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Top Bar
        TopAppBar(
            title = {
                Text(
                    text = stringResource(R.string.plan_title),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold
                    )
                )
            },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                }
            }
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Route Type Selector
        Text(
            text = "Tipo de Actividad",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = planningState.routeType == RouteType.BIKE,
                onClick = { viewModel.setRouteType(RouteType.BIKE) },
                label = { Text(stringResource(R.string.route_type_bike)) },
                leadingIcon = { Icon(Icons.Default.DirectionsBike, contentDescription = null) }
            )
            FilterChip(
                selected = planningState.routeType == RouteType.TREKKING,
                onClick = { viewModel.setRouteType(RouteType.TREKKING) },
                label = { Text(stringResource(R.string.route_type_trekking)) },
                leadingIcon = { Icon(Icons.Default.Hiking, contentDescription = null) }
            )
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Point A Input
        Text(
            text = stringResource(R.string.plan_point_a),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        OutlinedTextField(
            value = startPointInput,
            onValueChange = { 
                startPointInput = it
                // TODO: Parse coordinates or search location
            },
            placeholder = { Text(stringResource(R.string.plan_search_hint)) },
            leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null) },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // Point B Input
        Text(
            text = stringResource(R.string.plan_point_b),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        OutlinedTextField(
            value = endPointInput,
            onValueChange = { 
                endPointInput = it
                // TODO: Parse coordinates or search location
            },
            placeholder = { Text(stringResource(R.string.plan_search_hint)) },
            leadingIcon = { Icon(Icons.Default.Flag, contentDescription = null) },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // Calculate Button
        Button(
            onClick = {
                // TODO: Parse coordinates from inputs and call viewModel
                // For demo, using sample coordinates
                viewModel.setStartPoint(-33.4489, -70.6693) // Santiago, CL
                viewModel.setEndPoint(-33.4372, -70.6506)
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = startPointInput.isNotBlank() && endPointInput.isNotBlank()
        ) {
            Icon(Icons.Default.Calculate, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(stringResource(R.string.btn_calculate))
        }
        
        // Results Card (shown when calculated)
        if (planningState.calculatedDistance != null) {
            Spacer(modifier = Modifier.height(24.dp))
            
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text(
                        text = "📊 Resultados del Cálculo",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    ResultRow(
                        label = stringResource(R.string.route_distance),
                        value = "%.2f km".format(planningState.calculatedDistance!!)
                    )
                    ResultRow(
                        label = stringResource(R.string.route_duration),
                        value = formatDuration(planningState.calculatedDuration!!)
                    )
                    ResultRow(
                        label = stringResource(R.string.route_elevation),
                        value = "%.0f m".format(planningState.calculatedElevation!!)
                    )
                    ResultRow(
                        label = stringResource(R.string.route_difficulty),
                        value = when (planningState.calculatedDifficulty) {
                            Difficulty.EASY -> "🟢 Fácil"
                            Difficulty.MEDIUM -> "🟡 Media"
                            Difficulty.HARD -> "🔴 Difícil"
                            null -> "-"
                        }
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.weight(1f))
        
        // Route Name and Save
        if (planningState.calculatedDistance != null) {
            OutlinedTextField(
                value = routeName,
                onValueChange = { routeName = it },
                label = { Text(stringResource(R.string.route_name_hint)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            OutlinedTextField(
                value = routeDescription,
                onValueChange = { routeDescription = it },
                label = { Text(stringResource(R.string.route_description_hint)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp),
                maxLines = 3
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Button(
                onClick = {
                    if (routeName.isNotBlank()) {
                        viewModel.savePlannedRoute(routeName, routeDescription.ifBlank { null })
                        onRouteSaved()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = routeName.isNotBlank()
            ) {
                Icon(Icons.Default.Save, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.btn_save_route))
            }
        }
    }
}

@Composable
private fun ResultRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}

private fun formatDuration(minutes: Long): String {
    return when {
        minutes < 60 -> "$minutes min"
        minutes < 1440 -> "${minutes / 60}h ${minutes % 60}min"
        else -> "${minutes / 1440}d ${(minutes % 1440) / 60}h"
    }
}
