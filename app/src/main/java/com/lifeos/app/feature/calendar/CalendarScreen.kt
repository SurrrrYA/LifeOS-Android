package com.lifeos.app.feature.calendar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.lifeos.app.core.designsystem.component.ConfirmDeleteDialog
import com.lifeos.app.core.designsystem.component.EmptyState
import com.lifeos.app.core.designsystem.component.LifeOSCard
import com.lifeos.app.core.designsystem.component.ScreenTitle
import com.lifeos.app.core.designsystem.component.SectionHeader
import com.lifeos.app.core.util.formatDate
import com.lifeos.app.core.util.toMillis
import com.lifeos.app.data.local.entity.CalendarEventEntity
import com.lifeos.app.feature.calendar.components.AgendaItem
import com.lifeos.app.feature.calendar.components.HolidayItem
import com.lifeos.app.feature.calendar.components.MonthCalendar

@Composable
fun CalendarScreen(
    onAddEvent: () -> Unit,
    onEditEvent: (String) -> Unit,
    viewModel: CalendarViewModel = hiltViewModel()
) {
    var pendingDelete by remember { mutableStateOf<CalendarEventEntity?>(null) }

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                ScreenTitle(
                    title = "Kalender",
                    subtitle = "Agenda, hari penting, dan hari libur"
                )
            }
            item {
                LifeOSCard(contentPadding = PaddingValues(10.dp)) {
                    MonthCalendar(
                        month = viewModel.currentMonth,
                        selectedDate = viewModel.selectedDate,
                        eventsByDate = viewModel.eventsByDate,
                        holidaysByDate = viewModel.holidaysByDate,
                        onPreviousMonth = viewModel::previousMonth,
                        onNextMonth = viewModel::nextMonth,
                        onSelectDate = viewModel::selectDate,
                        onToday = viewModel::goToToday
                    )
                }
            }
            item {
                SectionHeader(
                    title = "Agenda ${formatDate(viewModel.selectedDate.toMillis())}",
                    subtitle = "Kegiatan pada tanggal terpilih",
                    actionLabel = "Tambah",
                    onAction = onAddEvent
                )
            }
            val selectedEvents = viewModel.selectedEvents
            val selectedHolidays = viewModel.selectedHolidays
            if (selectedEvents.isEmpty() && selectedHolidays.isEmpty()) {
                item {
                    LifeOSCard {
                        Text(
                            text = "Tidak ada agenda pada tanggal ini.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(selectedEvents, key = { "day-${it.id}" }) { event ->
                    AgendaItem(
                        event = event,
                        onClick = { onEditEvent(event.id) },
                        onDelete = { pendingDelete = event }
                    )
                }
                items(selectedHolidays, key = { "day-holiday-${it.id}" }) { holiday ->
                    HolidayItem(holiday = holiday)
                }
            }
            item {
                SectionHeader(
                    title = "Agenda mendatang"
                )
            }
            if (viewModel.upcomingEvents.isEmpty()) {
                item {
                    EmptyState(
                        title = "Belum ada agenda",
                        message = "Tambahkan jadwal agar tidak ada kegiatan yang terlewat.",
                        icon = Icons.Outlined.Event,
                        actionLabel = "Tambah agenda",
                        onAction = onAddEvent
                    )
                }
            } else {
                items(viewModel.upcomingEvents, key = { "up-${it.id}" }) { event ->
                    AgendaItem(
                        event = event,
                        onClick = { onEditEvent(event.id) },
                        onDelete = { pendingDelete = event }
                    )
                }
            }
            item {
                TextButton(onClick = { viewModel.showPast = !viewModel.showPast }) {
                    Text(
                        if (viewModel.showPast) "Sembunyikan agenda lampau"
                        else "Tampilkan agenda lampau"
                    )
                }
            }
            if (viewModel.showPast) {
                item {
                    SectionHeader(
                        title = "Agenda lampau",
                        subtitle = "${viewModel.pastEvents.size} kegiatan sudah lewat"
                    )
                }
                if (viewModel.pastEvents.isEmpty()) {
                    item {
                        Text(
                            text = "Belum ada agenda lampau.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    items(viewModel.pastEvents, key = { "past-${it.id}" }) { event ->
                        AgendaItem(
                            event = event,
                            onClick = { onEditEvent(event.id) },
                            onDelete = { pendingDelete = event }
                        )
                    }
                }
            }
            item {
                SectionHeader(
                    title = "Hari libur berikutnya",
                    subtitle = "Kalender nasional dan keagamaan 2026–2027"
                )
            }
            if (viewModel.upcomingHolidays.isEmpty()) {
                item {
                    Text(
                        text = "Tidak ada hari libur mendatang pada data awal.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                items(viewModel.upcomingHolidays, key = { "holiday-${it.id}" }) { holiday ->
                    HolidayItem(holiday = holiday)
                }
            }
            item { Spacer(Modifier.height(84.dp)) }
        }

        ExtendedFloatingActionButton(
            onClick = onAddEvent,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            icon = { Icon(Icons.Outlined.Add, contentDescription = null) },
            text = { Text("Agenda") }
        )
    }

    if (pendingDelete != null) {
        ConfirmDeleteDialog(
            message = "Agenda \"${pendingDelete?.title}\" akan dihapus.",
            onConfirm = {
                pendingDelete?.let(viewModel::deleteEvent)
                pendingDelete = null
            },
            onDismiss = { pendingDelete = null }
        )
    }
}
