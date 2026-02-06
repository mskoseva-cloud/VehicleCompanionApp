package com.example.vehiclecompanionapp.data.mapper

import com.example.vehiclecompanionapp.data.local.entity.FavoritePlaceEntity
import com.example.vehiclecompanionapp.data.remote.model.PoiDto
import com.example.vehiclecompanionapp.domain.model.Place

fun PoiDto.toDomain(isFavorite: Boolean = false) = Place(
    id = id,
    name = name,
    url = url,
    category = primaryCategoryDisplayName,
    rating = rating?.toInt(),
    imageUrl = v320x320url,
    longitude = loc?.getOrNull(0),
    latitude = loc?.getOrNull(1),
    isFavorite = isFavorite
)

fun FavoritePlaceEntity.toDomain() = Place(
    id = id,
    name = name,
    url = url,
    category = primaryCategoryDisplayName,
    rating = rating,
    imageUrl = imageUrl,
    longitude = longitude,
    latitude = latitude,
    isFavorite = true
)

fun Place.toFavoriteEntity() = FavoritePlaceEntity(
    id = id,
    name = name,
    url = url,
    primaryCategoryDisplayName = category,
    rating = rating,
    imageUrl = imageUrl,
    longitude = longitude,
    latitude = latitude
)
