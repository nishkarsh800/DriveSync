
package com.example.drivesync.driverSyncApp.data.dto

import com.example.drivesync.driverSyncApp.domain.model.VehicleListModel

class VehicleListDto :
    ArrayList<VehicleListDto.VehicleListDtoItem>() {

    data class VehicleListDtoItem(
        val batteryPercentage: Int,
        val currentSpeed: Int,
        val id: String,
        val isOnline: Boolean,
        val lastUpdated: String,
        val model: String,
        val name: String,
        val odometer: Int,
        val range: Int,
        val url: String
    )
}

fun VehicleListDto.VehicleListDtoItem.toVehicle(): VehicleListModel {
    return VehicleListModel(
        batteryPercentage = batteryPercentage,
        currentSpeed = currentSpeed,
        id = id,
        isOnline = isOnline,
        lastUpdated = lastUpdated,
        model = model,
        name = name,
        odometer = odometer,
        range = range,
        imageUrl = url
    )
}
