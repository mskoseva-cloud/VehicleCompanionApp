package com.example.vehiclecompanionapp.data.repository

import com.example.vehiclecompanionapp.data.local.dao.FavoritePlaceDao
import com.example.vehiclecompanionapp.data.local.entity.FavoritePlaceEntity
import com.example.vehiclecompanionapp.data.mapper.toDomain
import com.example.vehiclecompanionapp.data.mapper.toFavoriteEntity
import com.example.vehiclecompanionapp.data.remote.api.RoadTrippersApi
import com.example.vehiclecompanionapp.data.remote.model.PoiDto
import com.example.vehiclecompanionapp.domain.LocationProvider
import com.example.vehiclecompanionapp.domain.model.Location
import com.example.vehiclecompanionapp.domain.model.Place
import com.example.vehiclecompanionapp.domain.repository.PlacesRepository
import com.example.vehiclecompanionapp.util.DataError
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException
import com.example.vehiclecompanionapp.util.Result
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PlacesRepositoryImpl @Inject constructor(
    private val api: RoadTrippersApi,
    private val favoritePoiDao: FavoritePlaceDao,
    private val locationProvider: LocationProvider
) : PlacesRepository {

    override suspend fun getPlaces(
        location: Location?,
        radiusKm: Double
    ): Result<List<Place>, DataError.Network> {
        return try {
            val searchLocation = location ?: getCurrentOrDefaultLocation()
            // Create bounding box around location
            val boundingBox = searchLocation.toBoundingBox(radiusKm)
            val (swCorner, neCorner) = boundingBox.toApiStrings()

            val response = api.getPlaces(
                swCorner = swCorner,
                neCorner = neCorner
            )

            val favoritesMap = favoritePoiDao.getAllFavorites()
                .first()
                .associate { it.id to true }

            val places = response.pois.map { dto ->
                dto.toDomain(isFavorite = favoritesMap[dto.id] ?: false)
            }
            Result.Success(places)
        } catch (e: IOException) {
            Result.Error(DataError.Network.NO_INTERNET)
        } catch (e: Exception) {
            when {
                e.message?.contains("timeout", ignoreCase = true) == true ->
                    Result.Error(DataError.Network.REQUEST_TIMEOUT)

                e.message?.contains("500", ignoreCase = true) == true ->
                    Result.Error(DataError.Network.SERVER_ERROR)

                else -> Result.Error(DataError.Network.UNKNOWN)
            }
        }
    }

    override fun getFavoritePlaces(): Flow<List<Place>> {
        return favoritePoiDao.getAllFavorites().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun toggleFavorite(place: Place) {
        val existing = favoritePoiDao.getFavoriteById(place.id)
        if (existing != null) {
            favoritePoiDao.deleteFavoriteById(place.id)
        } else {
            favoritePoiDao.insertFavorite(place.toFavoriteEntity())
        }
    }

    override fun isFavorite(poiId: Int): Flow<Boolean> {
        return favoritePoiDao.isFavorite(poiId)
    }

    private suspend fun getCurrentOrDefaultLocation(): Location {
        return when (val result = locationProvider.getCurrentLocation()) {
            is Result.Success -> result.data
            is Result.Error -> Location.DEFAULT // Fallback to Cincinnati
        }
    }
}
