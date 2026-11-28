package com.lifeos.app.feature.tasks

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifeos.app.data.local.entity.Priority
import com.lifeos.app.data.local.entity.ProjectEntity
import com.lifeos.app.data.local.entity.TaskEntity
import com.lifeos.app.data.local.entity.TaskStatus
import com.lifeos.app.data.local.entity.WorkItemEntity
import com.lifeos.app.domain.repository.ProjectRepository
import com.lifeos.app.domain.repository.TaskRepository
import com.lifeos.app.domain.repository.WorkRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TaskEditorViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val taskRepository: TaskRepository,
    workRepository: WorkRepository,
    projectRepository: ProjectRepository
) : ViewModel() {

    private val taskId: String? = savedStateHandle["taskId"]
    private var original: TaskEntity? = null

    var isLoading by mutableStateOf(taskId != null)
        private set

    var title by mutableStateOf("")
    var description by mutableStateOf("")
    var category by mutableStateOf("Umum")
    var priority by mutableStateOf(Priority.MEDIUM)
    var status by mutableStateOf(TaskStatus.TODO)
    var dueDate by mutableStateOf<Long?>(null)
    var workItemId by mutableStateOf("")
    var projectId by mutableStateOf("")
    var titleError by mutableStateOf(false)
    var showDeleteDialog by mutableStateOf(false)

    var workItems by mutableStateOf<List<WorkItemEntity>>(emptyList())
        private set
    var projects by mutableStateOf<List<ProjectEntity>>(emptyList())
        private set
    var existingCategories by mutableStateOf<List<String>>(emptyList())
        private set

    val isEditing: Boolean get() = taskId != null
    val createdAt: Long? get() = original?.createdAt

    init {
        viewModelScope.launch {
            workRepository.observeAll().collect { workItems = it }
        }
        viewModelScope.launch {
            projectRepository.observeAll().collect { projects = it }
        }
        viewModelScope.launch {
            taskRepository.observeAll().collect { tasks ->
                existingCategories = tasks
                    .map { it.category.trim() }
                    .filter { it.isNotBlank() }
                    .distinct()
                    .sorted()
            }
        }
        if (taskId != null) {
            viewModelScope.launch {
                taskRepository.getById(taskId)?.let { task ->
                    original = task
                    title = task.title
                    description = task.description
                    category = task.category
                    priority = task.priority
                    status = task.status
                    dueDate = task.dueDate
                    workItemId = task.workItemId.orEmpty()
                    projectId = task.projectId.orEmpty()
                }
                isLoading = false
            }
        }
    }

    fun save(onSaved: () -> Unit) {
        if (title.isBlank()) {
            titleError = true
            return
        }
        titleError = false
        val base = original
        val task = if (base != null) {
            base.copy(
                title = title.trim(),
                description = description.trim(),
                category = category.trim().ifBlank { "Umum" },
                priority = priority,
                status = status,
                dueDate = dueDate,
                workItemId = workItemId.ifBlank { null },
                projectId = projectId.ifBlank { null },
                completedAt = if (status == TaskStatus.COMPLETED) {
                    base.completedAt ?: System.currentTimeMillis()
                } else {
                    null
                }
            )
        } else {
            TaskEntity(
                title = title.trim(),
                description = description.trim(),
                category = category.trim().ifBlank { "Umum" },
                priority = priority,
                status = status,
                dueDate = dueDate,
                workItemId = workItemId.ifBlank { null },
                projectId = projectId.ifBlank { null },
                completedAt = if (status == TaskStatus.COMPLETED) System.currentTimeMillis() else null
            )
        }
        viewModelScope.launch {
            taskRepository.save(task)
            onSaved()
        }
    }

    fun delete(onDeleted: () -> Unit) {
        val id = taskId ?: return
        viewModelScope.launch {
            taskRepository.softDelete(id)
            onDeleted()
        }
    }
}
