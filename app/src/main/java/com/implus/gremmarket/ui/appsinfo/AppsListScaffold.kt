package com.implus.gremmarket.ui.appsinfo

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.colorResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.implus.gremmarket.GremApplication
import com.implus.gremmarket.R

@Composable
fun AppsListScaffold(
    modifier: Modifier = Modifier,
    initialFilter: AppsListFilter = AppsListFilter.ALL,
    content: @Composable ((PaddingValues, Modifier) -> Unit) =
        { paddingValues, modifierInner -> AppsListContent(paddingValues, modifierInner) }
) {
    val application = LocalContext.current.applicationContext as GremApplication
    val viewState = viewModel(key = "apps_list_${initialFilter.name}") {
        AppsListViewState(application.appsRepository, initialFilter)
    }

    LaunchedEffect(initialFilter) {
        viewState.queryShownAppsByFilter()
    }

    CompositionLocalProvider(LocalAppsListState provides viewState) {
        Scaffold(
            modifier = modifier.fillMaxSize(),
            containerColor = colorResource(R.color.MarketBackground),
            topBar = {
                AppsListTopBar(modifier, viewState)
            }
        ) { contentPadding ->
            val innerPadding = WindowInsets.safeDrawing.asPaddingValues()
                .calculateEndPadding(LocalLayoutDirection.current)

            val modifierInner = modifier.padding(
                start = innerPadding,
                end = innerPadding
            )

            content(contentPadding, modifierInner)
        }
    }
}