package com.installeryz.app.ui.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.installeryz.app.ui.theme.InstallerYzTheme
import com.installeryz.app.ui.screens.home.HomeScreen
import com.installeryz.app.ui.screens.apps.AppsScreen
import com.installeryz.app.ui.screens.downloads.DownloadsScreen
import com.installeryz.app.ui.screens.security.SecurityScreen
import com.installeryz.app.ui.screens.settings.SettingsScreen
import com.installeryz.app.ui.screens.AppDetailsScreen

/** Main navigation destination routes. */
object NavRoutes {
    const val home = "home"
    const val apps = "apps"
    const val downloads = "downloads"
    const val security = "security"
    const val settings = "settings"
    const val appDetails = "app_details/{packageName}"
}

/** Installs the main navigation graph with bottom navigation. */
@Composable
fun InstallerYzNavHost(modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier) {
    val navController = remember { rememberNavController() }
    val currentBackStack by navController.currentBackStackEntryAsState()
    val currentRoute = currentBackStack?.destination?.route

    InstallerYzTheme {
        Scaffold(
            modifier = modifier.fillMaxSize(),
            bottomBar = {
                BottomNavigation(
                    selectedRoute = currentRoute,
                    onRouteSelected = { route ->
                        navController.navigate(route) {
                            popUpTo(currentRoute) {
                                inclusive = true
                            }
                        }
                    }
                )
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = NavRoutes.home,
                modifier = androidx.compose.ui.Modifier.padding(innerPadding)
            ) {
                composable(NavRoutes.home) { HomeScreen() }
                composable(NavRoutes.apps) { AppsScreen() }
                composable(NavRoutes.downloads) { DownloadsScreen() }
                composable(NavRoutes.security) { SecurityScreen() }
                composable(NavRoutes.settings) { SettingsScreen() }
                composable(NavRoutes.appDetails) { backStackEntry ->
                    val packageName = backStackEntry.arguments?.getString("packageName") ?: ""
                    AppDetailsScreen(packageName = packageName)
                }
            }
        }
    }
}

/** Bottom navigation bar with the five main destinations. */
@Composable
@ExperimentalMaterialApi
private fun BottomNavigation(
    selectedRoute: String?,
    onRouteSelected: (String) -> Unit
) {
    androidx.compose.material3.NavigationBar(
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
    ) {
        items()
    }

    @Composable
    fun items() {
        androidx.compose.material3.NavigationBarItem(
            icon = { androidx.compose.material3.Icon(Icons.Default.Home, contentDescription = null) },
            label = { Text("Home") },
            selected = selectedRoute == NavRoutes.home,
            onClick = { onRouteSelected(NavRoutes.home) }
        )
        androidx.compose.material3.NavigationBarItem(
            icon = { androidx.compose.material3.Icon(Icons.Default.Smartphone, contentDescription = null) },
            label = { Text("Apps") },
            selected = selectedRoute == NavRoutes.apps,
            onClick = { onRouteSelected(NavRoutes.apps) }
        )
        androidx.compose.material3.NavigationBarItem(
            icon = { androidx.compose.material3.Icon(Icons.Default.Download, contentDescription = null) },
            label = { Text("Downloads") },
            selected = selectedRoute == NavRoutes.downloads,
            onClick = { onRouteSelected(NavRoutes.downloads) }
        )
        androidx.compose.material3.NavigationBarItem(
            icon = { androidx.compose.material3.Icon(Icons.Default.Security, contentDescription = null) },
            label = { Text("Security") },
            selected = selectedRoute == NavRoutes.security,
            onClick = { onRouteSelected(NavRoutes.security) }
        )
        androidx.compose.material3.NavigationBarItem(
            icon = { androidx.compose.material3.Icon(Icons.Default.Settings, contentDescription = null) },
            label = { Text("Settings") },
            selected = selectedRoute == NavRoutes.settings,
            onClick = { onRouteSelected(NavRoutes.settings) }
        )
    }
}
