package com.example.drivesync.driverSyncApp.presentation.dashboard.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import com.example.drivesync.R
import com.example.drivesync.ui.theme.BatteryHigh
import com.example.drivesync.ui.theme.BatteryLow
import com.example.drivesync.ui.theme.BatteryMedium

private const val LOW_BATTERY_THRESHOLD = 20
private const val MEDIUM_BATTERY_THRESHOLD = 50

/** Maps a charge level to a traffic-light colour: green above 50%, amber 21–50%, red 20% and below. */
fun batteryLevelColor(percentage: Int): Color = when {
    percentage <= LOW_BATTERY_THRESHOLD -> BatteryLow
    percentage <= MEDIUM_BATTERY_THRESHOLD -> BatteryMedium
    else -> BatteryHigh
}

/**
 * Battery metric tile: the charge percentage plus a battery glyph whose fill
 * level and colour reflect the charge. The fill animates in on first display.
 */
@Composable
fun BatteryIndicator(
    percentage: Int,
    modifier: Modifier = Modifier,
) {
    val level = percentage.coerceIn(0, 100)
    val fillFraction by animateFloatAsState(
        targetValue = level / 100f,
        animationSpec = tween(durationMillis = 700),
        label = "batteryFill",
    )
    val description = stringResource(R.string.cd_battery_level, level)

    StatTile(
        label = stringResource(R.string.label_battery),
        value = level.toString(),
        unit = stringResource(R.string.unit_percent),
        modifier = modifier.clearAndSetSemantics { contentDescription = description },
        trailing = {
            BatteryGlyph(fraction = fillFraction, fillColor = batteryLevelColor(level))
        },
    )
}

@Composable
private fun BatteryGlyph(
    fraction: Float,
    fillColor: Color,
    modifier: Modifier = Modifier,
) {
    val outlineColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)

    Canvas(modifier = modifier.size(width = 32.dp, height = 16.dp)) {
        val stroke = 1.5.dp.toPx()
        val terminalWidth = 2.5.dp.toPx()
        val bodyWidth = size.width - terminalWidth

        // Body outline
        drawRoundRect(
            color = outlineColor,
            topLeft = Offset(stroke / 2, stroke / 2),
            size = Size(bodyWidth - stroke, size.height - stroke),
            cornerRadius = CornerRadius(4.dp.toPx()),
            style = Stroke(width = stroke),
        )
        // Terminal nub
        val terminalHeight = size.height * 0.4f
        drawRoundRect(
            color = outlineColor,
            topLeft = Offset(bodyWidth, (size.height - terminalHeight) / 2),
            size = Size(terminalWidth, terminalHeight),
            cornerRadius = CornerRadius(1.dp.toPx()),
        )
        // Charge fill
        val inset = stroke + 1.5.dp.toPx()
        val fillWidth = (bodyWidth - inset * 2) * fraction.coerceIn(0f, 1f)
        if (fillWidth > 0f) {
            drawRoundRect(
                color = fillColor,
                topLeft = Offset(inset, inset),
                size = Size(fillWidth, size.height - inset * 2),
                cornerRadius = CornerRadius(2.dp.toPx()),
            )
        }
    }
}
