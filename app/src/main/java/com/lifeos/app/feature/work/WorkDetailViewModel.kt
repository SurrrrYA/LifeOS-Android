package com.lifeos.app.feature.work

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifeos.app.data.local.entity.MilestoneEntity
import com.lifeos.app.data.local.entity.TaskEntity
import com.lifeos.app.data.local.entity.WorkItemEntity
import com.lifeos.app.domain.repository.TaskRepository
import com.lifeos.app.domain.repository.WorkRepository
import com.lifeos.app.domain.usecase.progress.ProgressCalculator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WorkDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val workRepository: WorkRepository,
    taskRepository: TaskRepository
) : ViewModel() {

    val workId: String = savedStateHandle.get<String>("workId").orEmpty()

    var work by mutableStateOf<WorkItemEntity?>(null)
        private set
    var milestones by mutableStateOf<List<MilestoneEntity>>(emptyList())
        private set
    var tasks by mutableStateOf<List<TaskEntity>>(emptyList())
        private set
    var isLoading by mutableStateOf(true)
        private set
    var showDeleteWorkDialog by mutableStateOf(false)

    val progress: Float get() = ProgressCalculator.milestoneProgress(milestones)
    val completedMilestones: Int get() = milestones.count { it.isCompleted }

    init {
        viewModelScope.launch {
            workRepository.observeAll().collect { items ->
                work = items.firstOrNull { it.id == workId }
                isLoading = false
            }
        }
        viewModelScope.launch {
            workRepository.observeMilestones(workId).collect { milestones = it }
        }
        viewModelScope.launch {
            taskRepository.observeAll().collect { allTasks ->
                tasks = allTasks.filter { it.workItemId == workId }
            }
        }
    }

    fun saveMilestone(
        milestoneId: String?,
        title: String,
        description: String,
        dueDate: Long?
    ) {
        if (title.isBlank()) return
        viewModelScope.launch {
            val existing = milestones.firstOrNull { it.id == milestoneId }
            val milestone = existing?.copy(
                title = title.trim(),
                description = description.trim(),
                dueDate = dueDate
            ) ?: MilestoneEntity(
                workItemId = workId,
                title = title.trim(),
                description = description.trim(),
                dueDate = dueDate
            )
            workRepository.saveMilestone(milestone)
        }
    }

    fun toggleMilestone(milestone: MilestoneEntity) {
        viewModelScope.launch {
            val completed = !milestone.isCompleted
            workRepository.saveMilestone(
                milestone.copy(
                    isCompleted = completed,
                    completedAt = if (completed) System.currentTimeMillis() else null
                )
            )
        }
    }

    fun deleteMilestone(milestone: MilestoneEntity) {
        viewModelScope.launch { workRepository.softDeleteMilestone(milestone.id) }
    }

    fun deleteWork(onDeleted: () -> Unit) {
        viewModelScope.launch {
            workRepository.softDelete(workId)
            onDeleted()
        }
    }
}
