package com.lifeos.app.feature.notes

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifeos.app.data.local.entity.NoteEntity
import com.lifeos.app.domain.repository.NoteRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NotesViewModel @Inject constructor(
    private val repository: NoteRepository
) : ViewModel() {

    var notes by mutableStateOf<List<NoteEntity>>(emptyList())
        private set

    var query by mutableStateOf("")
    var categoryFilter by mutableStateOf<String?>(null)
    var showArchived by mutableStateOf(false)

    val categories: List<String>
        get() = notes.map { it.category }.filter { it.isNotBlank() }.distinct().sorted()

    val archivedCount: Int get() = notes.count { it.isArchived }
    val favoriteCount: Int get() = notes.count { it.isFavorite }

    val filtered: List<NoteEntity>
        get() {
            val normalized = query.trim().lowercase()
            return notes.filter { note ->
                note.isArchived == showArchived &&
                    (categoryFilter == null || note.category == categoryFilter) &&
                    (
                        normalized.isEmpty() ||
                            note.title.lowercase().contains(normalized) ||
                            note.content.lowercase().contains(normalized) ||
                            note.tags.any { it.lowercase().contains(normalized) }
                        )
            }
        }

    init {
        viewModelScope.launch {
            repository.observeAll().collect { notes = it }
        }
    }

    fun togglePin(note: NoteEntity) {
        viewModelScope.launch { repository.save(note.copy(isPinned = !note.isPinned)) }
    }

    fun toggleFavorite(note: NoteEntity) {
        viewModelScope.launch { repository.save(note.copy(isFavorite = !note.isFavorite)) }
    }

    fun toggleArchive(note: NoteEntity) {
        viewModelScope.launch { repository.save(note.copy(isArchived = !note.isArchived)) }
    }

    fun delete(note: NoteEntity) {
        viewModelScope.launch { repository.softDelete(note.id) }
    }
}
