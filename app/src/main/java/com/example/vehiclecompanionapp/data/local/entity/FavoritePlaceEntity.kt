package com.example.vehiclecompanionapp.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorite_places")
data class FavoritePlaceEntity(
    @PrimaryKey
    val id: Int,
    val name: String,
    val url: String?,
    val primaryCategoryDisplayName: String?,
    val rating: Int?,
    val imageUrl: String?,
    val longitude: Double?,
    val latitude: Double?,
    val createdAt: Long = System.currentTimeMillis() // remove this
)
