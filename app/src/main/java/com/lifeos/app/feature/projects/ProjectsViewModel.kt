package com.lifeos.app.feature.projects

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifeos.app.data.local.entity.Priority
import com.lifeos.app.data.local.entity.ProjectEntity
import com.lifeos.app.data.local.entity.ProjectStatus
import com.lifeos.app.domain.repository.ProjectRepository
import com.lifeos.app.domain.repository.TaskRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProjectsViewModel @Inject constructor(
    private val repository: ProjectRepository,
    taskRepository: TaskRepository
) : ViewModel() {

    var projects by mutableStateOf<List<ProjectEntity>>(emptyList())
        private set
    var taskCounts by mutableStateOf<Map<String, Int>>(emptyMap())
        private set

    var query by mutableStateOf("")
    var statusFilter by mutableStateOf<ProjectStatus?>(null)
    var categoryFilter by mutableStateOf<String?>(null)
    var showFilters by mutableStateOf(false)

    val categories: List<String>
        get() = projects.map { it.category }.filter { it.isNotBlank() }.distinct().sorted()

    val filtered: List<ProjectEntity>
        get() {
            val normalized = query.trim().lowercase()
            return projects.filter { project ->
                (normalized.isEmpty() || project.name.lowercase().contains(normalized) ||
                    project.description.lowercase().contains(normalized)) &&
                    (statusFilter == null || project.status == statusFilter) &&
                    (categoryFilter == null || project.category == categoryFilter)
            }
        }

    init {
        viewModelScope.launch {
            repository.observeAll().collect { projects = it }
        }
        viewModelScope.launch {
            taskRepository.observeAll().collect { tasks ->
                taskCounts = tasks
                    .mapNotNull { it.projectId }
                    .groupingBy { it }
                    .eachCount()
            }
        }
    }

    fun delete(project: ProjectEntity) {
        viewModelScope.launch { repository.softDelete(project.id) }
    }
}
