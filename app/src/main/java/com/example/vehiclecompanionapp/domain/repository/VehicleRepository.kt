package com.example.vehiclecompanionapp.domain.repository

import com.example.vehiclecompanionapp.domain.model.Vehicle
import kotlinx.coroutines.flow.Flow

interface VehicleRepository {

    fun getAllVehicles(): Flow<List<Vehicle>>

    suspend fun getVehicleById(id: Long): Vehicle?

    suspend fun insertVehicle(vehicle: Vehicle): Long

    suspend fun updateVehicle(vehicle: Vehicle)

    suspend fun deleteVehicle(vehicle: Vehicle)
}
