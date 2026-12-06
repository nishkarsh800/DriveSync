package com.example.drivesync.driverSyncApp.presentation.dashboard.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import coil.compose.AsyncImage
import coil.compose.AsyncImagePainter
import coil.request.ImageRequest
import com.example.drivesync.R

/**
 * Loads the vehicle photo from [imageUrl] with Coil.
 *
 * Shows a pulsing skeleton while loading and a quiet text fallback on failure.
 * When [desaturate] is true (used for offline vehicles) the photo is rendered
 * with reduced colour as a secondary, non-text status cue.
 */
@Composable
fun VehicleImage(
    imageUrl: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    desaturate: Boolean = false,
) {
    val context = LocalContext.current
    val request = remember(imageUrl) {
        ImageRequest.Builder(context)
            .data(imageUrl)
            .crossfade(true)
            .build()
    }
    val colorFilter = remember(desaturate) {
        if (desaturate) ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0.25f) }) else null
    }
    var painterState by remember(imageUrl) {
        mutableStateOf<AsyncImagePainter.State>(AsyncImagePainter.State.Empty)
    }

    Box(
        modifier = modifier.background(MaterialTheme.colorScheme.surfaceContainerHigh),
        contentAlignment = Alignment.Center,
    ) {
        AsyncImage(
            model = request,
            contentDescription = contentDescription,
            modifier = Modifier.matchParentSize(),
            contentScale = ContentScale.Crop,
            colorFilter = colorFilter,
            onState = { painterState = it },
        )
        when (painterState) {
            is AsyncImagePainter.State.Loading,
            AsyncImagePainter.State.Empty -> SkeletonBlock(Modifier.matchParentSize(), RectangleShape)

            is AsyncImagePainter.State.Error -> Text(
                text = stringResource(R.string.image_unavailable),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            is AsyncImagePainter.State.Success -> Unit
        }
    }
}
