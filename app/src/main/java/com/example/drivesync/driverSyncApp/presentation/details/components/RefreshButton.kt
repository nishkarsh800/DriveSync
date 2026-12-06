package com.example.drivesync.driverSyncApp.presentation.details.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.drivesync.R
import kotlin.math.cos
import kotlin.math.sin

private const val ARC_START_DEGREES = -45f
private const val ARC_SWEEP_DEGREES = 285f

/**
 * Refresh button over the hero photo. While [isRefreshing] the glyph spins and the
 * button is disabled, so repeated taps don't start overlapping requests.
 */
@Composable
fun RefreshButton(
    onClick: () -> Unit,
    isRefreshing: Boolean,
    modifier: Modifier = Modifier,
) {
    val rotation = if (isRefreshing) {
        val transition = rememberInfiniteTransition(label = "refreshSpin")
        val angle by transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(tween(durationMillis = 900, easing = LinearEasing)),
            label = "refreshAngle",
        )
        angle
    } else {
        0f
    }

    HeroIconButton(
        onClick = onClick,
        contentDescription = stringResource(R.string.cd_refresh),
        enabled = !isRefreshing,
        modifier = modifier,
    ) {
        Canvas(
            modifier = Modifier
                .size(20.dp)
                .graphicsLayer { rotationZ = rotation }
        ) {
            val strokeWidth = 2.2.dp.toPx()
            val radius = size.minDimension / 2 - strokeWidth * 1.5f
            drawArc(
                color = Color.White,
                startAngle = ARC_START_DEGREES,
                sweepAngle = ARC_SWEEP_DEGREES,
                useCenter = false,
                topLeft = Offset(center.x - radius, center.y - radius),
                size = Size(radius * 2, radius * 2),
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
            )

            // Arrowhead at the start of the arc, pointing along it.
            val theta = Math.toRadians(ARC_START_DEGREES.toDouble())
            val radial = Offset(cos(theta).toFloat(), sin(theta).toFloat())
            val tangent = Offset(radial.y, -radial.x)
            val tip = center + radial * radius
            val headLength = 4.5.dp.toPx()
            val headHalfWidth = 3.5.dp.toPx()
            val arrowHead = Path().apply {
                moveTo(tip.x + tangent.x * headLength, tip.y + tangent.y * headLength)
                lineTo(tip.x + radial.x * headHalfWidth, tip.y + radial.y * headHalfWidth)
                lineTo(tip.x - radial.x * headHalfWidth, tip.y - radial.y * headHalfWidth)
                close()
            }
            drawPath(arrowHead, Color.White)
        }
    }
}
