package com.lifeos.app.feature.career

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifeos.app.core.util.isActiveProcess
import com.lifeos.app.data.local.entity.ApplicationStatus
import com.lifeos.app.data.local.entity.JobApplicationEntity
import com.lifeos.app.domain.repository.CareerRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CareerViewModel @Inject constructor(
    private val repository: CareerRepository
) : ViewModel() {

    var applications by mutableStateOf<List<JobApplicationEntity>>(emptyList())
        private set

    var query by mutableStateOf("")
    var statusFilter by mutableStateOf<ApplicationStatus?>(null)
    var showFilters by mutableStateOf(false)

    val activeCount: Int get() = applications.count { it.status.isActiveProcess() }
    val interviewCount: Int get() = applications.count {
        it.status == ApplicationStatus.INTERVIEW || it.status == ApplicationStatus.TECHNICAL_TEST
    }
    val acceptedCount: Int get() = applications.count { it.status == ApplicationStatus.ACCEPTED }

    val filtered: List<JobApplicationEntity>
        get() {
            val normalized = query.trim().lowercase()
            return applications.filter { application ->
                (normalized.isEmpty() || application.company.lowercase().contains(normalized) ||
                    application.position.lowercase().contains(normalized)) &&
                    (statusFilter == null || application.status == statusFilter)
            }
        }

    init {
        viewModelScope.launch {
            repository.observeApplications().collect { applications = it }
        }
    }

    fun delete(application: JobApplicationEntity) {
        viewModelScope.launch { repository.softDeleteApplication(application.id) }
    }
}
