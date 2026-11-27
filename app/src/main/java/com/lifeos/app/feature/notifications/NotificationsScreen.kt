package com.lifeos.app.feature.notifications

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.lifeos.app.core.designsystem.component.ConfirmDeleteDialog
import com.lifeos.app.core.designsystem.component.DetailScaffold
import com.lifeos.app.core.designsystem.component.EmptyState
import com.lifeos.app.feature.notifications.components.NotificationItem

@Composable
fun NotificationsScreen(
    onBack: () -> Unit,
    onNavigate: (String) -> Unit,
    viewModel: NotificationsViewModel = hiltViewModel()
) {
    var showClearDialog by remember { mutableStateOf(false) }

    DetailScaffold(
        title = "Pusat Notifikasi",
        onBack = onBack,
        actions = {
            if (viewModel.unreadCount > 0) {
                TextButton(onClick = viewModel::markAllRead) { Text("Baca semua") }
            }
            IconButton(onClick = { showClearDialog = true }) {
                Icon(Icons.Outlined.DeleteSweep, contentDescription = "Bersihkan notifikasi")
            }
        }
    ) { padding ->
        if (viewModel.notifications.isEmpty()) {
            EmptyState(
                title = "Belum ada notifikasi",
                message = "Pengingat deadline, agenda, interview, dan ulang tahun akan muncul di sini.",
                icon = Icons.Outlined.Notifications,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(viewModel.notifications, key = { it.id }) { notification ->
                    NotificationItem(
                        notification = notification,
                        onClick = {
                            viewModel.markRead(notification)
                            notification.relatedRoute?.let(onNavigate)
                        }
                    )
                }
            }
        }
    }

    if (showClearDialog) {
        ConfirmDeleteDialog(
            title = "Bersihkan notifikasi?",
            message = "Seluruh riwayat notifikasi akan dihapus.",
            confirmLabel = "Bersihkan",
            onConfirm = {
                viewModel.clearAll()
                showClearDialog = false
            },
            onDismiss = { showClearDialog = false }
        )
    }
}
