package com.lifeos.app.core.notification

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Carries a destination from a notification tap into Compose navigation.
 *
 * MainActivity writes the route from its intent, and AppShell consumes it once
 * the NavController is ready.
 */
object NotificationNavigation {
    const val EXTRA_ROUTE = "com.lifeos.app.extra.NOTIFICATION_ROUTE"
    const val EXTRA_NOTIFICATION_ID = "com.lifeos.app.extra.NOTIFICATION_ID"

    private val _pendingRoute = MutableStateFlow<String?>(null)
    val pendingRoute: StateFlow<String?> = _pendingRoute.asStateFlow()

    fun request(route: String?) {
        if (!route.isNullOrBlank()) {
            _pendingRoute.value = route
        }
    }

    fun consume() {
        _pendingRoute.value = null
    }
}
