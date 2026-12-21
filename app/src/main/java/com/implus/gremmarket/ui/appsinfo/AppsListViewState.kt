package com.implus.gremmarket.ui.appsinfo

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.implus.gremmarket.ui.deviceapps.AppFilters
import com.implus.gremmarket.ui.deviceapps.AppInfo
import com.implus.gremmarket.ui.deviceapps.AppsRepository
import com.implus.gremmarket.ui.deviceapps.DeviceAppsManagementLoadingStates
import com.implus.gremmarket.ui.deviceapps.DownloadProgress
import com.implus.gremmarket.ui.deviceapps.appliesTo
import com.implus.gremmarket.ui.deviceapps.toggleFilter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.yield

enum class AppsListFilter(
    val label: String
) {
    ALL("Все"),
    ON_DEVICE("На устройстве"),
    NOT_INSTALLED("Скачанные ранее"),
    WISHLIST("Список желаний"),
    ARCHIVE("Архив");

    fun matches(app: AppInfo): Boolean {
        return when (this) {
            ALL -> true
            ON_DEVICE -> app.installed
            NOT_INSTALLED -> !app.installed && !app.archive && !app.wishlist
            WISHLIST -> app.wishlist && !app.installed
            ARCHIVE -> app.archive
        }
    }

    companion object {
        val sectionCategories = listOf(ON_DEVICE, NOT_INSTALLED, WISHLIST, ARCHIVE)
    }
}

class AppsListViewState(
    private val appsRepository: AppsRepository,
    initialFilter: AppsListFilter = AppsListFilter.ALL
) : ViewModel() {

    var loadingState by mutableStateOf(DeviceAppsManagementLoadingStates.LOADING)
    var categoryFilter by mutableStateOf(initialFilter)
        private set
    var secondaryFilters by mutableIntStateOf(0)
        private set
    var searchQuery by mutableStateOf("")
        private set
    var isSearchActive by mutableStateOf(false)

    var shownApps by mutableStateOf<List<Int>>(emptyList())
        private set

    val apps: List<AppInfo>
        get() = appsRepository.apps

    val activeDownloads: Map<Int, DownloadProgress>
        get() = appsRepository.activeDownloads

    init {
        viewModelScope.launch {
            snapshotFlow { appsRepository.apps }
                .collect {
                    recomputeShownAppsSync()
                }
        }
    }

    fun updateCategoryFilter(filter: AppsListFilter) {
        if (categoryFilter == filter) return
        categoryFilter = filter
        if (filter != AppsListFilter.ON_DEVICE && filter != AppsListFilter.ALL) {
            secondaryFilters = secondaryFilters and AppFilters.HAS_UPDATES.flagBit.inv()
        }
        queryShownAppsByFilter()
    }

    fun toggleSecondaryFilter(filter: AppFilters) {
        secondaryFilters = secondaryFilters.toggleFilter(filter)
        queryShownAppsByFilter()
    }

    fun updateSearchQuery(query: String) {
        searchQuery = query
        recomputeShownAppsSync()
    }

    fun closeSearch() {
        isSearchActive = false
        if (searchQuery.isNotEmpty()) {
            searchQuery = ""
            recomputeShownAppsSync()
        }
    }

    fun queryShownAppsByFilter() {
        viewModelScope.launch {
            try {
                if (loadingState != DeviceAppsManagementLoadingStates.LOADING) {
                    loadingState = DeviceAppsManagementLoadingStates.APPS_LOADING
                    yield()
                }
                val currentApps = appsRepository.apps
                val currentCategory = categoryFilter
                val currentSecondary = secondaryFilters
                val currentQuery = searchQuery.trim()

                val filtered = withContext(Dispatchers.Default) {
                    filterAppIndices(currentApps, currentCategory, currentSecondary, currentQuery)
                }
                shownApps = filtered
            } finally {
                if (loadingState == DeviceAppsManagementLoadingStates.APPS_LOADING) {
                    loadingState = DeviceAppsManagementLoadingStates.APPS_SHOWN
                }
            }
        }
    }

    private fun recomputeShownAppsSync() {
        shownApps = filterAppIndices(
            appsRepository.apps,
            categoryFilter,
            secondaryFilters,
            searchQuery.trim()
        )
    }

    private fun filterAppIndices(
        appList: List<AppInfo>,
        category: AppsListFilter,
        secondaryFlags: Int,
        query: String
    ): List<Int> {
        return appList.indices.filter { index ->
            val app = appList[index]
            category.matches(app) &&
                app.appliesTo(secondaryFlags) &&
                (query.isEmpty() || app.name.contains(query, ignoreCase = true))
        }
    }

    fun startDownload(appId: Int) {
        appsRepository.startDownload(listOf(appId))
    }

    fun cancelDownload(appId: Int) {
        appsRepository.cancelDownload(appId)
    }
}

val LocalAppsListState = staticCompositionLocalOf<AppsListViewState> {
    error("AppsListViewState not provided")
}
