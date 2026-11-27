package com.lifeos.app.feature.learning

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifeos.app.data.local.entity.LearningTrackEntity
import com.lifeos.app.domain.repository.LearningRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LearningEditorViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: LearningRepository
) : ViewModel() {

    private val trackId: String? = savedStateHandle["trackId"]
    private var original: LearningTrackEntity? = null

    var isLoading by mutableStateOf(trackId != null)
        private set

    var title by mutableStateOf("")
    var topic by mutableStateOf("")
    var totalModulesText by mutableStateOf("0")
    var completedModulesText by mutableStateOf("0")
    var notes by mutableStateOf("")
    var titleError by mutableStateOf(false)
    var moduleError by mutableStateOf(false)
    var showDeleteDialog by mutableStateOf(false)

    val isEditing: Boolean get() = trackId != null

    init {
        if (trackId != null) {
            viewModelScope.launch {
                repository.getById(trackId)?.let { track ->
                    original = track
                    title = track.title
                    topic = track.topic
                    totalModulesText = track.totalModules.toString()
                    completedModulesText = track.completedModules.toString()
                    notes = track.notes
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
        val total = totalModulesText.toIntOrNull() ?: 0
        val completed = completedModulesText.toIntOrNull() ?: 0
        if (total < 0 || completed < 0 || completed > total) {
            moduleError = true
            return
        }
        titleError = false
        moduleError = false
        val base = original
        val track = if (base != null) {
            base.copy(
                title = title.trim(),
                topic = topic.trim(),
                totalModules = total,
                completedModules = completed,
                notes = notes.trim()
            )
        } else {
            LearningTrackEntity(
                title = title.trim(),
                topic = topic.trim(),
                totalModules = total,
                completedModules = completed,
                notes = notes.trim()
            )
        }
        viewModelScope.launch {
            repository.save(track)
            onSaved()
        }
    }

    fun delete(onDeleted: () -> Unit) {
        val id = trackId ?: return
        viewModelScope.launch {
            repository.softDelete(id)
            onDeleted()
        }
    }
}
