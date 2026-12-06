package com.example.drivesync.driverSyncApp.presentation.dashboard

import android.content.res.Configuration
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.drivesync.R
import com.example.drivesync.driverSyncApp.core.UiState
import com.example.drivesync.driverSyncApp.domain.model.VehicleListModel
import com.example.drivesync.driverSyncApp.presentation.VehicleListViewModel
import com.example.drivesync.driverSyncApp.presentation.dashboard.components.DashboardEmpty
import com.example.drivesync.driverSyncApp.presentation.dashboard.components.ErrorView
import com.example.drivesync.driverSyncApp.presentation.dashboard.components.VehicleCard
import com.example.drivesync.driverSyncApp.presentation.dashboard.components.LoadingCard
import com.example.drivesync.ui.theme.DriveSyncTheme

/** Cards never get narrower than this; wider screens get more columns. */
private val MinCardWidth = 300.dp
private val ScreenGutter = 16.dp
private val CardSpacing = 16.dp
private const val SKELETON_CARD_COUNT = 4

/**
 * Stateful entry point for the Vehicle Dashboard.
 *
 * Gets [VehicleListViewModel] from Hilt, collects its state only while the screen is at least
 * STARTED, and passes plain state and callbacks down to [VehicleDashboardContent].
 */
@Composable
fun VehicleDashboardScreen(
    onVehicleClick: (vehicleId: String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: VehicleListViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    VehicleDashboardContent(
        uiState = uiState,
        onRetry = viewModel::retry,
        onVehicleClick = onVehicleClick,
        modifier = modifier,
    )
}

/**
 * Stateless dashboard: renders whichever [UiState] it is given.
 * Kept free of the ViewModel so it can be previewed and UI-tested directly.
 */
@Composable
fun VehicleDashboardContent(
    uiState: UiState<List<VehicleListModel>>,
    onRetry: () -> Unit,
    onVehicleClick: (vehicleId: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        // Fade only when the kind of state changes, not on every new instance.
        AnimatedContent(
            targetState = uiState,
            contentKey = { it::class },
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "dashboardState",
        ) { state ->
            when (state) {
                is UiState.Loading -> LoadingDashboard(contentPadding = innerPadding)

                is UiState.Error -> MessageDashboard(contentPadding = innerPadding) {
                    ErrorView(message = state.message, onRetry = onRetry)
                }

                is UiState.Success -> {
                    val vehicles = state.data.orEmpty()
                    if (vehicles.isEmpty()) {
                        MessageDashboard(contentPadding = innerPadding) { DashboardEmpty() }
                    } else {
                        VehicleGrid(
                            vehicles = vehicles,
                            contentPadding = innerPadding,
                            onVehicleClick = onVehicleClick,
                        )
                    }
                }
            }
        }
    }
}

// region Screen sections

/** Responsive list of vehicle cards: one column on phones, more on tablets and in landscape. */
@Composable
private fun VehicleGrid(
    vehicles: List<VehicleListModel>,
    contentPadding: PaddingValues,
    onVehicleClick: (vehicleId: String) -> Unit,
) {
    val onlineCount = remember(vehicles) { vehicles.count { it.isOnline } }

    DashboardGrid(
        contentPadding = contentPadding,
        header = {
            DashboardHeader(
                summary = stringResource(
                    R.string.dashboard_summary,
                    pluralStringResource(R.plurals.dashboard_vehicle_count, vehicles.size, vehicles.size),
                    stringResource(R.string.dashboard_online_count, onlineCount),
                )
            )
        },
    ) {
        items(items = vehicles, key = { it.id }) { vehicle ->
            VehicleCard(vehicle = vehicle, onClick = { onVehicleClick(vehicle.id) })
        }
    }
}

/** Same grid as the loaded state, filled with skeleton cards so the layout doesn't jump. */
@Composable
private fun LoadingDashboard(contentPadding: PaddingValues) {
    val loadingDescription = stringResource(R.string.cd_loading)

    DashboardGrid(
        contentPadding = contentPadding,
        modifier = Modifier.semantics { contentDescription = loadingDescription },
        userScrollEnabled = false,
        header = { DashboardHeader(summary = null) },
    ) {
        items(SKELETON_CARD_COUNT) { LoadingCard() }
    }
}

/** Header plus a centred message (used for the error and empty states). */
@Composable
private fun MessageDashboard(
    contentPadding: PaddingValues,
    message: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding.withExtra(horizontal = ScreenGutter, vertical = 0.dp)),
    ) {
        DashboardHeader(summary = null, modifier = Modifier.padding(top = 8.dp))
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            // Scrollable so the message stays reachable on short landscape screens.
            Box(modifier = Modifier.verticalScroll(rememberScrollState())) {
                message()
            }
        }
    }
}

/** Screen title with an optional fleet summary line, e.g. "20 vehicles · 12 online". */
@Composable
private fun DashboardHeader(
    summary: String?,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.padding(bottom = 8.dp)) {
        Text(
            text = stringResource(R.string.dashboard_overline).uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.dashboard_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        if (summary != null) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = summary,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** Shared adaptive-grid scaffold whose header scrolls with the content and spans every column. */
@Composable
private fun DashboardGrid(
    contentPadding: PaddingValues,
    header: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    userScrollEnabled: Boolean = true,
    content: LazyGridScope.() -> Unit,
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = MinCardWidth),
        modifier = modifier.fillMaxSize(),
        contentPadding = contentPadding.withExtra(horizontal = ScreenGutter, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(CardSpacing),
        verticalArrangement = Arrangement.spacedBy(CardSpacing),
        userScrollEnabled = userScrollEnabled,
    ) {
        item(key = "header", span = { GridItemSpan(maxLineSpan) }, contentType = "header") {
            header()
        }
        content()
    }
}

/** Adds screen gutters on top of the Scaffold's system-bar insets. */
@Composable
private fun PaddingValues.withExtra(
    horizontal: Dp,
    vertical: Dp,
): PaddingValues {
    val layoutDirection = LocalLayoutDirection.current
    return PaddingValues(
        start = calculateStartPadding(layoutDirection) + horizontal,
        top = calculateTopPadding() + vertical,
        end = calculateEndPadding(layoutDirection) + horizontal,
        bottom = calculateBottomPadding() + vertical,
    )
}

// endregion

// region Previews

private val PreviewVehicles = listOf(
    VehicleListModel(
        id = "1", name = "Tesla Model 3", model = "2024", batteryPercentage = 85, range = 420,
        currentSpeed = 60, odometer = 12500, isOnline = true,
        lastUpdated = "2026-12-06T10:30:00Z", imageUrl = "",
    ),
    VehicleListModel(
        id = "2", name = "Tata Nexon EV", model = "2023", batteryPercentage = 40, range = 150,
        currentSpeed = 0, odometer = 8500, isOnline = false,
        lastUpdated = "2026-12-06T10:25:00Z", imageUrl = "",
    ),
    VehicleListModel(
        id = "3", name = "BYD Seal", model = "2024", batteryPercentage = 15, range = 60,
        currentSpeed = 0, odometer = 2500, isOnline = true,
        lastUpdated = "2026-12-06T10:10:00Z", imageUrl = "",
    ),
)

@Preview(name = "Success", showBackground = true)
@Preview(name = "Success – dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun DashboardSuccessPreview() {
    DriveSyncTheme { VehicleDashboardContent(UiState.Success(PreviewVehicles), onRetry = {}, onVehicleClick = {}) }
}

@Preview(name = "Tablet", showBackground = true, device = "spec:width=1280dp,height=800dp,dpi=240")
@Composable
private fun DashboardTabletPreview() {
    DriveSyncTheme { VehicleDashboardContent(UiState.Success(PreviewVehicles), onRetry = {}, onVehicleClick = {}) }
}

@Preview(name = "Loading", showBackground = true)
@Composable
private fun DashboardLoadingPreview() {
    DriveSyncTheme { VehicleDashboardContent(UiState.Loading(), onRetry = {}, onVehicleClick = {}) }
}

@Preview(name = "Error", showBackground = true)
@Composable
private fun DashboardErrorPreview() {
    DriveSyncTheme { VehicleDashboardContent(UiState.Error("Couldn't reach server"), onRetry = {}, onVehicleClick = {}) }
}

@Preview(name = "Empty", showBackground = true)
@Composable
private fun DashboardEmptyPreview() {
    DriveSyncTheme { VehicleDashboardContent(UiState.Success(emptyList()), onRetry = {}, onVehicleClick = {}) }
}

// endregion
