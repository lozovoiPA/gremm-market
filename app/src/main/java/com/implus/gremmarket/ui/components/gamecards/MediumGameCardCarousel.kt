package com.implus.gremmarket.ui.components.gamecards

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.implus.gremmarket.ui.deviceapps.AppInfo

@Composable
fun MediumCardCarousel(
    apps: List<AppInfo> = listOf(),
    displayBadges: Boolean = true
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        items(apps.size) { index ->
            MediumGameCard(apps[index], displayBadges)
        }
    }
}