package com.example.vehiclecompanionapp.domain.usecase.vehicle

import com.example.vehiclecompanionapp.domain.model.Vehicle
import com.example.vehiclecompanionapp.domain.repository.VehicleRepository
import com.example.vehiclecompanionapp.util.Result
import com.example.vehiclecompanionapp.util.DataError
import javax.inject.Inject

class SaveVehicleUseCase @Inject constructor(
    private val repository: VehicleRepository
) {
    suspend operator fun invoke(vehicle: Vehicle): Result<Long, DataError.Local> {
        return try {
            // validate vehicle data
            if (!isValid(vehicle)) {
                return Result.Error(DataError.Local.DATABASE_ERROR)
            }

            val id = if (vehicle.id == 0L) {
                repository.insertVehicle(vehicle)
            } else {
                repository.updateVehicle(vehicle)
                vehicle.id
            }
            Result.Success(id)
        } catch (e: Exception) {
            Result.Error(DataError.Local.DATABASE_ERROR)
        }
    }

    private fun isValid(vehicle: Vehicle): Boolean = vehicle.name.isNotBlank()
}

