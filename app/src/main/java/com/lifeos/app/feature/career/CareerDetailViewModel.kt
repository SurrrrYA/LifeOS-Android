package com.lifeos.app.feature.career

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifeos.app.data.local.entity.ApplicationEventEntity
import com.lifeos.app.data.local.entity.ApplicationStatus
import com.lifeos.app.data.local.entity.JobApplicationEntity
import com.lifeos.app.domain.repository.CareerRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CareerDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: CareerRepository
) : ViewModel() {

    val applicationId: String = savedStateHandle.get<String>("applicationId").orEmpty()

    var application by mutableStateOf<JobApplicationEntity?>(null)
        private set
    var timeline by mutableStateOf<List<ApplicationEventEntity>>(emptyList())
        private set
    var isLoading by mutableStateOf(true)
        private set
    var showUpdateDialog by mutableStateOf(false)
    var showDeleteDialog by mutableStateOf(false)

    init {
        viewModelScope.launch {
            repository.observeApplications().collect { applications ->
                application = applications.firstOrNull { it.id == applicationId }
                isLoading = false
            }
        }
        viewModelScope.launch {
            repository.observeTimeline(applicationId).collect { timeline = it }
        }
    }

    fun updateStatus(status: ApplicationStatus, note: String, date: Long) {
        val current = application ?: return
        viewModelScope.launch {
            repository.addTimelineEvent(
                application = current,
                status = status,
                note = note,
                date = date
            )
        }
    }

    fun delete(onDeleted: () -> Unit) {
        viewModelScope.launch {
            repository.softDeleteApplication(applicationId)
            onDeleted()
        }
    }
}
