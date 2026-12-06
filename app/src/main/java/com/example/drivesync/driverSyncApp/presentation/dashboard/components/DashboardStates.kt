package com.example.drivesync.driverSyncApp.presentation.dashboard.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.drivesync.R

/** Placeholder card with the same shape as [VehicleCard], shown while vehicles load. */
@Composable
fun LoadingCard(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = VehicleCardShape,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
    ) {
        Column {
            SkeletonBlock(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(VEHICLE_IMAGE_ASPECT_RATIO),
                shape = RectangleShape,
            )
            Column(modifier = Modifier.padding(16.dp)) {
                SkeletonBlock(Modifier.fillMaxWidth(0.6f).height(22.dp))
                Spacer(Modifier.height(8.dp))
                SkeletonBlock(Modifier.fillMaxWidth(0.25f).height(14.dp))
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    repeat(2) {
                        SkeletonBlock(
                            modifier = Modifier.weight(1f).height(66.dp),
                            shape = RoundedCornerShape(16.dp),
                        )
                    }
                }
            }
        }
    }
}

/** Error state: explains what happened and offers a retry action. */
@Composable
fun ErrorView(
    message: String?,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    MessageState(
        modifier = modifier,
        title = stringResource(R.string.error_title),
        message = message ?: stringResource(R.string.error_generic),
        glyph = {
            IconContainer(containerColor = MaterialTheme.colorScheme.errorContainer) {
                Text(
                    text = "!",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                )
            }
        },
        action = {
            Button(onClick = onRetry) { Text(stringResource(R.string.action_retry)) }
        },
    )
}

/** Empty state: the request succeeded but the account has no vehicles. */
@Composable
fun DashboardEmpty(modifier: Modifier = Modifier) {
    MessageState(
        modifier = modifier,
        title = stringResource(R.string.empty_title),
        message = stringResource(R.string.empty_message),
        glyph = {
            IconContainer(containerColor = MaterialTheme.colorScheme.primaryContainer) {
                SteeringWheelGlyph(color = MaterialTheme.colorScheme.onPrimaryContainer)
            }
        },
    )
}

/** Search state: vehicles exist, but none match the current query. */
@Composable
fun NoSearchResults(
    query: String,
    modifier: Modifier = Modifier,
) {
    MessageState(
        modifier = modifier,
        title = stringResource(R.string.search_empty_title),
        message = stringResource(R.string.search_empty_message, query.trim()),
        glyph = {
            IconContainer(containerColor = MaterialTheme.colorScheme.surfaceContainerHighest) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(32.dp),
                )
            }
        },
    )
}

@Composable
private fun MessageState(
    title: String,
    message: String,
    glyph: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .widthIn(max = 360.dp)
            .padding(horizontal = 32.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        glyph()
        Spacer(Modifier.height(20.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        if (action != null) {
            Spacer(Modifier.height(24.dp))
            action()
        }
    }
}

@Composable
private fun IconContainer(
    containerColor: Color,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(72.dp)
            .background(containerColor, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

@Composable
private fun SteeringWheelGlyph(color: Color) {
    Canvas(modifier = Modifier.size(34.dp)) {
        val strokeWidth = 3.dp.toPx()
        val radius = (size.minDimension - strokeWidth) / 2
        val hubRadius = radius * 0.28f
        drawCircle(color = color, radius = radius, style = Stroke(strokeWidth))
        drawCircle(color = color, radius = hubRadius, style = Stroke(strokeWidth))
        // Three spokes: left, right and bottom.
        drawLine(color, Offset(center.x - radius, center.y), Offset(center.x - hubRadius, center.y), strokeWidth, StrokeCap.Round)
        drawLine(color, Offset(center.x + hubRadius, center.y), Offset(center.x + radius, center.y), strokeWidth, StrokeCap.Round)
        drawLine(color, Offset(center.x, center.y + hubRadius), Offset(center.x, center.y + radius), strokeWidth, StrokeCap.Round)
    }
}
