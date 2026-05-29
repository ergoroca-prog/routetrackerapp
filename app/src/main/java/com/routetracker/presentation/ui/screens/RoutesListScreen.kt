package com.routetracker.presentation.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.routetracker.R
import com.routetracker.data.model.Route
import com.routetracker.data.model.RouteType
import com.routetracker.presentation.viewmodel.RouteViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoutesListScreen(
    onBack: () -> Unit,
    onRouteSelected: (Route) -> Unit,
    viewModel: RouteViewModel = hiltViewModel()
) {
    val routes by viewModel.routes.collectAsState()
    var searchQuery by remember { mutableStateOf("") }
    var filterType by remember { mutableStateOf<RouteType?>(null) }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Top Bar
        TopAppBar(
            title = {
                Text(
                    text = "📋 Mis Rutas",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold
                    )
                )
            },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                }
            },
            actions = {
                // Filter button
                IconButton(onClick = { /* TODO: Show filter dialog */ }) {
                    Icon(Icons.Default.FilterList, contentDescription = "Filtrar")
                }
            }
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Buscar rutas...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                if (searchQuery.isNotBlank()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Default.Clear, contentDescription = "Limpiar")
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            singleLine = true
        )
        
        // Filter Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = filterType == null,
                onClick = { filterType = null },
                label = { Text("Todas") }
            )
            FilterChip(
                selected = filterType == RouteType.BIKE,
                onClick = { filterType = RouteType.BIKE },
                label = { Text("🚴 Bicicleta") },
                leadingIcon = { Icon(Icons.Default.DirectionsBike, contentDescription = null) }
            )
            FilterChip(
                selected = filterType == RouteType.TREKKING,
                onClick = { filterType = RouteType.TREKKING },
                label = { Text("🥾 Trekking") },
                leadingIcon = { Icon(Icons.Default.Hiking, contentDescription = null) }
            )
        }
        
        // Routes List
        val filteredRoutes = routes.filter { route ->
            val matchesSearch = searchQuery.isBlank() || 
                route.name.contains(searchQuery, ignoreCase = true) ||
                (route.description?.contains(searchQuery, ignoreCase = true) == true)
            val matchesType = filterType == null || route.type == filterType
            matchesSearch && matchesType
        }
        
        if (filteredRoutes.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.Route,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "No hay rutas aún",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "¡Planifica tu primera aventura!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredRoutes) { route ->
                    RouteListItem(
                        route = route,
                        onClick = { onRouteSelected(route) }
                    )
                }
            }
        }
    }
}

@Composable
private fun RouteListItem(
    route: Route,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Route type icon badge
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (route.type == RouteType.BIKE) 
                            Color(0xFF2E7D32).copy(alpha = 0.1f)
                        else Color(0xFF7B1FA2).copy(alpha = 0.1f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (route.type == RouteType.BIKE) 
                        Icons.Default.DirectionsBike else Icons.Default.Hiking,
                    contentDescription = null,
                    tint = if (route.type == RouteType.BIKE) 
                        Color(0xFF2E7D32) else Color(0xFF7B1FA2),
                    modifier = Modifier.size(24.dp)
                )
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            // Route info
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = route.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                
                if (!route.description.isNullOrBlank()) {
                    Text(
                        text = route.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Stats row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "📏 %.1f km".format(route.distanceKm),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "⏱️ ${formatDuration(route.durationMinutes)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "🏔️ %.0f m".format(route.elevationGainM),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            
            // Difficulty badge
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = getDifficultyColor(route.difficulty).copy(alpha = 0.15f),
                modifier = Modifier.padding(start = 8.dp)
            ) {
                Text(
                    text = getDifficultyLabel(route.difficulty),
                    style = MaterialTheme.typography.labelSmall,
                    color = getDifficultyColor(route.difficulty),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
        
        // Photo preview if available
        if (route.photoCount > 0) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                repeat(minOf(route.photoCount, 3)) { index ->
                    AsyncImage(
                        model = null, // TODO: Load actual photo
                        contentDescription = "Foto $index",
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    )
                }
                if (route.photoCount > 3) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "+${route.photoCount - 3}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

private fun getDifficultyColor(difficulty: com.routetracker.data.model.Difficulty): Color {
    return when (difficulty) {
        com.routetracker.data.model.Difficulty.EASY -> Color(0xFF4CAF50)
        com.routetracker.data.model.Difficulty.MEDIUM -> Color(0xFFFF9800)
        com.routetracker.data.model.Difficulty.HARD -> Color(0xFFF44336)
    }
}

private fun getDifficultyLabel(difficulty: com.routetracker.data.model.Difficulty): String {
    return when (difficulty) {
        com.routetracker.data.model.Difficulty.EASY -> "Fácil"
        com.routetracker.data.model.Difficulty.MEDIUM -> "Media"
        com.routetracker.data.model.Difficulty.HARD -> "Difícil"
    }
}

private fun formatDuration(minutes: Long): String {
    return when {
        minutes < 60 -> "${minutes}min"
        minutes < 1440 -> "${minutes / 60}h ${minutes % 60}min"
        else -> "${minutes / 1440}d ${(minutes % 1440) / 60}h"
    }
}
