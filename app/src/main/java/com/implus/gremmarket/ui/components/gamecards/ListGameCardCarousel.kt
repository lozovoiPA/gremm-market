package com.implus.gremmarket.ui.components.gamecards

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.implus.gremmarket.ui.deviceapps.AppInfo

@Composable
fun ListCardsSection(
    apps: List<AppInfo> = emptyList()
) {
    var modifier = Modifier
        .fillMaxWidth()
    if (apps.size >= 3) {
        modifier = modifier.height(280.dp)
    }
    LazyRow(
        modifier = modifier
    ) {
/*
        items(apps.size) { index ->
            ListGameCard(
                apps[index]
            )
        } */

        items(apps.size / 3 + (if (apps.size % 3 != 0) 1 else 0)) { index ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp)
            ) {
                ListGameCard(
                    apps[index*3]
                )
                if (apps.size > (index*3 + 1)) {
                    ListGameCard(
                        apps[index*3+1]
                    )
                }
                if (apps.size > (index*3 + 2)) {
                    ListGameCard(
                        apps[index*3+2]
                    )
                }
            }

        }
        item {
            Column(modifier = Modifier.fillMaxHeight().padding(end = 12.dp)) {

            }
        }
    }
}