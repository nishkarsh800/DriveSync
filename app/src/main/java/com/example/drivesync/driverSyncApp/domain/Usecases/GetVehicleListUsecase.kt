package com.example.drivesync.driverSyncApp.domain.usecase

import com.example.drivesync.driverSyncApp.core.UiState
import com.example.drivesync.driverSyncApp.domain.model.VehicleListModel
import com.example.drivesync.driverSyncApp.domain.repository.VehicleListRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.io.IOException
import javax.inject.Inject

class GetVehiclesUseCase @Inject constructor(
    private val repository: VehicleListRepository
) {

    operator fun invoke(forceRefresh: Boolean = false): Flow<UiState<List<VehicleListModel>>> = flow {

        emit(UiState.Loading<List<VehicleListModel>>())

        try {
            val vehicles = repository.getVehicleList(forceRefresh)

            emit(UiState.Success(vehicles))

        } catch (e: IOException) {
            emit(
                UiState.Error<List<VehicleListModel>>(
                    "Couldn't reach server"
                )
            )

        } catch (e: Exception) {
            emit(
                UiState.Error<List<VehicleListModel>>(
                    e.localizedMessage ?: "Unexpected error occurred"
                )
            )
        }
    }
}
