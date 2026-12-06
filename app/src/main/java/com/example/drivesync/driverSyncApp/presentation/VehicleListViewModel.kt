package com.example.drivesync.driverSyncApp.presentation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.drivesync.driverSyncApp.core.UiState
import com.example.drivesync.driverSyncApp.domain.model.VehicleListModel
import com.example.drivesync.driverSyncApp.domain.usecase.GetVehiclesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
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

    // Compose state rather than a StateFlow so the text field updates synchronously
    // and never drops keystrokes.
    var searchQuery by mutableStateOf("")
        private set

    /** The loaded vehicles, filtered by [searchQuery]. */
    val uiState: StateFlow<UiState<List<VehicleListModel>>> =
        combine(_uiState, snapshotFlow { searchQuery }) { state, query ->
            state.filterBy(query)
        }.stateIn(viewModelScope, SharingStarted.Eagerly, UiState.Loading())

    init {
        getVehicles()
    }

    fun retry() = getVehicles(forceRefresh = true)

    fun onSearchQueryChange(query: String) {
        searchQuery = query
    }

    private fun getVehicles(forceRefresh: Boolean = false) {
        viewModelScope.launch {
            getVehiclesUseCase(forceRefresh).collectLatest { state ->
                _uiState.value = state
            }
        }
    }

    /** Case-insensitive match on vehicle name or model; non-success states pass through. */
    private fun UiState<List<VehicleListModel>>.filterBy(query: String): UiState<List<VehicleListModel>> {
        val trimmed = query.trim()
        if (this !is UiState.Success || trimmed.isEmpty()) return this

        return UiState.Success(
            data.orEmpty().filter { vehicle ->
                vehicle.name.contains(trimmed, ignoreCase = true) ||
                    vehicle.model.contains(trimmed, ignoreCase = true)
            }
        )
    }
}
