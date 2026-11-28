package com.lifeos.app.core.navigation

import androidx.navigation.NavHostController

/**
 * Central navigation policy for top-level destinations.
 *
 * We intentionally do not use saveState/restoreState here: after returning
 * from an editor, restoring a stale tab back stack could turn navigation into
 * a silent no-op. Screens reload from Room and shared caches instead.
 */
fun NavHostController.navigateTopLevel(route: String) {
    if (route == AppRoutes.HOME) {
        val popped = popBackStack(AppRoutes.HOME, inclusive = false)
        if (!popped) {
            navigate(AppRoutes.HOME) { launchSingleTop = true }
        }
        return
    }
    navigate(route) {
        popUpTo(AppRoutes.HOME) { inclusive = false }
        launchSingleTop = true
    }
}

/** Opens editors/details without allowing duplicate entries on rapid taps. */
fun NavHostController.openScreen(route: String) {
    navigate(route) { launchSingleTop = true }
}
