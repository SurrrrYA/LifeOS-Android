package com.lifeos.app.feature.work

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifeos.app.data.local.entity.WorkItemEntity
import com.lifeos.app.data.local.entity.WorkStatus
import com.lifeos.app.data.local.entity.WorkType
import com.lifeos.app.domain.repository.WorkRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WorkEditorViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: WorkRepository
) : ViewModel() {

    private val workId: String? = savedStateHandle["workId"]
    private var original: WorkItemEntity? = null

    var isLoading by mutableStateOf(workId != null)
        private set

    var name by mutableStateOf("")
    var type by mutableStateOf(WorkType.INTERNSHIP)
    var organization by mutableStateOf("")
    var description by mutableStateOf("")
    var status by mutableStateOf(WorkStatus.ACTIVE)
    var startDate by mutableStateOf<Long?>(null)
    var endDate by mutableStateOf<Long?>(null)
    var targetOutcome by mutableStateOf("")
    var notes by mutableStateOf("")
    var nameError by mutableStateOf(false)
    var dateError by mutableStateOf(false)
    var showDeleteDialog by mutableStateOf(false)

    val isEditing: Boolean get() = workId != null

    init {
        if (workId != null) {
            viewModelScope.launch {
                repository.getById(workId)?.let { work ->
                    original = work
                    name = work.name
                    type = work.type
                    organization = work.organization
                    description = work.description
                    status = work.status
                    startDate = work.startDate
                    endDate = work.endDate
                    targetOutcome = work.targetOutcome
                    notes = work.notes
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
        val start = startDate
        val end = endDate
        if (start != null && end != null && end < start) {
            dateError = true
            return
        }
        nameError = false
        dateError = false
        val base = original
        val work = if (base != null) {
            base.copy(
                name = name.trim(),
                type = type,
                organization = organization.trim(),
                description = description.trim(),
                status = status,
                startDate = start,
                endDate = end,
                targetOutcome = targetOutcome.trim(),
                notes = notes.trim()
            )
        } else {
            WorkItemEntity(
                name = name.trim(),
                type = type,
                organization = organization.trim(),
                description = description.trim(),
                status = status,
                startDate = start,
                endDate = end,
                targetOutcome = targetOutcome.trim(),
                notes = notes.trim()
            )
        }
        viewModelScope.launch {
            repository.save(work)
            onSaved()
        }
    }

    fun delete(onDeleted: () -> Unit) {
        val id = workId ?: return
        viewModelScope.launch {
            repository.softDelete(id)
            onDeleted()
        }
    }
}
