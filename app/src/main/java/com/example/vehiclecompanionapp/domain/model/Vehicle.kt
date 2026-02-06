package com.example.vehiclecompanionapp.domain.model

data class Vehicle(
    val id: Long = 0,
    val name: String,
    val make: String? = null,
    val model: String? = null,
    val year: Int? = null,
    val vin: String? = null,
    val fuelType: String? = null,
    val imageUri: String? = null
)
