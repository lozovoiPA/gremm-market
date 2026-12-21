package com.implus.gremmarket.ui.appsinfo

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.implus.gremmarket.GremApplication
import com.implus.gremmarket.LocalNavigation
import com.implus.gremmarket.R
import com.implus.gremmarket.TextPrimary
import com.implus.gremmarket.ui.appsListRoute
import com.implus.gremmarket.ui.components.CategoryHeader
import com.implus.gremmarket.ui.components.gamecards.ListCardsSection
import com.implus.gremmarket.ui.components.gamecards.MediumCardCarousel
import com.implus.gremmarket.ui.deviceapps.AppInfo

@Composable
fun AppsInfoScreenContent(
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    val navController = LocalNavigation.current
    val application = LocalContext.current.applicationContext as GremApplication
    val apps = application.appsRepository.apps

    val appsInstalled = apps.filter { AppsListFilter.ON_DEVICE.matches(it) }
    val appsNotInstalled = apps.filter { AppsListFilter.NOT_INSTALLED.matches(it) }
    val appsWishlist = apps.filter { AppsListFilter.WISHLIST.matches(it) }
    val appsArchive = apps.filter { AppsListFilter.ARCHIVE.matches(it) }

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
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp, horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Ваши приложения",
                    style = MaterialTheme.typography.titleLarge,
                    fontSize = MaterialTheme.typography.titleLarge.fontSize,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary
                )
            }
        }

        item {
            MediumCardCarouselSection(
                categoryHeader = "На устройстве (${appsInstalled.size})",
                apps = appsInstalled,
                buttonAction = { navController.navigate(appsListRoute(AppsListFilter.ON_DEVICE)) }
            )
        }
        item {
            MediumCardCarouselSection(
                categoryHeader = "Скачанные ранее (${appsNotInstalled.size})",
                apps = appsNotInstalled,
                buttonAction = { navController.navigate(appsListRoute(AppsListFilter.NOT_INSTALLED)) }
            )
        }

        item {
            CategoryHeader(
                title = "Список желаний (${appsWishlist.size})",
                buttonAction = { navController.navigate(appsListRoute(AppsListFilter.WISHLIST)) }
            )
            ListCardsSection(appsWishlist)
        }

        item {
            MediumCardCarouselSection(
                categoryHeader = "Архив (${appsArchive.size})",
                apps = appsArchive,
                buttonAction = { navController.navigate(appsListRoute(AppsListFilter.ARCHIVE)) }
            )
        }
    }
}

@Composable
fun MediumCardCarouselSection(
    categoryHeader: String = "",
    displayButton: Boolean = true,
    displayBadges: Boolean = false,
    apps: List<AppInfo> = listOf(),
    buttonAction: () -> Unit = {}
) {
    CategoryHeader(title = categoryHeader, displayButton, buttonAction)
    Spacer(modifier = Modifier.height(8.dp))
    MediumCardCarousel(apps, displayBadges)
    Spacer(modifier = Modifier.height(15.dp))
}