package com.example.drivesync.driverSyncApp.domain.model

data class VehicleListModel(
    val batteryPercentage: Int,
    val currentSpeed: Int,
    val id: String,
    val isOnline: Boolean,
    val lastUpdated: String,
    val model: String,
    val name: String,
    val odometer: Int,
    val range: Int,
    val imageUrl: String
)
