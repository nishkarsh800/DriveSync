
package com.example.drivesync.driverSyncApp.data.remote

import com.example.drivesync.driverSyncApp.core.Constants
import com.example.drivesync.driverSyncApp.data.dto.VehicleListDto
import retrofit2.http.GET

interface VehicleAPI {

    @GET(Constants.API_ENDPOINT)
    suspend fun getVehicles(): VehicleListDto
}
