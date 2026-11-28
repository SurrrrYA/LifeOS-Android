package com.lifeos.app.feature.projects

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifeos.app.data.local.entity.Priority
import com.lifeos.app.data.local.entity.ProjectEntity
import com.lifeos.app.data.local.entity.ProjectStatus
import com.lifeos.app.domain.repository.ProjectRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProjectEditorViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: ProjectRepository
) : ViewModel() {

    private val projectId: String? = savedStateHandle["projectId"]
    private var original: ProjectEntity? = null

    var isLoading by mutableStateOf(projectId != null)
        private set

    var name by mutableStateOf("")
    var description by mutableStateOf("")
    var category by mutableStateOf("Umum")
    var status by mutableStateOf(ProjectStatus.PLANNED)
    var priority by mutableStateOf(Priority.MEDIUM)
    var startDate by mutableStateOf<Long?>(null)
    var targetDate by mutableStateOf<Long?>(null)
    var githubUrl by mutableStateOf("")
    var demoUrl by mutableStateOf("")
    var nameError by mutableStateOf(false)
    var dateError by mutableStateOf(false)
    var showDeleteDialog by mutableStateOf(false)
    var existingCategories by mutableStateOf<List<String>>(emptyList())
        private set

    val isEditing: Boolean get() = projectId != null

    init {
        viewModelScope.launch {
            repository.observeAll().collect { projects ->
                existingCategories = projects
                    .map { it.category.trim() }
                    .filter { it.isNotBlank() }
                    .distinct()
                    .sorted()
            }
        }
        if (projectId != null) {
            viewModelScope.launch {
                repository.getById(projectId)?.let { project ->
                    original = project
                    name = project.name
                    description = project.description
                    category = project.category
                    status = project.status
                    priority = project.priority
                    startDate = project.startDate
                    targetDate = project.targetDate
                    githubUrl = project.githubUrl
                    demoUrl = project.demoUrl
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
        val target = targetDate
        if (start != null && target != null && target < start) {
            dateError = true
            return
        }
        nameError = false
        dateError = false
        val base = original
        val project = if (base != null) {
            base.copy(
                name = name.trim(),
                description = description.trim(),
                category = category.trim().ifBlank { "Umum" },
                status = status,
                priority = priority,
                startDate = start,
                targetDate = target,
                githubUrl = githubUrl.trim(),
                demoUrl = demoUrl.trim()
            )
        } else {
            ProjectEntity(
                name = name.trim(),
                description = description.trim(),
                category = category.trim().ifBlank { "Umum" },
                status = status,
                priority = priority,
                startDate = start,
                targetDate = target,
                githubUrl = githubUrl.trim(),
                demoUrl = demoUrl.trim()
            )
        }
        viewModelScope.launch {
            repository.save(project)
            onSaved()
        }
    }

    fun delete(onDeleted: () -> Unit) {
        val id = projectId ?: return
        viewModelScope.launch {
            repository.softDelete(id)
            onDeleted()
        }
    }
}
