package com.example.drivesync.driverSyncApp.di

import com.example.drivesync.driverSyncApp.data.remote.VehicleAPI
import com.example.drivesync.driverSyncApp.data.repository.VehicleListRepositoryImpl
import com.example.drivesync.driverSyncApp.domain.repository.VehicleListRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataModule {

    @Provides
    @Singleton
    fun provideVehicleListRepository(
        vehicleAPI: VehicleAPI
    ): VehicleListRepository {
        return VehicleListRepositoryImpl(vehicleAPI)
    }
}
