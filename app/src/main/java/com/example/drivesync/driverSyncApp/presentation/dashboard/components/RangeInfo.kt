package com.example.drivesync.driverSyncApp.presentation.dashboard.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import com.example.drivesync.R

/** Remaining-range metric tile, shown in kilometres next to the battery tile. */
@Composable
fun RangeInfo(
    rangeKm: Int,
    modifier: Modifier = Modifier,
) {
    val description = stringResource(R.string.cd_range, rangeKm)

    StatTile(
        label = stringResource(R.string.label_range),
        value = rangeKm.toString(),
        unit = stringResource(R.string.unit_km),
        modifier = modifier.clearAndSetSemantics { contentDescription = description },
    )
}
