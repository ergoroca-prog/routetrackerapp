package com.routetracker.domain.usecase

import com.routetracker.data.model.Route
import com.routetracker.data.repository.RouteRepository
import javax.inject.Inject

class SaveRouteUseCase @Inject constructor(
    private val repository: RouteRepository
) {
    suspend operator fun invoke(route: Route): Long {
        return repository.insertRoute(route)
    }
}
