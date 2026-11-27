package com.lifeos.app.feature.learning

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lifeos.app.data.local.entity.LearningTrackEntity
import com.lifeos.app.domain.repository.LearningRepository
import com.lifeos.app.domain.usecase.progress.ProgressCalculator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LearningViewModel @Inject constructor(
    private val repository: LearningRepository
) : ViewModel() {

    var tracks by mutableStateOf<List<LearningTrackEntity>>(emptyList())
        private set
    var query by mutableStateOf("")

    val filtered: List<LearningTrackEntity>
        get() {
            val normalized = query.trim().lowercase()
            return tracks.filter {
                normalized.isEmpty() || it.title.lowercase().contains(normalized) ||
                    it.topic.lowercase().contains(normalized)
            }
        }

    val overallProgress: Float get() = ProgressCalculator.learningProgress(tracks)
    val totalModules: Int get() = tracks.sumOf { it.totalModules }
    val completedModules: Int get() = tracks.sumOf { it.completedModules.coerceAtMost(it.totalModules) }

    init {
        viewModelScope.launch {
            repository.observeAll().collect { tracks = it }
        }
    }

    fun progressFor(track: LearningTrackEntity): Float =
        ProgressCalculator.percent(track.completedModules.coerceAtMost(track.totalModules), track.totalModules)

    fun addModule(track: LearningTrackEntity) {
        if (track.completedModules >= track.totalModules) return
        viewModelScope.launch {
            repository.save(track.copy(completedModules = track.completedModules + 1))
        }
    }

    fun delete(track: LearningTrackEntity) {
        viewModelScope.launch { repository.softDelete(track.id) }
    }
}
