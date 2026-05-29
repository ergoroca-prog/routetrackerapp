package com.routetracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.routetracker.data.model.Route
import com.routetracker.presentation.ui.screens.HomeScreen
import com.routetracker.presentation.ui.screens.PlanRouteScreen
import com.routetracker.presentation.ui.screens.RouteDetailScreen
import com.routetracker.presentation.ui.screens.RoutesListScreen
import com.routetracker.presentation.ui.screens.TrackingScreen
import com.routetracker.presentation.viewmodel.RouteViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            RouteTrackerAppContent()
        }
    }
}

@Composable
fun RouteTrackerAppContent() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "home"
    ) {
        composable("home") {
            HomeScreen(
                onNavigateToTracking = {
                    navController.navigate("tracking")
                },
                onNavigateToPlanRoute = {
                    navController.navigate("plan_route")
                },
                onNavigateToRoutesList = {
                    navController.navigate("routes_list")
                }
            )
        }
        composable("tracking") {
            TrackingScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
        composable("plan_route") {
            PlanRouteScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
        composable("routes_list") {
            RoutesListScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onRouteClick = { route ->
                    navController.currentBackStackEntry?.savedStateHandle?.set("selected_route", route)
                    navController.navigate("route_detail")
                }
            )
        }
        composable("route_detail") {
            RouteDetailScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}