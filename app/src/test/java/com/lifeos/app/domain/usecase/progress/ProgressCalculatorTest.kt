package com.lifeos.app.domain.usecase.progress

import com.lifeos.app.data.local.entity.LearningTrackEntity
import com.lifeos.app.data.local.entity.MilestoneEntity
import com.lifeos.app.data.local.entity.TaskEntity
import com.lifeos.app.data.local.entity.TaskStatus
import org.junit.Assert.assertEquals
import org.junit.Test

class ProgressCalculatorTest {

    @Test
    fun `percent handles zero and clamps values`() {
        assertEquals(0f, ProgressCalculator.percent(0, 0), 0.001f)
        assertEquals(50f, ProgressCalculator.percent(1, 2), 0.001f)
        assertEquals(100f, ProgressCalculator.percent(5, 2), 0.001f)
    }

    @Test
    fun `task progress ignores cancelled tasks`() {
        val tasks = listOf(
            TaskEntity(title = "A", status = TaskStatus.COMPLETED),
            TaskEntity(title = "B", status = TaskStatus.TODO),
            TaskEntity(title = "C", status = TaskStatus.IN_PROGRESS),
            TaskEntity(title = "D", status = TaskStatus.CANCELLED)
        )

        assertEquals(33.333f, ProgressCalculator.taskProgress(tasks), 0.01f)
        assertEquals(1, ProgressCalculator.completedCount(tasks))
        assertEquals(2, ProgressCalculator.activeCount(tasks))
    }

    @Test
    fun `milestone progress counts completed milestones`() {
        val milestones = listOf(
            MilestoneEntity(workItemId = "w", title = "A", isCompleted = true),
            MilestoneEntity(workItemId = "w", title = "B", isCompleted = false),
            MilestoneEntity(workItemId = "w", title = "C", isCompleted = true),
            MilestoneEntity(workItemId = "w", title = "D", isCompleted = false)
        )

        assertEquals(50f, ProgressCalculator.milestoneProgress(milestones), 0.001f)
    }

    @Test
    fun `learning progress uses module totals`() {
        val tracks = listOf(
            LearningTrackEntity(title = "A", totalModules = 10, completedModules = 5),
            LearningTrackEntity(title = "B", totalModules = 10, completedModules = 10)
        )

        assertEquals(75f, ProgressCalculator.learningProgress(tracks), 0.001f)
    }

    @Test
    fun `learning progress clamps completed over total`() {
        val track = LearningTrackEntity(title = "A", totalModules = 4, completedModules = 9)

        assertEquals(100f, ProgressCalculator.learningProgress(listOf(track)), 0.001f)
    }
}
