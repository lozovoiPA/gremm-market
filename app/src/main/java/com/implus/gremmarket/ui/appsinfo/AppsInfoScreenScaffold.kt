package com.implus.gremmarket.ui.appsinfo

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.unit.dp
import com.implus.gremmarket.LocalNavigation
import com.implus.gremmarket.R
import com.implus.gremmarket.ui.components.HomeBottomBar
import com.implus.gremmarket.ui.components.HomeTopBar

@Composable
fun AppsInfoScreenScaffold(
    modifier: Modifier = Modifier,
    content: @Composable ((PaddingValues, Modifier) -> Unit) = { paddingValues, modifier -> AppsInfoScreenContent(paddingValues, modifier) }
) {
    val navController = LocalNavigation.current

    Scaffold(
        modifier = modifier
            .fillMaxSize(),
        containerColor = colorResource(R.color.AccountBackground),
        topBar = {
            Column() {
                val topBarColors = TopAppBarDefaults.topAppBarColors().copy(
                    containerColor = colorResource(R.color.MarketBackground)
                )
                HomeTopBar(
                    modifier
                        .padding(
                            end = WindowInsets.safeDrawing.asPaddingValues().calculateEndPadding(LocalLayoutDirection.current)
                        ),
                    topBarColors
                )
                HorizontalDivider(
                    modifier = modifier
                        .fillMaxWidth()
                        .padding(0.dp)
                    ,
                    thickness = 1.dp,
                    color = Color.LightGray
                )
            }
        },
        bottomBar = { HomeBottomBar(modifier) }
    ) {
        contentPadding ->
        var innerPadding = WindowInsets.safeDrawing.asPaddingValues().calculateEndPadding(LocalLayoutDirection.current)
        innerPadding *= 2

        val modifierInner = modifier
            .padding(
                start = innerPadding,
                end = innerPadding
            )

        content(contentPadding, modifierInner)
    }
}