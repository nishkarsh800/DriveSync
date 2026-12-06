package com.example.drivesync.driverSyncApp.di

import android.content.Context
import androidx.room.Room
import com.example.drivesync.driverSyncApp.data.cache.AppDatabase
import com.example.drivesync.driverSyncApp.data.remote.VehicleAPI
import com.example.drivesync.driverSyncApp.data.repository.VehicleListRepositoryImpl
import com.example.drivesync.driverSyncApp.domain.repository.VehicleListRepository
import com.google.firebase.auth.FirebaseAuth
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataModule {

    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance()

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java, "cache-database"
        ).build()
    }

    @Provides
    @Singleton
    fun provideVehicleListRepository(
        vehicleAPI: VehicleAPI,
        db: AppDatabase
    ): VehicleListRepository {
        return VehicleListRepositoryImpl(vehicleAPI, db)
    }
}
