package com.example.vehiclecompanionapp.domain.model

data class Place(
    val id: Int,
    val name: String,
    val url: String? = null,
    val category: String? = null,
    val rating: Int? = null,
    val imageUrl: String? = null,
    val longitude: Double? = null,
    val latitude: Double? = null,
    val isFavorite: Boolean = false
)

