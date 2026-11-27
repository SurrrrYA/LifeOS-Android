package com.lifeos.app.core.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Notes
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.BusinessCenter
import androidx.compose.material.icons.outlined.Cake
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Notes
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.ShowChart
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.ui.graphics.vector.ImageVector

data class AppDestination(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector = icon
)

val BottomDestinations = listOf(
    AppDestination(AppRoutes.HOME, "Home", Icons.Outlined.Home, Icons.Filled.Home),
    AppDestination(AppRoutes.NOTES, "Catatan", Icons.Outlined.Notes, Icons.Filled.Notes),
    AppDestination(AppRoutes.CALENDAR, "Kalender", Icons.Outlined.CalendarMonth, Icons.Filled.CalendarMonth),
    AppDestination(AppRoutes.INSIGHTS, "Insights", Icons.Outlined.Insights, Icons.Filled.Insights),
    AppDestination(AppRoutes.SETTINGS, "Pengaturan", Icons.Outlined.Settings, Icons.Filled.Settings)
)

val ModuleDestinations = listOf(
    AppDestination(AppRoutes.TASKS, "Tugas", Icons.Outlined.TaskAlt),
    AppDestination(AppRoutes.WORK, "Pekerjaan", Icons.Outlined.WorkOutline),
    AppDestination(AppRoutes.PROJECTS, "Proyek", Icons.Outlined.FolderOpen),
    AppDestination(AppRoutes.BIRTHDAYS, "Ulang Tahun", Icons.Outlined.Cake),
    AppDestination(AppRoutes.FINANCE, "Keuangan", Icons.Outlined.AccountBalanceWallet),
    AppDestination(AppRoutes.LEARNING, "Pembelajaran", Icons.Outlined.School),
    AppDestination(AppRoutes.CAREER, "Karier", Icons.Outlined.BusinessCenter),
    AppDestination(AppRoutes.INVESTMENTS, "Investasi", Icons.Outlined.ShowChart)
)

fun titleForRoute(route: String?): String = when (route) {
    AppRoutes.HOME -> "LifeOS"
    AppRoutes.NOTES -> "Catatan"
    AppRoutes.CALENDAR -> "Kalender"
    AppRoutes.INSIGHTS -> "Insights"
    AppRoutes.SETTINGS -> "Pengaturan"
    AppRoutes.TASKS -> "Tugas"
    AppRoutes.WORK -> "Pekerjaan"
    AppRoutes.PROJECTS -> "Proyek"
    AppRoutes.BIRTHDAYS -> "Ulang Tahun"
    AppRoutes.FINANCE -> "Keuangan"
    AppRoutes.LEARNING -> "Pembelajaran"
    AppRoutes.CAREER -> "Karier"
    AppRoutes.INVESTMENTS -> "Investasi"
    AppRoutes.NOTIFICATIONS -> "Notifikasi"
    else -> "LifeOS"
}
