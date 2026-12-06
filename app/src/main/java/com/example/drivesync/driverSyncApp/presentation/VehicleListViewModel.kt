package com.example.drivesync.driverSyncApp.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.drivesync.driverSyncApp.core.UiState
import com.example.drivesync.driverSyncApp.domain.model.VehicleListModel
import com.example.drivesync.driverSyncApp.domain.usecase.GetVehiclesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class VehicleListViewModel @Inject constructor(
    private val getVehiclesUseCase: GetVehiclesUseCase
) : ViewModel() {

    private val _uiState =
        MutableStateFlow<UiState<List<VehicleListModel>>>(
            UiState.Loading()
        )

    val uiState: StateFlow<UiState<List<VehicleListModel>>> =
        _uiState.asStateFlow()

    init {
        getVehicles()
    }

    fun retry() = getVehicles(forceRefresh = true)

    private fun getVehicles(forceRefresh: Boolean = false) {
        viewModelScope.launch {
            getVehiclesUseCase(forceRefresh).collectLatest { state ->
                _uiState.value = state
            }
        }
    }
}