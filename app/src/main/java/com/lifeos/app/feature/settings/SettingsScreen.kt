package com.lifeos.app.feature.settings

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Logout
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material.icons.outlined.Upload
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lifeos.app.BuildConfig
import com.lifeos.app.core.designsystem.component.ConfirmDeleteDialog
import com.lifeos.app.core.designsystem.component.LifeOSCard
import com.lifeos.app.core.designsystem.component.LifeOSFilterChipRow
import com.lifeos.app.core.designsystem.component.LifeOSSwitchRow
import com.lifeos.app.core.designsystem.component.ScreenTitle
import com.lifeos.app.core.notification.NotificationPresenter
import com.lifeos.app.core.notification.NotificationScheduler
import com.lifeos.app.core.util.formatDateTime
import com.lifeos.app.core.util.initialsOf
import com.lifeos.app.data.preferences.ThemeMode
import com.lifeos.app.feature.settings.components.ProfileDialog
import com.lifeos.app.feature.settings.components.SettingsActionRow
import com.lifeos.app.feature.settings.components.SettingsSection
import com.lifeos.app.feature.settings.components.SettingsValueRow
import com.lifeos.app.feature.settings.components.WeatherCityDialog

@Composable
fun SettingsScreen(
    onNavigateLogin: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val session by viewModel.session.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    var showProfileDialog by remember { mutableStateOf(false) }
    var showCityDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }
    val online = remember { hasInternet(context) }
    var notificationGranted by remember { mutableStateOf(hasNotificationPermission(context)) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        notificationGranted = granted
        if (granted) {
            val posted = NotificationPresenter.showTest(context)
            Toast.makeText(
                context,
                if (posted) "Notifikasi tes dikirim" else "Notifikasi masih diblokir",
                Toast.LENGTH_SHORT
            ).show()
        } else {
            Toast.makeText(context, "Izin notifikasi ditolak", Toast.LENGTH_SHORT).show()
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri -> uri?.let(viewModel::exportTo) }

    val restoreLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri -> uri?.let(viewModel::importFrom) }

    LaunchedEffect(viewModel.message) {
        viewModel.message?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessage()
        }
    }

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                ScreenTitle(
                    title = "Pengaturan",
                    subtitle = "Profil, preferensi, data, dan sistem"
                )
            }
            if (viewModel.isBusy) {
                item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
            }
            item {
                LifeOSCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(52.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = initialsOf(preferences.userName),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = preferences.userName,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = preferences.userEmail.ifBlank { "Belum ada email" },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { showProfileDialog = true }) {
                            Icon(Icons.Outlined.Edit, contentDescription = "Edit profil")
                        }
                    }
                }
            }
            item {
                SettingsSection(title = "Akun Cloud") {
                    if (session == null) {
                        SettingsActionRow(
                            icon = Icons.Outlined.Cloud,
                            title = "Masuk ke akun cloud",
                            subtitle = if (viewModel.supabaseConfigured) {
                                "Untuk sinkronisasi catatan, tugas, proyek, dan program kerja"
                            } else {
                                "Supabase belum dikonfigurasi"
                            },
                            onClick = onNavigateLogin
                        )
                        Text(
                            text = "Aplikasi tetap bisa dipakai offline tanpa login.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        SettingsValueRow("Email", session?.email ?: "-")
                        SettingsValueRow("User ID", session?.userId?.take(8) ?: "-")
                        SettingsActionRow(
                            icon = Icons.Outlined.Logout,
                            title = "Keluar dari akun",
                            subtitle = "Data lokal tetap tersimpan",
                            onClick = { showLogoutDialog = true }
                        )
                    }
                }
            }
            if (session != null) {
                item {
                    SettingsSection(title = "Sinkronisasi") {
                        SettingsValueRow(
                            "Terakhir sync",
                            if (preferences.lastSyncAt > 0L) {
                                formatDateTime(preferences.lastSyncAt)
                            } else {
                                "Belum pernah"
                            }
                        )
                        SettingsValueRow("Konflik tercatat", preferences.syncConflictCount.toString())
                        if (preferences.lastSyncMessage.isNotBlank()) {
                            Text(
                                text = preferences.lastSyncMessage,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        if (viewModel.isSyncing) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Menyinkronkan...",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else {
                            SettingsActionRow(
                                icon = Icons.Outlined.Sync,
                                title = "Sync sekarang",
                                subtitle = "Catatan, tugas, proyek, dan program kerja",
                                onClick = viewModel::syncNow
                            )
                        }
                    }
                }
            }
            item {
                SettingsSection(title = "Tampilan") {
                    LifeOSFilterChipRow(
                        options = listOf("Terang", "Gelap", "Sistem"),
                        selected = when (preferences.themeMode) {
                            ThemeMode.LIGHT -> "Terang"
                            ThemeMode.DARK -> "Gelap"
                            ThemeMode.SYSTEM -> "Sistem"
                        },
                        onSelect = { label ->
                            val mode = when (label) {
                                "Terang" -> ThemeMode.LIGHT
                                "Gelap" -> ThemeMode.DARK
                                else -> ThemeMode.SYSTEM
                            }
                            viewModel.setThemeMode(mode)
                        },
                        includeAll = false
                    )
                    Spacer(Modifier.height(4.dp))
                    SettingsValueRow("Zona waktu", "Asia/Jakarta (WIB)")
                }
            }
            item {
                SettingsSection(title = "Cuaca") {
                    SettingsActionRow(
                        icon = Icons.Outlined.Cloud,
                        title = "Kota cuaca",
                        subtitle = preferences.weatherCity,
                        onClick = {
                            viewModel.clearCitySearch()
                            showCityDialog = true
                        }
                    )
                    Text(
                        text = "Data cuaca dari Open-Meteo. Default Purwokerto.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            item {
                SettingsSection(title = "Notifikasi") {
                    LifeOSSwitchRow(
                        title = "Aktifkan notifikasi",
                        subtitle = if (notificationGranted) "Izin notifikasi diberikan" else "Izin notifikasi belum diberikan",
                        checked = preferences.notificationsEnabled,
                        onCheckedChange = { enabled ->
                            viewModel.setNotificationsEnabled(enabled)
                            if (enabled && !hasNotificationPermission(context)) {
                                notificationPermissionLauncher.launch(
                                    Manifest.permission.POST_NOTIFICATIONS
                                )
                            }
                        }
                    )
                    if (preferences.notificationsEnabled) {
                        LifeOSSwitchRow(
                            title = "Deadline tugas",
                            subtitle = "Pengingat maksimal 3 hari sebelum deadline",
                            checked = preferences.taskNotifications,
                            onCheckedChange = viewModel::setTaskNotifications
                        )
                        LifeOSSwitchRow(
                            title = "Agenda",
                            subtitle = "Pengingat agenda terdekat",
                            checked = preferences.eventNotifications,
                            onCheckedChange = viewModel::setEventNotifications
                        )
                        LifeOSSwitchRow(
                            title = "Ulang tahun",
                            subtitle = "Pengingat maksimal 7 hari sebelumnya",
                            checked = preferences.birthdayNotifications,
                            onCheckedChange = viewModel::setBirthdayNotifications
                        )
                    }
                    SettingsActionRow(
                        icon = Icons.Outlined.Notifications,
                        title = "Tes notifikasi",
                        subtitle = "Cek suara, getaran, dan pop-up",
                        onClick = {
                            if (!hasNotificationPermission(context)) {
                                notificationPermissionLauncher.launch(
                                    Manifest.permission.POST_NOTIFICATIONS
                                )
                            } else {
                                val posted = NotificationPresenter.showTest(context)
                                Toast.makeText(
                                    context,
                                    if (posted) {
                                        "Notifikasi tes dikirim"
                                    } else {
                                        "Notifikasi diblokir. Buka pengaturan izin."
                                    },
                                    Toast.LENGTH_LONG
                                ).show()
                                if (!posted) openNotificationSettings(context)
                            }
                        }
                    )
                    SettingsActionRow(
                        icon = Icons.Outlined.Notifications,
                        title = "Pengaturan notifikasi sistem",
                        subtitle = "Buka pengaturan izin Android",
                        onClick = { openNotificationSettings(context) }
                    )
                    SettingsActionRow(
                        icon = Icons.Outlined.Info,
                        title = "Baterai & autostart",
                        subtitle = "Buka info app agar pengingat tidak tertunda",
                        onClick = { openAppInfoSettings(context) }
                    )
                    SettingsActionRow(
                        icon = Icons.Outlined.Notifications,
                        title = "Periksa pengingat sekarang",
                        subtitle = "Jalankan pemeriksaan notifikasi",
                        onClick = {
                            NotificationScheduler.runNow(context)
                            Toast.makeText(
                                context,
                                "Pemeriksaan pengingat dijalankan",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    )
                }
            }
            item {
                SettingsSection(title = "Data") {
                    SettingsActionRow(
                        icon = Icons.Outlined.Download,
                        title = "Ekspor / Backup",
                        subtitle = "Simpan seluruh data sebagai JSON",
                        onClick = { exportLauncher.launch("lifeos-backup.json") }
                    )
                    SettingsActionRow(
                        icon = Icons.Outlined.Upload,
                        title = "Restore",
                        subtitle = "Pulihkan data dari backup JSON",
                        onClick = { restoreLauncher.launch(arrayOf("application/json")) }
                    )
                    SettingsActionRow(
                        icon = Icons.Outlined.Delete,
                        title = "Hapus semua data",
                        subtitle = "Tindakan ini tidak dapat dibatalkan",
                        onClick = { showDeleteDialog = true }
                    )
                }
            }
            item {
                SettingsSection(title = "Sistem") {
                    SettingsValueRow("Koneksi", if (online) "Online" else "Offline")
                    SettingsValueRow(
                        "Sinkronisasi",
                        if (session != null) "Lokal + cloud aktif" else "Lokal aktif • cloud belum login"
                    )
                    SettingsValueRow(
                        "Backend",
                        if (viewModel.supabaseConfigured) {
                            "Supabase terkonfigurasi"
                        } else {
                            "Supabase belum dikonfigurasi"
                        }
                    )
                    SettingsValueRow("Versi aplikasi", BuildConfig.VERSION_NAME)
                    SettingsValueRow("Zona waktu", "WIB (UTC+7)")
                }
            }
            item {
                LifeOSCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Outlined.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("LifeOS", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "Personal Life Management System • Offline-first",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(84.dp)) }
        }
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
        )
    }

    if (showProfileDialog) {
        ProfileDialog(
            currentName = preferences.userName,
            currentEmail = preferences.userEmail,
            onDismiss = { showProfileDialog = false },
            onSave = { name, email ->
                viewModel.updateProfile(name, email)
                showProfileDialog = false
            }
        )
    }

    if (showCityDialog) {
        WeatherCityDialog(
            query = viewModel.cityQuery,
            results = viewModel.cityResults,
            searching = viewModel.citySearching,
            error = viewModel.cityError,
            onQueryChange = { viewModel.cityQuery = it },
            onSearch = { viewModel.searchCities(viewModel.cityQuery) },
            onSelect = { city ->
                viewModel.selectCity(city)
                showCityDialog = false
            },
            onDismiss = { showCityDialog = false }
        )
    }

    if (showDeleteDialog) {
        ConfirmDeleteDialog(
            title = "Hapus semua data?",
            message = "Seluruh catatan, tugas, transaksi, dan data lain akan dihapus permanen dari perangkat.",
            onConfirm = {
                viewModel.deleteAllData()
                showDeleteDialog = false
            },
            onDismiss = { showDeleteDialog = false }
        )
    }

    if (showLogoutDialog) {
        ConfirmDeleteDialog(
            title = "Keluar dari akun?",
            message = "Sinkronisasi akan berhenti. Data lokal tetap tersimpan dan bisa dipakai offline.",
            confirmLabel = "Keluar",
            onConfirm = {
                viewModel.signOut()
                showLogoutDialog = false
            },
            onDismiss = { showLogoutDialog = false }
        )
    }
}

private fun hasInternet(context: Context): Boolean {
    val manager = context.getSystemService(ConnectivityManager::class.java) ?: return false
    val network = manager.activeNetwork ?: return false
    val capabilities = manager.getNetworkCapabilities(network) ?: return false
    return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
}

private fun hasNotificationPermission(context: Context): Boolean =
    Build.VERSION.SDK_INT < 33 ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
        PackageManager.PERMISSION_GRANTED

private fun openNotificationSettings(context: Context) {
    val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
            .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
    } else {
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
            .setData(Uri.parse("package:${context.packageName}"))
    }
    runCatching { context.startActivity(intent) }
}

private fun openAppInfoSettings(context: Context) {
    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
        .setData(Uri.parse("package:${context.packageName}"))
    runCatching { context.startActivity(intent) }
}
