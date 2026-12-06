package com.example.drivesync.driverSyncApp.presentation.details.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.drivesync.R
import com.example.drivesync.driverSyncApp.presentation.dashboard.components.SkeletonBlock

/** Placeholder with the same layout as the loaded details screen. */
@Composable
fun VehicleDetailsSkeleton(
    heroHeight: Dp,
    maxContentWidth: Dp,
    modifier: Modifier = Modifier,
) {
    val description = stringResource(R.string.cd_loading_vehicle)

    Column(modifier = modifier.fillMaxSize().semantics { contentDescription = description }) {
        SkeletonBlock(
            modifier = Modifier.fillMaxWidth().height(heroHeight),
            shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp),
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentWidth(Alignment.CenterHorizontally)
                .widthIn(max = maxContentWidth)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Spacer(Modifier.height(4.dp))
            SkeletonBlock(Modifier.fillMaxWidth(0.6f).height(30.dp))
            SkeletonBlock(Modifier.fillMaxWidth(0.25f).height(16.dp))
            SkeletonBlock(Modifier.fillMaxWidth().height(156.dp), RoundedCornerShape(24.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                repeat(2) {
                    SkeletonBlock(Modifier.weight(1f).height(72.dp), RoundedCornerShape(16.dp))
                }
            }
        }
    }
}
