package com.example.vehiclecompanionapp.domain.usecase.place

import com.example.vehiclecompanionapp.domain.model.Location
import com.example.vehiclecompanionapp.domain.model.Place
import com.example.vehiclecompanionapp.domain.repository.PlacesRepository
import com.example.vehiclecompanionapp.util.DataError
import com.example.vehiclecompanionapp.util.Result
import javax.inject.Inject

class GetPlaceUseCase @Inject constructor(
    private val repository: PlacesRepository
) {
    suspend operator fun invoke(
        location: Location? = null,
        radiusKm: Double = 5.0
    ): Result<List<Place>, DataError.Network> {
        return repository.getPlaces(location, radiusKm)
    }
}

