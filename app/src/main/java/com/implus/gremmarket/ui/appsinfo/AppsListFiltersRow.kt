package com.implus.gremmarket.ui.appsinfo

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowDropUp
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.FormatListBulleted
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.unit.dp
import com.implus.gremmarket.R
import com.implus.gremmarket.TextPrimary
import com.implus.gremmarket.ui.deviceapps.AppFilters
import com.implus.gremmarket.ui.deviceapps.isFilterToggled

@Composable
fun AppsListFiltersRow(
    viewState: AppsListViewState,
    modifier: Modifier = Modifier
) {
    var categoryMenuExpanded by remember { mutableStateOf(false) }

    val filterChipColors = FilterChipDefaults.filterChipColors().copy(
        selectedContainerColor = colorResource(R.color.MarketAccentBlue),
        selectedLabelColor = colorResource(R.color.FilterChipBlueText),
        selectedLeadingIconColor = colorResource(R.color.FilterChipBlueText),
        selectedTrailingIconColor = colorResource(R.color.FilterChipBlueText)
    )

    val secondaryFilters = remember(viewState.categoryFilter) {
        buildList {
            if (viewState.categoryFilter == AppsListFilter.ON_DEVICE ||
                viewState.categoryFilter == AppsListFilter.ALL
            ) {
                add(AppFilters.HAS_UPDATES)
            }
            add(AppFilters.GAMES)
        }
    }

    LazyRow(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Box(
                modifier = Modifier.padding(top=8.dp)
            ) {
                Surface(
                    onClick = { },
                    shape = RoundedCornerShape(8.dp),
                    color = Color.Transparent,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.size(32.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.FormatListBulleted,
                            contentDescription = "Сортировка",
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item {
            Box {
                FilterChip(
                    selected = true,
                    onClick = { categoryMenuExpanded = true },
                    leadingIcon = {
                        Icon(
                            imageVector = viewState.categoryFilter.iconVector,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    trailingIcon = {
                        Icon(
                            imageVector = if (categoryMenuExpanded) {
                                Icons.Filled.ArrowDropUp
                            } else {
                                Icons.Filled.ArrowDropDown
                            },
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    label = { Text(viewState.categoryFilter.label) },
                    colors = filterChipColors
                )

                DropdownMenu(
                    expanded = categoryMenuExpanded,
                    onDismissRequest = { categoryMenuExpanded = false },
                    containerColor = colorResource(R.color.MarketBackground)
                ) {
                    AppsListFilter.entries.forEach { filter ->
                        val isSelected = filter == viewState.categoryFilter
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = filter.label,
                                    color = if (isSelected) {
                                        colorResource(R.color.FilterChipBlueText)
                                    } else {
                                        TextPrimary
                                    }
                                )
                            },
                            modifier = if (isSelected) {
                                Modifier.background(colorResource(R.color.MarketAccentBlue))
                            } else {
                                Modifier
                            },
                            onClick = {
                                viewState.updateCategoryFilter(filter)
                                categoryMenuExpanded = false
                            }
                        )
                    }
                }
            }
        }

        items(secondaryFilters, key = { it.name }) { filter ->
            val selected = viewState.secondaryFilters.isFilterToggled(filter)
            FilterChip(
                selected = selected,
                onClick = { viewState.toggleSecondaryFilter(filter) },
                leadingIcon = {
                    if (selected) {
                        Icon(
                            imageVector = Icons.Filled.Done,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                },
                label = { Text(filter.label) },
                colors = filterChipColors
            )
        }
    }
}
