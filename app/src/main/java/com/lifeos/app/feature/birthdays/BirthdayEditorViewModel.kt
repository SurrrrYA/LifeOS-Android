package com.lifeos.app.feature.birthdays

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifeos.app.core.util.monthDayIndex
import com.lifeos.app.core.util.today
import com.lifeos.app.core.util.toLocalDate
import com.lifeos.app.core.util.toMillis
import com.lifeos.app.data.local.entity.ImportantDateCategory
import com.lifeos.app.data.local.entity.ImportantDateEntity
import com.lifeos.app.domain.repository.ImportantDateRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class BirthdayEditorViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: ImportantDateRepository
) : ViewModel() {

    private val birthdayId: String? = savedStateHandle["birthdayId"]
    private var original: ImportantDateEntity? = null

    var isLoading by mutableStateOf(birthdayId != null)
        private set

    var name by mutableStateOf("")
    var category by mutableStateOf(ImportantDateCategory.KELUARGA)
    var date by mutableStateOf(today().toMillis())
    var birthYearText by mutableStateOf("")
    var notes by mutableStateOf("")
    var nameError by mutableStateOf(false)
    var yearError by mutableStateOf(false)
    var showDeleteDialog by mutableStateOf(false)

    val isEditing: Boolean get() = birthdayId != null

    init {
        if (birthdayId != null) {
            viewModelScope.launch {
                repository.getById(birthdayId)?.let { item ->
                    original = item
                    name = item.name
                    category = item.category
                    date = item.date
                    birthYearText = item.birthYear?.toString().orEmpty()
                    notes = item.notes
                }
                isLoading = false
            }
        }
    }

    fun save(onSaved: () -> Unit) {
        if (name.isBlank()) {
            nameError = true
            return
        }
        val currentYear = LocalDate.now().year
        val birthYear = birthYearText.trim().toIntOrNull()
        if (birthYearText.isNotBlank() && (birthYear == null || birthYear !in 1900..currentYear)) {
            yearError = true
            return
        }
        nameError = false
        yearError = false
        val base = original
        val importantDate = if (base != null) {
            base.copy(
                name = name.trim(),
                category = category,
                date = date,
                monthDay = monthDayIndex(date.toLocalDate()),
                birthYear = birthYear,
                notes = notes.trim()
            )
        } else {
            ImportantDateEntity(
                name = name.trim(),
                category = category,
                date = date,
                monthDay = monthDayIndex(date.toLocalDate()),
                birthYear = birthYear,
                notes = notes.trim()
            )
        }
        viewModelScope.launch {
            repository.save(importantDate)
            onSaved()
        }
    }

    fun delete(onDeleted: () -> Unit) {
        val id = birthdayId ?: return
        viewModelScope.launch {
            repository.softDelete(id)
            onDeleted()
        }
    }
}
