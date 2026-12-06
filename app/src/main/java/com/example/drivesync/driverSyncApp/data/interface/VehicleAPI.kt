
package com.example.drivesync.driverSyncApp.data.remote

import com.example.drivesync.driverSyncApp.core.Constants
import com.example.drivesync.driverSyncApp.data.dto.VehicleListDto
import com.example.drivesync.driverSyncApp.data.dto.VehicleListDto.VehicleListDtoItem
import retrofit2.http.GET
import retrofit2.http.Path

interface VehicleAPI {

    @GET(Constants.API_ENDPOINT)
    suspend fun getVehicles(): VehicleListDto

    @GET("${Constants.API_ENDPOINT}/{id}")
    suspend fun getVehicleById(
        @Path("id") id: String
    ): VehicleListDtoItem
}
