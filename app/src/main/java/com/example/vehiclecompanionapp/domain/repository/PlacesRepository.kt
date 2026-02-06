package com.example.vehiclecompanionapp.domain.repository

import com.example.vehiclecompanionapp.domain.model.Location
import com.example.vehiclecompanionapp.domain.model.Place
import com.example.vehiclecompanionapp.util.DataError
import com.example.vehiclecompanionapp.util.Result
import kotlinx.coroutines.flow.Flow

interface PlacesRepository {

    suspend fun getPlaces(
        location: Location? = null,
        radiusKm: Double = 5.0
    ): Result<List<Place>, DataError.Network>

    fun getFavoritePlaces(): Flow<List<Place>>

    suspend fun toggleFavorite(place: Place)

    fun isFavorite(poiId: Int): Flow<Boolean>
}


