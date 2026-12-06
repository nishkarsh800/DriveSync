package com.example.drivesync.driverSyncApp.domain.repository

import com.example.drivesync.driverSyncApp.domain.model.VehicleListModel

interface VehicleListRepository {

    suspend fun getVehicleList(): List<VehicleListModel>
}
