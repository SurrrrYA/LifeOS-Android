package com.lifeos.app.core.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.material3.MaterialTheme
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.lifeos.app.core.notification.NotificationNavigation
import com.lifeos.app.data.preferences.AppPreferences
import com.lifeos.app.ui.ShellViewModel
import kotlinx.coroutines.launch

@Composable
fun LifeOSApp(preferences: AppPreferences) {
    val navController = rememberNavController()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val fullScreen = AppRoutes.isFullScreen(currentRoute)

    val shellViewModel: ShellViewModel = hiltViewModel()
    val unreadCount by shellViewModel.unreadCount.collectAsStateWithLifecycle()

    val mainRoutes = rememberMainRoutes()
    val pendingNotificationRoute by NotificationNavigation.pendingRoute.collectAsStateWithLifecycle()

    LaunchedEffect(pendingNotificationRoute) {
        val route = pendingNotificationRoute ?: return@LaunchedEffect
        NotificationNavigation.consume()
        if (route == navController.currentDestination?.route) return@LaunchedEffect
        if (route in mainRoutes) {
            navController.navigateTopLevel(route)
        } else {
            navController.openScreen(route)
        }
    }

    fun navigateTo(route: String) {
        scope.launch { drawerState.close() }
        // Read the live destination instead of the captured route state.
        // The bottom bar callback can be memoized by Compose and otherwise
        // keep an old currentRoute, which turns navigation into a no-op.
        if (route == navController.currentDestination?.route) return
        if (route in mainRoutes) {
            navController.navigateTopLevel(route)
        } else {
            navController.openScreen(route)
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = !fullScreen,
        drawerContent = {
            AppDrawer(
                currentRoute = currentRoute,
                preferences = preferences,
                unreadCount = unreadCount,
                onNavigate = ::navigateTo,
                onClose = { scope.launch { drawerState.close() } }
            )
        }
    ) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                if (!fullScreen) {
                    AppTopBar(
                        title = titleForRoute(currentRoute),
                        userName = preferences.userName,
                        unreadCount = unreadCount,
                        showDate = currentRoute == AppRoutes.HOME,
                        onMenu = { scope.launch { drawerState.open() } },
                        onNotifications = { navigateTo(AppRoutes.NOTIFICATIONS) },
                        onProfile = { navigateTo(AppRoutes.SETTINGS) }
                    )
                }
            },
            bottomBar = {
                if (!fullScreen) {
                    AppBottomBar(
                        currentRoute = currentRoute,
                        onNavigate = ::navigateTo
                    )
                }
            }
        ) { padding ->
            AppNavGraph(
                navController = navController,
                modifier = Modifier.padding(padding)
            )
        }
    }
}

@Composable
private fun rememberMainRoutes(): Set<String> {
    return androidx.compose.runtime.remember {
        (BottomDestinations.map { it.route } + ModuleDestinations.map { it.route }).toSet()
    }
}
