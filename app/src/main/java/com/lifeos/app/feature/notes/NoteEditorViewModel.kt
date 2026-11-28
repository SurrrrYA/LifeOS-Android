package com.lifeos.app.feature.notes

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifeos.app.data.local.entity.NoteEntity
import com.lifeos.app.domain.repository.NoteRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class NoteSaveState { IDLE, SAVING, SAVED }

@HiltViewModel
class NoteEditorViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: NoteRepository
) : ViewModel() {

    private val noteId: String? = savedStateHandle["noteId"]
    private var original: NoteEntity? = null
    private var autosaveJob: Job? = null

    var isLoading by mutableStateOf(noteId != null)
        private set
    var persistedId by mutableStateOf(noteId)
        private set

    var title by mutableStateOf("")
    var content by mutableStateOf("")
    var category by mutableStateOf("Umum")
    var tagsText by mutableStateOf("")
    var isPinned by mutableStateOf(false)
    var isFavorite by mutableStateOf(false)
    var isArchived by mutableStateOf(false)
    var saveState by mutableStateOf(NoteSaveState.IDLE)
        private set
    var lastSavedAt by mutableStateOf<Long?>(null)
        private set
    var showDeleteDialog by mutableStateOf(false)
    var existingCategories by mutableStateOf<List<String>>(emptyList())
        private set

    val isEditing: Boolean get() = noteId != null

    init {
        viewModelScope.launch {
            repository.observeAll().collect { notes ->
                existingCategories = notes
                    .map { it.category.trim() }
                    .filter { it.isNotBlank() }
                    .distinct()
                    .sorted()
            }
        }
        if (noteId != null) {
            viewModelScope.launch {
                repository.getById(noteId)?.let { note ->
                    original = note
                    title = note.title
                    content = note.content
                    category = note.category
                    tagsText = note.tags.joinToString(", ")
                    isPinned = note.isPinned
                    isFavorite = note.isFavorite
                    isArchived = note.isArchived
                    lastSavedAt = note.updatedAt
                }
                isLoading = false
            }
        }
    }

    fun updateTitle(value: String) {
        title = value
        scheduleAutosave()
    }

    fun updateContent(value: String) {
        content = value
        scheduleAutosave()
    }

    fun updateCategory(value: String) {
        category = value
        scheduleAutosave()
    }

    fun updateTags(value: String) {
        tagsText = value
        scheduleAutosave()
    }

    fun updatePinned(value: Boolean) {
        isPinned = value
        scheduleAutosave()
    }

    fun updateFavorite(value: Boolean) {
        isFavorite = value
        scheduleAutosave()
    }

    fun updateArchived(value: Boolean) {
        isArchived = value
        scheduleAutosave()
    }

    private fun scheduleAutosave() {
        autosaveJob?.cancel()
        saveState = NoteSaveState.SAVING
        autosaveJob = viewModelScope.launch {
            delay(800)
            persist()
        }
    }

    private suspend fun persist() {
        val hasContent = title.isNotBlank() || content.isNotBlank()
        if (original == null && !hasContent) {
            saveState = NoteSaveState.IDLE
            return
        }
        saveState = NoteSaveState.SAVING
        val base = original ?: NoteEntity(title = title.ifBlank { "Tanpa judul" })
        val updated = base.copy(
            title = title.trim().ifBlank { "Tanpa judul" },
            content = content,
            category = category.trim().ifBlank { "Umum" },
            tags = parseTags(tagsText),
            isPinned = isPinned,
            isFavorite = isFavorite,
            isArchived = isArchived
        )
        repository.save(updated)
        original = repository.getById(updated.id) ?: updated
        persistedId = updated.id
        saveState = NoteSaveState.SAVED
        lastSavedAt = System.currentTimeMillis()
    }

    fun saveAndClose(onClosed: () -> Unit) {
        autosaveJob?.cancel()
        viewModelScope.launch {
            persist()
            onClosed()
        }
    }

    fun delete(onDeleted: () -> Unit) {
        val id = persistedId ?: return
        autosaveJob?.cancel()
        viewModelScope.launch {
            repository.softDelete(id)
            onDeleted()
        }
    }

    private fun parseTags(raw: String): List<String> = raw
        .split(",")
        .map { it.trim().removePrefix("#").trim() }
        .filter { it.isNotBlank() }
        .distinct()
}
