package com.implus.gremmarket.ui.appsinfo

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.implus.gremmarket.R
import com.implus.gremmarket.TextPrimary
import com.implus.gremmarket.TextSecondary
import com.implus.gremmarket.ui.deviceapps.DeviceAppsManagementLoadingStates
import com.implus.gremmarket.ui.deviceapps.applist.AppSampleRow
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AppsListContent(
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    val viewState = LocalAppsListState.current
    val shownApps = viewState.shownApps

    LaunchedEffect(Unit) {
        if (viewState.loadingState == DeviceAppsManagementLoadingStates.LOADING) {
            delay(1000.milliseconds)
            viewState.loadingState = DeviceAppsManagementLoadingStates.APPS_SHOWN
        }
    }

    when (viewState.loadingState) {
        DeviceAppsManagementLoadingStates.LOADING -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(contentPadding)
                    .consumeWindowInsets(contentPadding)
                    .windowInsetsPadding(
                        WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)
                    ),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                LoadingIndicator(color = colorResource(R.color.MarketBlue))
            }
        }

        DeviceAppsManagementLoadingStates.APPS_LOADING -> {
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .padding(contentPadding)
                    .consumeWindowInsets(contentPadding)
                    .windowInsetsPadding(
                        WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)
                    )
            ) {
                Column(modifier = Modifier.background(Color.White)) {
                    AppsListFiltersRow(
                        viewState = viewState,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }

                Column(modifier = Modifier.padding(top = 8.dp)) {
                    for (i in 0..10) {
                        AppSampleRow()
                    }
                }
            }
        }

        DeviceAppsManagementLoadingStates.APPS_SHOWN -> {
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .padding(contentPadding)
                    .consumeWindowInsets(contentPadding)
                    .windowInsetsPadding(
                        WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)
                    )
            ) {
                Column(modifier = Modifier.background(Color.White)) {
                    AppsListFiltersRow(
                        viewState = viewState,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }

                if (shownApps.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Приложения не найдены",
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextSecondary
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(top = 6.dp, bottom = 16.dp)
                    ) {
                        if (viewState.categoryFilter == AppsListFilter.ALL) {
                            AppsListFilter.sectionCategories.forEach { category ->
                                val categoryAppIds = viewState.apps.indices.filter { appId ->
                                    category.matches(viewState.apps[appId])
                                }
                                if (categoryAppIds.isNotEmpty()) {
                                    item(key = "header_${category.name}") {
                                        Text(
                                            text = "${category.label} (${categoryAppIds.size})",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 16.sp,
                                            color = TextPrimary,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp, vertical = 10.dp)
                                        )
                                    }
                                    items(
                                        items = categoryAppIds,
                                        key = { appId -> "app_${category.name}_$appId" }
                                    ) { appId ->
                                        val visible = appId in shownApps && viewState.loadingState == DeviceAppsManagementLoadingStates.APPS_SHOWN
                                        AnimatedVisibility(
                                            visible = visible,
                                            enter = fadeIn() + expandVertically(),
                                            exit = fadeOut() + shrinkVertically()
                                        ) {
                                            AppsListRow(
                                                appId = appId,
                                                app = viewState.apps[appId],
                                                viewState = viewState
                                            )
                                        }
                                    }
                                    item(key = "spacer_${category.name}") {
                                        Spacer(modifier = Modifier.height(6.dp))
                                    }
                                }
                            }
                        } else {
                            items(
                                items = viewState.apps.indices.toList(),
                                key = { appId -> "app_$appId" }
                            ) { appId ->
                                val visible = appId in shownApps && viewState.loadingState == DeviceAppsManagementLoadingStates.APPS_SHOWN
                                AnimatedVisibility(
                                    visible = visible,
                                    enter = fadeIn() + expandVertically(),
                                    exit = fadeOut() + shrinkVertically()
                                ) {
                                    AppsListRow(
                                        appId = appId,
                                        app = viewState.apps[appId],
                                        viewState = viewState
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}