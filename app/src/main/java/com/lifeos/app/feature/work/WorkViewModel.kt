package com.lifeos.app.feature.work

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifeos.app.data.local.entity.MilestoneEntity
import com.lifeos.app.data.local.entity.WorkItemEntity
import com.lifeos.app.data.local.entity.WorkStatus
import com.lifeos.app.domain.repository.WorkRepository
import com.lifeos.app.domain.usecase.progress.ProgressCalculator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WorkViewModel @Inject constructor(
    private val repository: WorkRepository
) : ViewModel() {

    var works by mutableStateOf<List<WorkItemEntity>>(emptyList())
        private set
    var milestonesByWork by mutableStateOf<Map<String, List<MilestoneEntity>>>(emptyMap())
        private set

    var query by mutableStateOf("")
    var statusFilter by mutableStateOf<WorkStatus?>(null)
    var showFilters by mutableStateOf(false)

    val activeCount: Int get() = works.count { it.status == WorkStatus.ACTIVE }

    val filtered: List<WorkItemEntity>
        get() {
            val normalized = query.trim().lowercase()
            return works.filter { work ->
                (normalized.isEmpty() || work.name.lowercase().contains(normalized) ||
                    work.organization.lowercase().contains(normalized)) &&
                    (statusFilter == null || work.status == statusFilter)
            }
        }

    init {
        viewModelScope.launch {
            repository.observeAll().collect { works = it }
        }
        viewModelScope.launch {
            repository.observeAllMilestones().collect { milestones ->
                milestonesByWork = milestones.groupBy { it.workItemId }
            }
        }
    }

    fun progressFor(workId: String): Float =
        ProgressCalculator.milestoneProgress(milestonesByWork[workId].orEmpty())

    fun milestoneSummary(workId: String): Pair<Int, Int> {
        val items = milestonesByWork[workId].orEmpty()
        return items.count { it.isCompleted } to items.size
    }

    fun delete(work: WorkItemEntity) {
        viewModelScope.launch { repository.softDelete(work.id) }
    }
}
