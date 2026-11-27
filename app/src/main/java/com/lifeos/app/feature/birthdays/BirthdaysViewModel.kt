package com.lifeos.app.feature.birthdays

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifeos.app.core.util.ImportantDateUi
import com.lifeos.app.core.util.nextBirthday
import com.lifeos.app.core.util.today
import com.lifeos.app.data.local.entity.ImportantDateCategory
import com.lifeos.app.data.local.entity.ImportantDateEntity
import com.lifeos.app.domain.repository.ImportantDateRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.time.temporal.ChronoUnit
import javax.inject.Inject

@HiltViewModel
class BirthdaysViewModel @Inject constructor(
    private val repository: ImportantDateRepository
) : ViewModel() {

    var items by mutableStateOf<List<ImportantDateEntity>>(emptyList())
        private set

    var query by mutableStateOf("")
    var categoryFilter by mutableStateOf<ImportantDateCategory?>(null)
    var showFilters by mutableStateOf(false)

    val upcoming: List<ImportantDateUi>
        get() {
            val normalized = query.trim().lowercase()
            val current = today()
            return items
                .filter { item ->
                    (normalized.isEmpty() || item.name.lowercase().contains(normalized) ||
                        item.notes.lowercase().contains(normalized)) &&
                        (categoryFilter == null || item.category == categoryFilter)
                }
                .map { item ->
                    val next = nextBirthday(item.date, current)
                    ImportantDateUi(
                        item = item,
                        nextDate = next,
                        daysUntil = ChronoUnit.DAYS.between(current, next)
                    )
                }
                .sortedBy { it.daysUntil }
        }

    val withinSevenDays: Int get() = items.count {
        ChronoUnit.DAYS.between(today(), nextBirthday(it.date)).let { days -> days in 0..7 }
    }

    init {
        viewModelScope.launch {
            repository.observeAll().collect { items = it }
        }
    }

    fun delete(item: ImportantDateEntity) {
        viewModelScope.launch { repository.softDelete(item.id) }
    }
}
