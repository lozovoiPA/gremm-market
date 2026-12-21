package com.implus.gremmarket.ui.appsinfo

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.implus.gremmarket.LocalNavigation
import com.implus.gremmarket.R
import com.implus.gremmarket.TextPrimary
import com.implus.gremmarket.TextSecondary
import com.implus.gremmarket.ui.Destination
import com.implus.gremmarket.ui.components.ActionIcon
import com.implus.gremmarket.ui.deviceapps.DeviceAppsManagementLoadingStates

@Composable
fun AppsListTopBar(
    modifier: Modifier,
    viewState: AppsListViewState = LocalAppsListState.current
) {
    val modifierInner = modifier.padding(
        horizontal = WindowInsets.safeDrawing
            .asPaddingValues()
            .calculateEndPadding(LocalLayoutDirection.current)
    )
    val topBarColors = TopAppBarDefaults.topAppBarColors().copy(
        containerColor = colorResource(R.color.MarketBackground)
    )
    val navController = LocalNavigation.current
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(viewState.isSearchActive) {
        if (viewState.isSearchActive) {
            focusRequester.requestFocus()
        }
    }

    Column(modifier = Modifier) {
        TopAppBar(
            modifier = modifierInner,
            colors = topBarColors,
            title = {
                if (viewState.isSearchActive) {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (viewState.searchQuery.isEmpty()) {
                            Text(
                                text = "Поиск приложений",
                                style = MaterialTheme.typography.bodyLarge,
                                color = TextSecondary,
                                fontSize = 18.sp
                            )
                        }
                        BasicTextField(
                            value = viewState.searchQuery,
                            onValueChange = { viewState.updateSearchQuery(it) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(focusRequester),
                            singleLine = true,
                            textStyle = TextStyle(
                                color = TextPrimary,
                                fontSize = 18.sp
                            ),
                            cursorBrush = SolidColor(colorResource(R.color.MarketBlue)),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(
                                onSearch = { keyboardController?.hide() }
                            )
                        )
                    }
                } else {
                    val titleText = if (viewState.loadingState == DeviceAppsManagementLoadingStates.APPS_SHOWN) {
                        "Список приложений (${viewState.shownApps.size})"
                    } else {
                        "Список приложений"
                    }
                    Text(
                        text = titleText,
                        style = MaterialTheme.typography.titleLarge,
                        fontSize = 20.sp,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            },
            navigationIcon = {
                ActionIcon(
                    onClick = {
                        if (viewState.isSearchActive) {
                            keyboardController?.hide()
                            viewState.closeSearch()
                        } else {
                            if (!navController.popBackStack()) {
                                navController.navigate(Destination.HOME_APPSINFO.route)
                            }
                        }
                    },
                    icon = ImageVector.vectorResource(R.drawable.outline_arrow_back_24)
                )
            },
            actions = {
                Row(
                    modifier = Modifier.padding(end = 8.dp)
                ) {
                    if (viewState.isSearchActive) {
                        if (viewState.searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { viewState.updateSearchQuery("") }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Очистить поиск"
                                )
                            }
                        }
                        IconButton(
                            onClick = { keyboardController?.hide() }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Поиск"
                            )
                        }
                    } else {
                        IconButton(
                            onClick = { viewState.isSearchActive = true }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Поиск"
                            )
                        }
                    }
                    IconButton(
                        onClick = {
                            if (!viewState.isSearchActive) {
                                viewState.isSearchActive = true
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Mic,
                            contentDescription = "Голосовой поиск"
                        )
                    }
                }
            }
        )
        HorizontalDivider(
            modifier = modifier
                .fillMaxWidth()
                .padding(0.dp),
            thickness = 1.dp,
            color = Color.LightGray
        )
    }
}