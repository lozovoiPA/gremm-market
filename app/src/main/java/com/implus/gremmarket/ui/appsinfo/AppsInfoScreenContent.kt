package com.implus.gremmarket.ui.appsinfo

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.unit.dp
import com.implus.gremmarket.LocalNavigation
import com.implus.gremmarket.R
import com.implus.gremmarket.ui.components.CategoryHeader
import com.implus.gremmarket.ui.components.gamecards.ListCardsSection
import com.implus.gremmarket.ui.components.gamecards.MediumCardCarousel
import com.implus.gremmarket.ui.deviceapps.AppInfo
import com.implus.gremmarket.ui.deviceapps.sampleApps
import com.implus.gremmarket.ui.recommendedApps

@Composable
fun AppsInfoScreenContent(
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    val navController = LocalNavigation.current

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(contentPadding)
            .consumeWindowInsets(contentPadding)
            .windowInsetsPadding(
                WindowInsets.safeDrawing.only(
                    WindowInsetsSides.Horizontal
                )
            )
            .background(colorResource(R.color.MarketBackground)),
        contentPadding = PaddingValues(bottom = 16.dp)
    ) {
        var apps_installed = sampleApps.filter { it.installed }
        var apps_not_installed = sampleApps.filter { !it.installed }
        var apps_archive = sampleApps.filter { it.archive }
        item {
            MediumCardCarouselSection(
                categoryHeader = "На устройстве (${apps_installed.size})",
                apps = apps_installed
            )
        }
        item {
            MediumCardCarouselSection(
                categoryHeader = "Скачанные ранее (${apps_not_installed.size})",
                apps = apps_not_installed
            )
        }

        item {
            CategoryHeader(title = "Список желаний")
            ListCardsSection(recommendedApps.slice(1..5))
        }

        item {
            MediumCardCarouselSection(
                categoryHeader = "Архив (${apps_archive.size})",
                apps = apps_archive
            )
        }
    }
}

@Composable
fun MediumCardCarouselSection(
    categoryHeader: String = "",
    displayButton: Boolean = true,
    displayBadges: Boolean = false,
    apps: List<AppInfo> = listOf()
) {
    CategoryHeader(title = categoryHeader, displayButton)
    Spacer(modifier = Modifier.height(8.dp))
    MediumCardCarousel(apps, displayBadges)
    Spacer(modifier = Modifier.height(15.dp))
}