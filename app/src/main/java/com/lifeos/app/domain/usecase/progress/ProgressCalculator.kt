package com.lifeos.app.domain.usecase.progress

import com.lifeos.app.data.local.entity.LearningTrackEntity
import com.lifeos.app.data.local.entity.MilestoneEntity
import com.lifeos.app.data.local.entity.TaskEntity
import com.lifeos.app.data.local.entity.TaskStatus

object ProgressCalculator {

    fun percent(completed: Int, total: Int): Float {
        if (total <= 0) return 0f
        return (completed.toFloat() / total.toFloat() * 100f).coerceIn(0f, 100f)
    }

    fun taskProgress(tasks: List<TaskEntity>): Float {
        val relevant = tasks.filter { it.status != TaskStatus.CANCELLED }
        val completed = relevant.count { it.status == TaskStatus.COMPLETED }
        return percent(completed, relevant.size)
    }

    fun milestoneProgress(milestones: List<MilestoneEntity>): Float {
        val completed = milestones.count { it.isCompleted }
        return percent(completed, milestones.size)
    }

    fun learningProgress(tracks: List<LearningTrackEntity>): Float {
        val total = tracks.sumOf { it.totalModules }
        val completed = tracks.sumOf { it.completedModules.coerceAtMost(it.totalModules) }
        return percent(completed, total)
    }

    fun completedCount(tasks: List<TaskEntity>): Int =
        tasks.count { it.status == TaskStatus.COMPLETED }

    fun activeCount(tasks: List<TaskEntity>): Int =
        tasks.count { it.status == TaskStatus.TODO || it.status == TaskStatus.IN_PROGRESS }
}
