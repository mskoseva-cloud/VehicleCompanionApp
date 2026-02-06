package com.example.vehiclecompanionapp.domain.usecase.vehicle

import com.example.vehiclecompanionapp.domain.model.Vehicle
import com.example.vehiclecompanionapp.domain.repository.VehicleRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetAllVehiclesUseCase @Inject constructor(
    private val repository: VehicleRepository
) {
    operator fun invoke(): Flow<List<Vehicle>> {
        return repository.getAllVehicles()
    }
}
