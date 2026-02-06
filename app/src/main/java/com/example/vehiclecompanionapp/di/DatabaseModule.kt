package com.example.vehiclecompanionapp.di

import android.content.Context
import androidx.room.Room
import com.example.vehiclecompanionapp.data.local.dao.FavoritePlaceDao
import com.example.vehiclecompanionapp.data.local.dao.VehicleDao
import com.example.vehiclecompanionapp.data.local.database.AppDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
 object DatabaseModule {
    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "vehicle_companion_db"
        ).build()
    }

    @Provides
    fun provideVehicleDao(database: AppDatabase): VehicleDao {
        return database.vehicleDao()
    }

    @Provides
    fun provideFavoritePoiDao(database: AppDatabase): FavoritePlaceDao {
        return database.favoritePlaceDao()
    }
}
