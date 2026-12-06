package com.example.drivesync.driverSyncApp.domain.repository

import com.example.drivesync.driverSyncApp.domain.model.VehicleListModel

interface VehicleListRepository {

    suspend fun getVehicleList(forceRefresh: Boolean = false): List<VehicleListModel>

    suspend fun getVehicleById(id: String, forceRefresh: Boolean = false): VehicleListModel
}
