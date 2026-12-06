package com.example.drivesync.driverSyncApp.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.drivesync.driverSyncApp.core.UiState
import com.example.drivesync.driverSyncApp.domain.model.VehicleListModel
import com.example.drivesync.driverSyncApp.domain.usecase.GetVehicleByIdUseCase
import com.example.drivesync.driverSyncApp.presentation.navigation.DriveSyncDestinations
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class VehicleDetailsViewModel @Inject constructor(
    private val getVehicleByIdUseCase: GetVehicleByIdUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    // Filled by Navigation from the "vehicle/{vehicleId}" route.
    private val vehicleId: String =
        checkNotNull(savedStateHandle[DriveSyncDestinations.VEHICLE_ID_ARG])

    private val _uiState =
        MutableStateFlow<UiState<VehicleListModel>>(
            UiState.Loading()
        )

    val uiState: StateFlow<UiState<VehicleListModel>> =
        _uiState.asStateFlow()

    private var fetchJob: Job? = null

    init {
        getVehicleById(vehicleId)
    }

    /** Used by the refresh button, pull-to-refresh and the error screen's retry. */
    fun refresh() = getVehicleById(vehicleId, forceRefresh = true)

    private fun getVehicleById(id: String, forceRefresh: Boolean = false) {
        fetchJob?.cancel()
        fetchJob = viewModelScope.launch {
            getVehicleByIdUseCase(id, forceRefresh).collectLatest { state ->
                // Keep the vehicle already on screen while refreshing or after a failed refresh.
                val current = _uiState.value.data
                _uiState.value = when (state) {
                    is UiState.Loading -> UiState.Loading(current)
                    is UiState.Error -> UiState.Error(state.message.orEmpty(), current)
                    is UiState.Success -> state
                }
            }
        }
    }
}
