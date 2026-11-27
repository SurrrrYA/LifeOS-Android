package com.lifeos.app.feature.calendar

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifeos.app.core.util.WIB
import com.lifeos.app.core.util.toLocalDate
import com.lifeos.app.data.local.entity.CalendarEventEntity
import com.lifeos.app.data.local.entity.HolidayEntity
import com.lifeos.app.domain.repository.CalendarRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject

@HiltViewModel
class CalendarViewModel @Inject constructor(
    private val repository: CalendarRepository
) : ViewModel() {

    var events by mutableStateOf<List<CalendarEventEntity>>(emptyList())
        private set
    var holidays by mutableStateOf<List<HolidayEntity>>(emptyList())
        private set

    var currentMonth by mutableStateOf(YearMonth.now(WIB))
    var selectedDate by mutableStateOf(LocalDate.now(WIB))
    var showPast by mutableStateOf(false)

    val eventsByDate: Map<LocalDate, List<CalendarEventEntity>>
        get() = events.groupBy { it.startAt.toLocalDate() }

    val holidaysByDate: Map<LocalDate, List<HolidayEntity>>
        get() = holidays.groupBy { it.date.toLocalDate() }

    val selectedEvents: List<CalendarEventEntity>
        get() = eventsByDate[selectedDate].orEmpty()

    val selectedHolidays: List<HolidayEntity>
        get() = holidaysByDate[selectedDate].orEmpty()

    val upcomingEvents: List<CalendarEventEntity>
        get() = events.filter { it.endAt >= System.currentTimeMillis() }.sortedBy { it.startAt }

    val pastEvents: List<CalendarEventEntity>
        get() = events.filter { it.endAt < System.currentTimeMillis() }.sortedByDescending { it.startAt }

    val upcomingHolidays: List<HolidayEntity>
        get() {
            val today = LocalDate.now(WIB)
            return holidays.filter { it.date.toLocalDate() >= today }.sortedBy { it.date }.take(4)
        }

    init {
        viewModelScope.launch {
            repository.observeEvents().collect { events = it }
        }
        viewModelScope.launch {
            repository.observeHolidays().collect { holidays = it }
        }
    }

    fun previousMonth() {
        currentMonth = currentMonth.minusMonths(1)
    }

    fun nextMonth() {
        currentMonth = currentMonth.plusMonths(1)
    }

    fun selectDate(date: LocalDate) {
        selectedDate = date
        val month = YearMonth.from(date)
        if (month != currentMonth) currentMonth = month
    }

    fun goToToday() {
        val today = LocalDate.now(WIB)
        selectedDate = today
        currentMonth = YearMonth.from(today)
    }

    fun deleteEvent(event: CalendarEventEntity) {
        viewModelScope.launch { repository.softDeleteEvent(event.id) }
    }
}
