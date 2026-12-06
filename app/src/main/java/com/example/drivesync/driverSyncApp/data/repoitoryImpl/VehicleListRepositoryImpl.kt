
package com.example.drivesync.driverSyncApp.data.repository

import com.example.drivesync.driverSyncApp.core.Constants
import com.example.drivesync.driverSyncApp.data.cache.AppDatabase
import com.example.drivesync.driverSyncApp.data.cache.ResponseUtil.computeResponse
import com.example.drivesync.driverSyncApp.data.dto.VehicleListDto
import com.example.drivesync.driverSyncApp.data.dto.VehicleListDto.VehicleListDtoItem
import com.example.drivesync.driverSyncApp.data.dto.toVehicle
import com.example.drivesync.driverSyncApp.data.remote.VehicleAPI
import com.example.drivesync.driverSyncApp.domain.model.VehicleListModel
import com.example.drivesync.driverSyncApp.domain.repository.VehicleListRepository
import com.google.gson.Gson
import kotlinx.coroutines.CancellationException
import javax.inject.Inject

class VehicleListRepositoryImpl @Inject constructor(
    private val apiService: VehicleAPI,
    private val db: AppDatabase
) : VehicleListRepository {

    private val gson = Gson()

    override suspend fun getVehicleList(forceRefresh: Boolean): List<VehicleListModel> {
        val url = Constants.BASE_URL + Constants.API_ENDPOINT
        val cachedData = fetchData(url, forceRefresh) { apiService.getVehicles() }
        // Parse cached JSON back to the DTO and map it to the domain model
        return gson.fromJson(cachedData, VehicleListDto::class.java).map { dto ->
            dto.toVehicle()
        }
    }

    override suspend fun getVehicleById(id: String, forceRefresh: Boolean): VehicleListModel {
        val url = Constants.BASE_URL + Constants.API_ENDPOINT + "/" + id
        val cachedData = fetchData(url, forceRefresh) { apiService.getVehicleById(id) }
        return gson.fromJson(cachedData, VehicleListDtoItem::class.java).toVehicle()
    }

    private suspend fun fetchData(
        url: String,
        forceRefresh: Boolean,
        apiCall: suspend () -> Any
    ): String {
        val cachedData = db.dataCacheDao().getCache(url)
        if (!forceRefresh && cachedData != null &&
            System.currentTimeMillis() - cachedData.timestamp < Constants.CACHE_VALIDITY
        ) {
            return cachedData.json // Return cached data if still valid.
        }
        return try {
            computeResponse(apiCall(), url, db)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // Offline on a normal load: show the last cached copy, even if it has expired.
            // A user-requested refresh rethrows so the UI can say the refresh failed.
            if (forceRefresh || cachedData == null) throw e
            cachedData.json
        }
    }
}
