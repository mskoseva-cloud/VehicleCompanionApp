package com.example.vehiclecompanionapp.data.mapper

import com.example.vehiclecompanionapp.data.local.entity.VehicleEntity
import com.example.vehiclecompanionapp.domain.model.Vehicle

fun VehicleEntity.toDomain(): Vehicle = Vehicle(
    id = id,
    name = name,
    make = make,
    model = model,
    year = year,
    vin = vin,
    fuelType = fuelType,
    imageUri = imageUri
)

fun Vehicle.toEntity(): VehicleEntity = VehicleEntity(
    id = id,
    name = name,
    make = make,
    model = model,
    year = year,
    vin = vin,
    fuelType = fuelType,
    imageUri = imageUri
)
