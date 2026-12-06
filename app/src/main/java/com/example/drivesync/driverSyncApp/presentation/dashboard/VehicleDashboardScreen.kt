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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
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
import com.example.drivesync.driverSyncApp.presentation.dashboard.components.NoSearchResults
import com.example.drivesync.driverSyncApp.presentation.dashboard.components.SkeletonBlock
import com.example.drivesync.driverSyncApp.presentation.dashboard.components.VehicleSearchBar
import com.example.drivesync.ui.theme.DriveSyncTheme

/** Cards never get narrower than this; wider screens get more columns. */
private val MinCardWidth = 300.dp
private val ScreenGutter = 16.dp
private val CardSpacing = 16.dp
private const val SKELETON_CARD_COUNT = 4
private val SearchBarHeight = 56.dp

/**
 * Stateful entry point for the Vehicle Dashboard.
 *
 * Gets [VehicleListViewModel] from Hilt, collects its state only while the screen is at least
 * STARTED, and passes plain state and callbacks down to [VehicleDashboardContent].
 */
@Composable
fun VehicleDashboardScreen(
    onVehicleClick: (vehicleId: String) -> Unit,
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: VehicleListViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    VehicleDashboardContent(
        uiState = uiState,
        onRetry = viewModel::retry,
        onVehicleClick = onVehicleClick,
        searchQuery = viewModel.searchQuery,
        onSearchQueryChange = viewModel::onSearchQueryChange,
        onProfileClick = onProfileClick,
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
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
      Box {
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
                    // An empty list with an active search means "no matches", not "no vehicles".
                    if (vehicles.isEmpty() && searchQuery.isBlank()) {
                        MessageDashboard(contentPadding = innerPadding) { DashboardEmpty() }
                    } else {
                        VehicleGrid(
                            vehicles = vehicles,
                            searchQuery = searchQuery,
                            onSearchQueryChange = onSearchQueryChange,
                            contentPadding = innerPadding,
                            onVehicleClick = onVehicleClick,
                        )
                    }
                }
            }
        }

        // Account / logout, aligned with the "My vehicles" heading.
        IconButton(
            onClick = onProfileClick,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(
                    top = innerPadding.calculateTopPadding() + 8.dp,
                    end = innerPadding.calculateEndPadding(LocalLayoutDirection.current) + 4.dp,
                ),
        ) {
            Icon(
                imageVector = Icons.Rounded.AccountCircle,
                contentDescription = stringResource(R.string.profile),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(32.dp),
            )
        }
      }
    }
}

// region Screen sections

/**
 * Search bar pinned at the top with a responsive grid of vehicle cards below it
 * (one column on phones, more on tablets and in landscape). When nothing matches the
 * search, a message replaces the cards.
 */
@Composable
private fun VehicleGrid(
    vehicles: List<VehicleListModel>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    contentPadding: PaddingValues,
    onVehicleClick: (vehicleId: String) -> Unit,
) {
    PinnedTopLayout(
        contentPadding = contentPadding,
        top = { modifier ->
            VehicleSearchBar(
                query = searchQuery,
                onQueryChange = onSearchQueryChange,
                modifier = modifier,
            )
        },
    ) {
        if (vehicles.isEmpty()) {
            item(key = "noResults", span = { GridItemSpan(maxLineSpan) }, contentType = "noResults") {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    NoSearchResults(query = searchQuery)
                }
            }
        } else {
            items(items = vehicles, key = { it.id }, contentType = { "vehicle" }) { vehicle ->
                VehicleCard(vehicle = vehicle, onClick = { onVehicleClick(vehicle.id) })
            }
        }
    }
}

/** Same layout as the loaded state (search placeholder + skeleton cards), so nothing jumps. */
@Composable
private fun LoadingDashboard(contentPadding: PaddingValues) {
    val loadingDescription = stringResource(R.string.cd_loading)

    PinnedTopLayout(
        contentPadding = contentPadding,
        modifier = Modifier.semantics { contentDescription = loadingDescription },
        userScrollEnabled = false,
        top = { modifier ->
            SkeletonBlock(
                modifier = modifier.height(SearchBarHeight),
                shape = RoundedCornerShape(16.dp),
            )
        },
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
        DashboardHeader(modifier = Modifier.padding(top = 8.dp))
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

/** Screen title: "FLEET OVERVIEW / My vehicles". */
@Composable
private fun DashboardHeader(modifier: Modifier = Modifier) {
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
    }
}

/**
 * The screen heading and a fixed element (the search bar) pinned at the top, above an
 * adaptive grid that scrolls underneath, so search stays reachable however far the user
 * has scrolled.
 */
@Composable
private fun PinnedTopLayout(
    contentPadding: PaddingValues,
    top: @Composable (Modifier) -> Unit,
    modifier: Modifier = Modifier,
    userScrollEnabled: Boolean = true,
    content: LazyGridScope.() -> Unit,
) {
    val layoutDirection = LocalLayoutDirection.current
    val start = contentPadding.calculateStartPadding(layoutDirection) + ScreenGutter
    val end = contentPadding.calculateEndPadding(layoutDirection) + ScreenGutter

    Column(modifier = modifier.fillMaxSize()) {
        DashboardHeader(
            modifier = Modifier.padding(
                start = start,
                end = end,
                top = contentPadding.calculateTopPadding() + 8.dp,
            )
        )
        top(
            Modifier
                .fillMaxWidth()
                .padding(start = start, end = end, bottom = 8.dp)
        )
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = MinCardWidth),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(
                start = start,
                end = end,
                top = 8.dp,
                bottom = contentPadding.calculateBottomPadding() + 8.dp,
            ),
            horizontalArrangement = Arrangement.spacedBy(CardSpacing),
            verticalArrangement = Arrangement.spacedBy(CardSpacing),
            userScrollEnabled = userScrollEnabled,
            content = content,
        )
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
    DriveSyncTheme { VehicleDashboardContent(UiState.Success(PreviewVehicles), onRetry = {}, onVehicleClick = {}, searchQuery = "", onSearchQueryChange = {}, onProfileClick = {}) }
}

@Preview(name = "Tablet", showBackground = true, device = "spec:width=1280dp,height=800dp,dpi=240")
@Composable
private fun DashboardTabletPreview() {
    DriveSyncTheme { VehicleDashboardContent(UiState.Success(PreviewVehicles), onRetry = {}, onVehicleClick = {}, searchQuery = "", onSearchQueryChange = {}, onProfileClick = {}) }
}

@Preview(name = "Loading", showBackground = true)
@Composable
private fun DashboardLoadingPreview() {
    DriveSyncTheme { VehicleDashboardContent(UiState.Loading(), onRetry = {}, onVehicleClick = {}, searchQuery = "", onSearchQueryChange = {}, onProfileClick = {}) }
}

@Preview(name = "Error", showBackground = true)
@Composable
private fun DashboardErrorPreview() {
    DriveSyncTheme { VehicleDashboardContent(UiState.Error("Couldn't reach server"), onRetry = {}, onVehicleClick = {}, searchQuery = "", onSearchQueryChange = {}, onProfileClick = {}) }
}

@Preview(name = "Empty", showBackground = true)
@Composable
private fun DashboardEmptyPreview() {
    DriveSyncTheme { VehicleDashboardContent(UiState.Success(emptyList()), onRetry = {}, onVehicleClick = {}, searchQuery = "", onSearchQueryChange = {}, onProfileClick = {}) }
}

// endregion
