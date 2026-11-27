package com.lifeos.app.feature.tasks

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifeos.app.data.local.entity.Priority
import com.lifeos.app.data.local.entity.TaskEntity
import com.lifeos.app.data.local.entity.TaskStatus
import com.lifeos.app.domain.repository.TaskRepository
import com.lifeos.app.domain.usecase.progress.ProgressCalculator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TasksViewModel @Inject constructor(
    private val repository: TaskRepository
) : ViewModel() {

    var tasks by mutableStateOf<List<TaskEntity>>(emptyList())
        private set

    var query by mutableStateOf("")
    var statusFilter by mutableStateOf<TaskStatus?>(null)
    var priorityFilter by mutableStateOf<Priority?>(null)
    var categoryFilter by mutableStateOf<String?>(null)
    var showFilters by mutableStateOf(false)

    val categories: List<String>
        get() = tasks.map { it.category }.filter { it.isNotBlank() }.distinct().sorted()

    val filtered: List<TaskEntity>
        get() {
            val normalized = query.trim().lowercase()
            return tasks
                .filter { task ->
                    (normalized.isEmpty() || task.title.lowercase().contains(normalized) ||
                        task.description.lowercase().contains(normalized)) &&
                        (statusFilter == null || task.status == statusFilter) &&
                        (priorityFilter == null || task.priority == priorityFilter) &&
                        (categoryFilter == null || task.category == categoryFilter)
                }
                .sortedWith(
                    compareBy<TaskEntity> { it.dueDate == null }
                        .thenBy { it.dueDate ?: Long.MAX_VALUE }
                        .thenByDescending { it.createdAt }
                )
        }

    val progress: Float get() = ProgressCalculator.taskProgress(tasks)
    val activeCount: Int get() = ProgressCalculator.activeCount(tasks)
    val completedCount: Int get() = ProgressCalculator.completedCount(tasks)

    init {
        viewModelScope.launch {
            repository.observeAll().collect { tasks = it }
        }
    }

    fun toggleStatus(task: TaskEntity) {
        val completed = task.status == TaskStatus.COMPLETED
        val updated = task.copy(
            status = if (completed) TaskStatus.TODO else TaskStatus.COMPLETED,
            completedAt = if (completed) null else System.currentTimeMillis()
        )
        viewModelScope.launch { repository.save(updated) }
    }

    fun delete(task: TaskEntity) {
        viewModelScope.launch { repository.softDelete(task.id) }
    }
}
