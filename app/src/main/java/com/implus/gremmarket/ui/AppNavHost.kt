package com.implus.gremmarket.ui

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.implus.gremmarket.AccountScreen
import com.implus.gremmarket.AppsListScreen
import com.implus.gremmarket.DeviceAppsScreen
import com.implus.gremmarket.HomeScreen
import com.implus.gremmarket.ui.appsinfo.AppsListFilter

enum class Destination(
    val route: String,
    val label: String
) {
    ROOT("root", ""),
    HOME("home", ""),
    HOME_GAMES("home-games", "Игры"),
    HOME_APPSINFO("home-apps-info", "Вы"),
    ACCOUNT("account", "Аккаунт"),
    DEVICEAPPS("device-apps", ""),
    DEVICEAPPS_GENERAL("device-apps-general", "Общие сведения"),
    DEVICEAPPS_APPS("device-apps-management", "Управление"),
    APPSLIST("apps-list?filter={filter}", "Список приложений")
}

fun appsListRoute(filter: AppsListFilter = AppsListFilter.ALL): String {
    return "apps-list?filter=${filter.name}"
}

@Composable
fun AppNavHost(
    navController: NavHostController = rememberNavController(),
    startDestination: Destination = Destination.HOME_GAMES,
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val currentGraph = backStackEntry?.destination?.hierarchy?.lastOrNull()?.route

    NavHost(
        navController,
        route = Destination.ROOT.route,
        startDestination = startDestination.route
    ) {
        navigation(route = Destination.HOME.route, startDestination = Destination.HOME_GAMES.route) {
            composable(Destination.HOME_GAMES.route) {
                HomeScreen()
            }
            composable(Destination.HOME_APPSINFO.route) {
                HomeScreen()
            }
        }
        composable(
            route = Destination.APPSLIST.route,
            arguments = listOf(
                navArgument("filter") {
                    type = NavType.StringType
                    defaultValue = AppsListFilter.ALL.name
                }
            )
        ) { entry ->
            val filterArg = entry.arguments?.getString("filter") ?: AppsListFilter.ALL.name
            val initialFilter = runCatching { AppsListFilter.valueOf(filterArg) }
                .getOrDefault(AppsListFilter.ALL)
            AppsListScreen(initialFilter = initialFilter)
        }
        composable(
            route = Destination.ACCOUNT.route,
            enterTransition = {
                slideIntoContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(300)
                )
            },
            exitTransition = {
                slideOutOfContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Right,
                    animationSpec = tween(300)
                )
            }
        ) {
            AccountScreen()
        }
        navigation(route = Destination.DEVICEAPPS.route, startDestination = Destination.DEVICEAPPS_GENERAL.route) {
            composable(Destination.DEVICEAPPS_GENERAL.route) {
                DeviceAppsScreen()
            }
            composable(Destination.DEVICEAPPS_APPS.route) {
                DeviceAppsScreen()
            }
        }
    }
}