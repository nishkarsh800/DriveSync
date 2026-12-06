package com.example.drivesync.driverSyncApp.domain.usecase

import com.example.drivesync.driverSyncApp.domain.model.VehicleListModel
import com.example.drivesync.driverSyncApp.domain.repository.VehicleListRepository

class FakeVehicleListRepository(
    private val vehicles: List<VehicleListModel> = emptyList(),
    private val error: Exception? = null,
) : VehicleListRepository {

    var lastForceRefresh: Boolean? = null
        private set
    var lastRequestedId: String? = null
        private set

    override suspend fun getVehicleList(forceRefresh: Boolean): List<VehicleListModel> {
        lastForceRefresh = forceRefresh
        error?.let { throw it }
        return vehicles
    }

    override suspend fun getVehicleById(id: String, forceRefresh: Boolean): VehicleListModel {
        lastRequestedId = id
        lastForceRefresh = forceRefresh
        error?.let { throw it }
        return vehicles.first { it.id == id }
    }
}

// Builds a sample vehicle for tests; override only the fields a test cares about.
fun testVehicle(
    id: String = "1",
    name: String = "Tesla Model 3",
    batteryPercentage: Int = 85,
    isOnline: Boolean = true,
) = VehicleListModel(
    batteryPercentage = batteryPercentage,
    currentSpeed = 60,
    id = id,
    isOnline = isOnline,
    lastUpdated = "2026-12-06T10:30:00Z",
    model = "2024",
    name = name,
    odometer = 12500,
    range = 420,
    imageUrl = "https://example.com/$id.jpg",
)
