package com.example.drivesync.driverSyncApp.presentation.dashboard.components

import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.drivesync.R
import com.example.drivesync.ui.theme.StatusOffline
import com.example.drivesync.ui.theme.StatusOnline

/**
 * Pill-shaped Online / Offline indicator designed to sit on top of the vehicle photo.
 *
 * Uses a dark translucent scrim so it stays readable over any image in both themes.
 * Online vehicles get a green dot with a gentle "live" pulse; offline is a static grey dot.
 */
@Composable
fun VehicleStatusBadge(
    isOnline: Boolean,
    modifier: Modifier = Modifier,
) {
    val label = stringResource(if (isOnline) R.string.status_online else R.string.status_offline)

    Row(
        modifier = modifier
            .background(Color.Black.copy(alpha = 0.55f), CircleShape)
            .padding(start = 8.dp, end = 12.dp, top = 4.dp, bottom = 4.dp)
            .semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        StatusDot(
            color = if (isOnline) StatusOnline else StatusOffline,
            pulsing = isOnline,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = Color.White,
        )
    }
}

@Composable
private fun StatusDot(
    color: Color,
    pulsing: Boolean,
    dotSize: Dp = 8.dp,
) {
    Box(modifier = Modifier.size(dotSize * 2), contentAlignment = Alignment.Center) {
        if (pulsing) {
            val transition = rememberInfiniteTransition(label = "statusPulse")
            val progress by transition.animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(tween(1600, easing = LinearOutSlowInEasing)),
                label = "statusPulseProgress",
            )
            Box(
                modifier = Modifier
                    .size(dotSize)
                    .graphicsLayer {
                        val scale = 1f + progress
                        scaleX = scale
                        scaleY = scale
                        alpha = 1f - progress
                    }
                    .background(color, CircleShape)
            )
        }
        Box(modifier = Modifier.size(dotSize).background(color, CircleShape))
    }
}
