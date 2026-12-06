package com.example.drivesync.driverSyncApp.presentation.details.components

import androidx.annotation.StringRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.drivesync.R
import com.example.drivesync.driverSyncApp.presentation.dashboard.components.batteryLevelColor

/**
 * The main metric on the details screen: large charge percentage, estimated range,
 * a full-width charge bar and a plain-language charge status.
 */
@Composable
fun BatteryOverview(
    percentage: Int,
    rangeKm: Int,
    modifier: Modifier = Modifier,
) {
    val level = percentage.coerceIn(0, 100)
    val levelColor = batteryLevelColor(level)
    val fillFraction by animateFloatAsState(
        targetValue = level / 100f,
        animationSpec = tween(durationMillis = 900),
        label = "batteryOverviewFill",
    )
    val status = stringResource(batteryStatusRes(level))
    val description = stringResource(R.string.cd_battery_overview, level, rangeKm, status)

    Column(modifier = modifier.clearAndSetSemantics { contentDescription = description }) {
        Text(
            text = stringResource(R.string.label_battery),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(verticalAlignment = Alignment.Bottom) {
            Row(modifier = Modifier.weight(1f)) {
                Text(
                    text = level.toString(),
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.alignByBaseline(),
                )
                Text(
                    text = stringResource(R.string.unit_percent),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.alignByBaseline(),
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = stringResource(R.string.value_with_km, rangeKm),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = stringResource(R.string.label_est_range),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        ChargeBar(fraction = fillFraction, color = levelColor)
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.width(8.dp).height(8.dp).background(levelColor, CircleShape))
            Spacer(Modifier.width(8.dp))
            Text(
                text = status,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ChargeBar(fraction: Float, color: Color) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(12.dp)
            .background(MaterialTheme.colorScheme.surfaceContainerHighest, CircleShape)
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(fraction.coerceIn(0f, 1f))
                .background(color, CircleShape)
        )
    }
}

@StringRes
private fun batteryStatusRes(level: Int): Int = when {
    level <= 20 -> R.string.battery_status_low
    level <= 50 -> R.string.battery_status_medium
    else -> R.string.battery_status_high
}
