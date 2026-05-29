package com.routetracker.domain.usecase

import com.routetracker.data.model.Route
import com.routetracker.data.repository.RouteRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetAllRoutesUseCase @Inject constructor(
    private val repository: RouteRepository
) {
    operator fun invoke(): Flow<List<Route>> = repository.getAllRoutes()
}
