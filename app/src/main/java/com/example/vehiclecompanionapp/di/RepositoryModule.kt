package com.example.vehiclecompanionapp.di

import com.example.vehiclecompanionapp.data.location.FakeLocationProvider
import com.example.vehiclecompanionapp.data.repository.PlacesRepositoryImpl
import com.example.vehiclecompanionapp.data.repository.VehicleRepositoryImpl
import com.example.vehiclecompanionapp.domain.LocationProvider
import com.example.vehiclecompanionapp.domain.repository.PlacesRepository
import com.example.vehiclecompanionapp.domain.repository.VehicleRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindVehicleRepository(
        impl: VehicleRepositoryImpl
    ): VehicleRepository

    @Binds
    @Singleton
    abstract fun bindPlacesRepository(
        impl: PlacesRepositoryImpl
    ): PlacesRepository

    @Binds
    @Singleton
    abstract fun bindLocationProvider(
        impl: FakeLocationProvider
    ): LocationProvider
}
