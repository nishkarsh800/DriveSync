package com.example.drivesync.driverSyncApp.domain.usecase

import com.example.drivesync.driverSyncApp.core.UiState
import com.example.drivesync.driverSyncApp.domain.model.VehicleListModel
import com.example.drivesync.driverSyncApp.domain.repository.VehicleListRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.io.IOException
import javax.inject.Inject

class GetVehicleByIdUseCase @Inject constructor(
    private val repository: VehicleListRepository
) {

    operator fun invoke(id: String, forceRefresh: Boolean = false): Flow<UiState<VehicleListModel>> = flow {

        emit(UiState.Loading<VehicleListModel>())

        try {
            val vehicle = repository.getVehicleById(id, forceRefresh)

            emit(UiState.Success(vehicle))

        } catch (e: IOException) {
            emit(
                UiState.Error<VehicleListModel>(
                    "Couldn't reach server"
                )
            )

        } catch (e: Exception) {
            emit(
                UiState.Error<VehicleListModel>(
                    e.localizedMessage ?: "Unexpected error occurred"
                )
            )
        }
    }
}
