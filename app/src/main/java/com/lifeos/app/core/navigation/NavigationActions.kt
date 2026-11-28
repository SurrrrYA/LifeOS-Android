package com.lifeos.app.core.navigation

import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController

/**
 * Central navigation policy for top-level destinations.
 *
 * Saved tab state is kept so that filters/scroll survive tab switches, but the
 * destination check in AppShell always reads the live NavController state. That
 * avoids the stale-callback bug that previously made a tab impossible to open.
 */
fun NavHostController.navigateTopLevel(route: String) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

/** Opens editors/details without allowing duplicate entries on rapid taps. */
fun NavHostController.openScreen(route: String) {
    navigate(route) { launchSingleTop = true }
}
