
package com.example.drivesync.driverSyncApp.presentation.details

import android.content.Context
import android.text.format.DateUtils
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.drivesync.R
import com.example.drivesync.driverSyncApp.core.UiState
import com.example.drivesync.driverSyncApp.domain.model.VehicleListModel
import com.example.drivesync.driverSyncApp.presentation.VehicleDetailsViewModel
import com.example.drivesync.driverSyncApp.presentation.dashboard.components.ErrorView
import com.example.drivesync.driverSyncApp.presentation.dashboard.components.StatTile
import com.example.drivesync.driverSyncApp.presentation.dashboard.components.VehicleImage
import com.example.drivesync.driverSyncApp.presentation.dashboard.components.VehicleStatusBadge
import com.example.drivesync.driverSyncApp.presentation.details.components.BackButton
import com.example.drivesync.driverSyncApp.presentation.details.components.BatteryOverview
import com.example.drivesync.driverSyncApp.presentation.details.components.RefreshButton
import com.example.drivesync.driverSyncApp.presentation.details.components.VehicleDetailsSkeleton
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale

private val MaxHeroHeight = 380.dp
private val MaxContentWidth = 720.dp

private val HeroShape = RoundedCornerShape(
    bottomStart = 28.dp,
    bottomEnd = 28.dp,
)

private val SectionShape = RoundedCornerShape(24.dp)

@Composable
fun VehicleDetailsScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: VehicleDetailsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    VehicleDetailsContent(
        uiState = uiState,
        onBack = onBack,
        onRefresh = viewModel::refresh,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VehicleDetailsContent(
    uiState: UiState<VehicleListModel>,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Once loaded, the vehicle stays on screen: refreshing is Loading(data) and a failed
    // refresh is Error(message, data), shown as a snackbar instead of replacing the content.
    val vehicle = uiState.data
    val isRefreshing = uiState is UiState.Loading && vehicle != null
    val snackbarHostState = remember { SnackbarHostState() }
    val refreshFailedMessage = stringResource(R.string.refresh_failed, uiState.message.orEmpty())

    LaunchedEffect(uiState) {
        if (uiState is UiState.Error && vehicle != null) {
            snackbarHostState.showSnackbar(refreshFailedMessage)
        }
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        BoxWithConstraints {
            val heroHeight = min(maxWidth * (9f / 16f), MaxHeroHeight)
            val pullToRefreshState = rememberPullToRefreshState()

            AnimatedContent(
                targetState = uiState,
                // Refreshing an already-loaded vehicle isn't a screen change, so no fade.
                contentKey = { if (it.data != null) "content" else it::class },
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "vehicleDetails",
            ) { state ->
                val loadedVehicle = state.data
                when {
                    loadedVehicle != null -> {
                        PullToRefreshBox(
                            isRefreshing = state is UiState.Loading,
                            onRefresh = onRefresh,
                            state = pullToRefreshState,
                            indicator = {
                                PullToRefreshDefaults.Indicator(
                                    state = pullToRefreshState,
                                    isRefreshing = state is UiState.Loading,
                                    modifier = Modifier
                                        .align(Alignment.TopCenter)
                                        .statusBarsPadding(),
                                )
                            },
                        ) {
                            VehicleDetailsBody(
                                vehicle = loadedVehicle,
                                heroHeight = heroHeight,
                            )
                        }
                    }

                    state is UiState.Error -> {
                        DetailsError(
                            message = state.message,
                            onRetry = onRefresh,
                        )
                    }

                    else -> {
                        VehicleDetailsSkeleton(
                            heroHeight = heroHeight,
                            maxContentWidth = MaxContentWidth,
                        )
                    }
                }
            }

            BackButton(
                onClick = onBack,
                modifier = Modifier
                    .statusBarsPadding()
                    .windowInsetsPadding(
                        WindowInsets.safeDrawing.only(WindowInsetsSides.Start)
                    )
                    .padding(12.dp),
            )

            if (vehicle != null) {
                RefreshButton(
                    onClick = onRefresh,
                    isRefreshing = isRefreshing,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .statusBarsPadding()
                        .windowInsetsPadding(
                            WindowInsets.safeDrawing.only(WindowInsetsSides.End)
                        )
                        .padding(12.dp),
                )
            }

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding(),
            )
        }
    }
}

@Composable
private fun VehicleDetailsBody(
    vehicle: VehicleListModel,
    heroHeight: Dp,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        DetailsHero(
            vehicle = vehicle,
            height = heroHeight,
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentWidth(Alignment.CenterHorizontally)
                .widthIn(max = MaxContentWidth)
                .windowInsetsPadding(
                    WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)
                )
                .navigationBarsPadding()
                .padding(
                    start = 16.dp,
                    end = 16.dp,
                    top = 20.dp,
                    bottom = 24.dp,
                ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            VehicleHeadline(
                name = vehicle.name,
                model = vehicle.model,
            )

            DetailsSection {
                BatteryOverview(
                    percentage = vehicle.batteryPercentage,
                    rangeKm = vehicle.range,
                )
            }

            DetailsSection {
                VehicleStats(
                    speedKmh = vehicle.currentSpeed,
                    odometerKm = vehicle.odometer,
                )
            }

            LastUpdated(timestamp = vehicle.lastUpdated)
        }
    }
}

@Composable
private fun DetailsHero(
    vehicle: VehicleListModel,
    height: Dp,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .clip(HeroShape),
    ) {
        VehicleImage(
            imageUrl = vehicle.imageUrl,
            contentDescription = stringResource(
                R.string.cd_vehicle_image,
                vehicle.name,
            ),
            desaturate = !vehicle.isOnline,
            modifier = Modifier.matchParentSize(),
        )

        // Bottom-start, leaving the top corners for the back and refresh buttons.
        VehicleStatusBadge(
            isOnline = vehicle.isOnline,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .windowInsetsPadding(
                    WindowInsets.safeDrawing.only(WindowInsetsSides.Start)
                )
                .padding(16.dp),
        )
    }
}

@Composable
private fun VehicleHeadline(
    name: String,
    model: String,
) {
    Column {
        Text(
            text = name,
            style = MaterialTheme.typography.headlineMedium,
        )

        Text(
            text = model,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun VehicleStats(
    speedKmh: Int,
    odometerKm: Int,
) {
    val numberFormat = remember {
        NumberFormat.getIntegerInstance()
    }

    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        StatTile(
            label = stringResource(R.string.label_speed),
            value = speedKmh.toString(),
            unit = stringResource(R.string.unit_kmh),
            modifier = Modifier.weight(1f),
        )

        StatTile(
            label = stringResource(R.string.label_odometer),
            value = numberFormat.format(odometerKm),
            unit = stringResource(R.string.unit_km),
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun LastUpdated(timestamp: String) {
    val context = LocalContext.current

    val formattedTimestamp = remember(timestamp) {
        formatTimestamp(context, timestamp)
    }

    Text(
        text = stringResource(
            R.string.last_updated,
            formattedTimestamp,
        ),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 4.dp),
    )
}

@Composable
private fun DetailsSection(
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = SectionShape,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 1.dp,
    ) {
        Box(
            modifier = Modifier.padding(20.dp),
        ) {
            content()
        }
    }
}

@Composable
private fun DetailsError(
    message: String?,
    onRetry: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding(),
        contentAlignment = Alignment.Center,
    ) {
        ErrorView(
            message = message,
            onRetry = onRetry,
            modifier = Modifier.verticalScroll(rememberScrollState()),
        )
    }
}

private fun formatTimestamp(
    context: Context,
    timestamp: String,
): String {
    val millis = runCatching {
        SimpleDateFormat(
            "yyyy-MM-dd'T'HH:mm:ssX",
            Locale.US,
        ).parse(timestamp)?.time
    }.getOrNull() ?: return timestamp

    return DateUtils.formatDateTime(
        context,
        millis,
        DateUtils.FORMAT_SHOW_DATE or
                DateUtils.FORMAT_SHOW_TIME or
                DateUtils.FORMAT_ABBREV_MONTH,
    )
}