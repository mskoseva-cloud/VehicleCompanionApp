package com.example.vehiclecompanionapp.domain.usecase.place

import com.example.vehiclecompanionapp.domain.model.Place
import com.example.vehiclecompanionapp.domain.repository.PlacesRepository
import com.example.vehiclecompanionapp.util.DataError
import com.example.vehiclecompanionapp.util.Result
import javax.inject.Inject

class ToggleFavouritePlaceUseCase @Inject constructor(
    private val repository: PlacesRepository
) {
    suspend operator fun invoke(place: Place): Result<Unit, DataError.Local> {
        return try {
            repository.toggleFavorite(place)
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(DataError.Local.DATABASE_ERROR)
        }
    }
}

