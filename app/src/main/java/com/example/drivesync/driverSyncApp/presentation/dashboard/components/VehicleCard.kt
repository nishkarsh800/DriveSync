package com.example.drivesync.driverSyncApp.presentation.dashboard.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.drivesync.R
import com.example.drivesync.driverSyncApp.domain.model.VehicleListModel

internal val VehicleCardShape = RoundedCornerShape(24.dp)
internal const val VEHICLE_IMAGE_ASPECT_RATIO = 16f / 9f

/**
 * One vehicle on the dashboard: a hero photo with the status badge overlaid,
 * then the name/model and the battery and range tiles.
 *
 * Stateless: it renders [vehicle] and holds no state of its own.
 */
@Composable
fun VehicleCard(
    vehicle: VehicleListModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = VehicleCardShape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Box {
            VehicleImage(
                imageUrl = vehicle.imageUrl,
                contentDescription = stringResource(R.string.cd_vehicle_image, vehicle.name),
                desaturate = !vehicle.isOnline,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(VEHICLE_IMAGE_ASPECT_RATIO),
            )
            VehicleStatusBadge(
                isOnline = vehicle.isOnline,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp),
            )
        }

        Column(modifier = Modifier.padding(16.dp)) {
            VehicleTitle(name = vehicle.name, model = vehicle.model)
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                BatteryIndicator(
                    percentage = vehicle.batteryPercentage,
                    modifier = Modifier.weight(1f),
                )
                RangeInfo(
                    rangeKm = vehicle.range,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun VehicleTitle(
    name: String,
    model: String,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(
            text = name,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = model,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
