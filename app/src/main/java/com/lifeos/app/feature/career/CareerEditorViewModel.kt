package com.lifeos.app.feature.career

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifeos.app.core.util.label
import com.lifeos.app.core.util.today
import com.lifeos.app.core.util.toMillis
import com.lifeos.app.data.local.entity.ApplicationStatus
import com.lifeos.app.data.local.entity.JobApplicationEntity
import com.lifeos.app.domain.repository.CareerRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CareerEditorViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: CareerRepository
) : ViewModel() {

    private val applicationId: String? = savedStateHandle["applicationId"]
    private var original: JobApplicationEntity? = null

    var isLoading by mutableStateOf(applicationId != null)
        private set

    var company by mutableStateOf("")
    var position by mutableStateOf("")
    var source by mutableStateOf("")
    var appliedDate by mutableStateOf(today().toMillis())
    var status by mutableStateOf(ApplicationStatus.APPLIED)
    var jobUrl by mutableStateOf("")
    var notes by mutableStateOf("")
    var companyError by mutableStateOf(false)
    var positionError by mutableStateOf(false)
    var showDeleteDialog by mutableStateOf(false)

    val isEditing: Boolean get() = applicationId != null

    init {
        if (applicationId != null) {
            viewModelScope.launch {
                repository.getApplication(applicationId)?.let { application ->
                    original = application
                    company = application.company
                    position = application.position
                    source = application.source
                    appliedDate = application.appliedDate
                    status = application.status
                    jobUrl = application.jobUrl
                    notes = application.notes
                }
                isLoading = false
            }
        }
    }

    fun save(onSaved: () -> Unit) {
        var valid = true
        if (company.isBlank()) {
            companyError = true
            valid = false
        }
        if (position.isBlank()) {
            positionError = true
            valid = false
        }
        if (!valid) return
        companyError = false
        positionError = false
        val base = original
        val application = if (base != null) {
            base.copy(
                company = company.trim(),
                position = position.trim(),
                source = source.trim(),
                appliedDate = appliedDate,
                status = status,
                jobUrl = jobUrl.trim(),
                notes = notes.trim()
            )
        } else {
            JobApplicationEntity(
                company = company.trim(),
                position = position.trim(),
                source = source.trim(),
                appliedDate = appliedDate,
                status = status,
                jobUrl = jobUrl.trim(),
                notes = notes.trim()
            )
        }
        viewModelScope.launch {
            repository.saveApplication(application)
            when {
                base == null -> repository.addTimelineEvent(
                    application = application,
                    status = status,
                    note = "Lamaran dicatat",
                    date = appliedDate
                )
                base.status != status -> repository.addTimelineEvent(
                    application = application,
                    status = status,
                    note = "Status diperbarui dari ${base.status.label()}",
                    date = System.currentTimeMillis()
                )
            }
            onSaved()
        }
    }

    fun delete(onDeleted: () -> Unit) {
        val id = applicationId ?: return
        viewModelScope.launch {
            repository.softDeleteApplication(id)
            onDeleted()
        }
    }
}
