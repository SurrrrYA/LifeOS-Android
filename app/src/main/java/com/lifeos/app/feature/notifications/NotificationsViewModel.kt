package com.lifeos.app.feature.notifications

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifeos.app.data.local.entity.NotificationEntity
import com.lifeos.app.domain.repository.NotificationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NotificationsViewModel @Inject constructor(
    private val repository: NotificationRepository
) : ViewModel() {

    var notifications by mutableStateOf<List<NotificationEntity>>(emptyList())
        private set

    val unreadCount: Int get() = notifications.count { !it.isRead }

    init {
        viewModelScope.launch {
            repository.observeAll().collect { notifications = it }
        }
    }

    fun markRead(notification: NotificationEntity) {
        if (notification.isRead) return
        viewModelScope.launch { repository.markRead(notification.id) }
    }

    fun markAllRead() {
        viewModelScope.launch { repository.markAllRead() }
    }

    fun clearAll() {
        viewModelScope.launch { repository.clearAll() }
    }
}
