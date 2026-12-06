
package com.example.drivesync.driverSyncApp.data.repository

import com.example.drivesync.driverSyncApp.data.dto.toVehicle
import com.example.drivesync.driverSyncApp.data.remote.VehicleAPI
import com.example.drivesync.driverSyncApp.domain.model.VehicleListModel
import com.example.drivesync.driverSyncApp.domain.repository.VehicleListRepository
import javax.inject.Inject

class VehicleListRepositoryImpl @Inject constructor(
    private val apiService: VehicleAPI
) : VehicleListRepository {

    override suspend fun getVehicleList(): List<VehicleListModel> {
        return apiService.getVehicles().map { dto ->
            dto.toVehicle()
        }
    }

    override suspend fun getVehicleById(id: String): VehicleListModel {
        return apiService.getVehicleById(id).toVehicle()
    }
}
