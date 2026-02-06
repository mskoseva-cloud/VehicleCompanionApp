package com.example.vehiclecompanionapp.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.vehiclecompanionapp.data.local.dao.FavoritePlaceDao
import com.example.vehiclecompanionapp.data.local.dao.VehicleDao
import com.example.vehiclecompanionapp.data.local.entity.FavoritePlaceEntity
import com.example.vehiclecompanionapp.data.local.entity.VehicleEntity

@Database(
    entities = [VehicleEntity::class, FavoritePlaceEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun vehicleDao(): VehicleDao
    abstract fun favoritePlaceDao(): FavoritePlaceDao
}
