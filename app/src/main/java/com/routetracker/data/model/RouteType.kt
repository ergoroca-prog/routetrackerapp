package com.routetracker.data.model

import java.io.Serializable

enum class RouteType(val displayName: String) : Serializable {
    CYCLING("Ciclismo"),
    TREKKING("Trekking"),
    RUNNING("Running"),
    OTHER("Otro")
}