package com.lifeos.app.feature.calendar

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifeos.app.core.notification.EventSoonScheduler
import com.lifeos.app.core.util.combineDateTime
import com.lifeos.app.core.util.today
import com.lifeos.app.core.util.toLocalDate
import com.lifeos.app.core.util.toLocalTime
import com.lifeos.app.core.util.toMillis
import com.lifeos.app.data.local.entity.CalendarEventEntity
import com.lifeos.app.data.local.entity.EventCategory
import com.lifeos.app.domain.repository.CalendarRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EventEditorViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: CalendarRepository,
    @param:ApplicationContext private val context: Context
) : ViewModel() {

    private val eventId: String? = savedStateHandle["eventId"]
    private var original: CalendarEventEntity? = null

    var isLoading by mutableStateOf(eventId != null)
        private set

    var title by mutableStateOf("")
    var category by mutableStateOf(EventCategory.GENERAL)
    var location by mutableStateOf("")
    var startDate by mutableStateOf(today().toMillis())
    var startHour by mutableStateOf(9)
    var startMinute by mutableStateOf(0)
    var endDate by mutableStateOf(today().toMillis())
    var endHour by mutableStateOf(10)
    var endMinute by mutableStateOf(0)
    var notes by mutableStateOf("")
    var titleError by mutableStateOf(false)
    var timeError by mutableStateOf(false)
    var showDeleteDialog by mutableStateOf(false)

    val isEditing: Boolean get() = eventId != null
    val startAt: Long get() = combineDateTime(startDate, startHour, startMinute)
    val endAt: Long get() = combineDateTime(endDate, endHour, endMinute)

    init {
        if (eventId != null) {
            viewModelScope.launch {
                repository.getEvent(eventId)?.let { event ->
                    original = event
                    title = event.title
                    category = event.category
                    location = event.location
                    val start = event.startAt
                    startDate = start.toLocalDate().toMillis()
                    startHour = start.toLocalTime().hour
                    startMinute = start.toLocalTime().minute
                    val end = event.endAt
                    endDate = end.toLocalDate().toMillis()
                    endHour = end.toLocalTime().hour
                    endMinute = end.toLocalTime().minute
                    notes = event.notes
                }
                isLoading = false
            }
        }
    }

    fun save(onSaved: () -> Unit) {
        if (title.isBlank()) {
            titleError = true
            return
        }
        if (endAt < startAt) {
            timeError = true
            return
        }
        titleError = false
        timeError = false
        val base = original
        val event = if (base != null) {
            base.copy(
                title = title.trim(),
                category = category,
                location = location.trim(),
                startAt = startAt,
                endAt = endAt,
                notes = notes.trim()
            )
        } else {
            CalendarEventEntity(
                title = title.trim(),
                category = category,
                location = location.trim(),
                startAt = startAt,
                endAt = endAt,
                notes = notes.trim()
            )
        }
        viewModelScope.launch {
            repository.saveEvent(event)
            EventSoonScheduler.schedule(context, event.id, event.startAt)
            onSaved()
        }
    }

    fun delete(onDeleted: () -> Unit) {
        val id = eventId ?: return
        viewModelScope.launch {
            repository.softDeleteEvent(id)
            EventSoonScheduler.cancel(context, id)
            onDeleted()
        }
    }
}
