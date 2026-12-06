package com.example.drivesync.driverSyncApp.presentation.details.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.drivesync.R

internal val HeroButtonSize = 44.dp

/**
 * Circular button for use over the hero photo. The dark translucent fill keeps the
 * glyph visible on any image. Shared by [BackButton] and [RefreshButton].
 */
@Composable
internal fun HeroIconButton(
    onClick: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    glyph: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .size(HeroButtonSize)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.45f))
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center,
    ) {
        glyph()
    }
}

/** Back chevron over the hero photo; flips for right-to-left layouts. */
@Composable
fun BackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl

    HeroIconButton(
        onClick = onClick,
        contentDescription = stringResource(R.string.cd_back),
        modifier = modifier,
    ) {
        Canvas(
            modifier = Modifier
                .size(18.dp)
                .graphicsLayer { if (isRtl) scaleX = -1f }
        ) {
            val chevron = Path().apply {
                moveTo(size.width * 0.64f, size.height * 0.16f)
                lineTo(size.width * 0.30f, size.height * 0.50f)
                lineTo(size.width * 0.64f, size.height * 0.84f)
            }
            drawPath(
                path = chevron,
                color = Color.White,
                style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
            )
        }
    }
}
