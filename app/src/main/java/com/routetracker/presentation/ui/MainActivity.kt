package com.routetracker.presentation.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.routetracker.presentation.ui.screens.HomeScreen
import com.routetracker.presentation.ui.screens.RoutesListScreen
import com.routetracker.presentation.ui.screens.PlanRouteScreen
import com.routetracker.presentation.ui.screens.TrackingScreen
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RouteTrackerApp()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RouteTrackerApp() {
    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.surface
        ) {
            val navController = rememberNavController()
            
            NavHost(
                navController = navController,
                startDestination = "home"
            ) {
                composable("home") {
                    HomeScreen(
                        onStartTracking = { navController.navigate("tracking") },
                        onPlanRoute = { navController.navigate("plan") },
                        onViewRoutes = { navController.navigate("routes") }
                    )
                }
                composable("tracking") {
                    TrackingScreen(
                        onBack = { navController.popBackStack() },
                        onFinish = { routeId -> navController.popBackStack() }
                    )
                }
                composable("plan") {
                    PlanRouteScreen(
                        onBack = { navController.popBackStack() },
                        onRouteSaved = { navController.popBackStack() }
                    )
                }
                composable("routes") {
                    RoutesListScreen(
                        onBack = { navController.popBackStack() },
                        onRouteSelected = { /* TODO: Navigate to route details */ }
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RouteTrackerAppPreview() {
    RouteTrackerApp()
}
