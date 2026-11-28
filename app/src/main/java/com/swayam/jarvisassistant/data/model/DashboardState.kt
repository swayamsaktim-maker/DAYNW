package com.swayam.jarvisassistant.data.model

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

data class DashboardState(
    val userName: String = "Nanu",
    val statusText: String = "DAYNW Online",
    val isOnline: Boolean = true,
    val tasks: List<Task> = initialTasks(),
    val selectedDate: LocalDate = LocalDate.now(),
    val lastEvaluatedAt: LocalDateTime = LocalDateTime.now()
) {
    val selectedDateTasks: List<Task>
        get() = tasks.filter { it.date == selectedDate }.sortedBy { it.startTime }

    val totalTasks: Int get() = selectedDateTasks.size

    fun getCompletedCount(now: LocalDateTime = lastEvaluatedAt): Int =
        selectedDateTasks.count { it.getStatus(now) == TaskStatus.COMPLETED }

    fun getPendingCount(now: LocalDateTime = lastEvaluatedAt): Int =
        selectedDateTasks.count {
            val s = it.getStatus(now)
            s == TaskStatus.UPCOMING || s == TaskStatus.IN_PROGRESS || s == TaskStatus.AWAITING_CONFIRMATION
        }

    fun getMissedCount(now: LocalDateTime = lastEvaluatedAt): Int =
        selectedDateTasks.count { it.getStatus(now) == TaskStatus.MISSED }

    val completedTasksCount: Int get() = getCompletedCount()
    val pendingTasksCount: Int get() = getPendingCount()
    val missedTasksCount: Int get() = getMissedCount()

    val totalPoints: Int get() {
        return tasks.filter { it.finalResult == FinalConfirmationResult.COMPLETED }.sumOf { it.points }
    }

    val completionPercentage: Float get() {
        if (totalTasks == 0) return 0f
        return (completedTasksCount.toFloat() / totalTasks.toFloat())
    }

    /**
     * Priority-based next task selection based on current date/time:
     * 1. Priority 1: Currently IN_PROGRESS task
     * 2. Priority 2: AWAITING_CONFIRMATION task (confirmation window active)
     * 3. Priority 3: Earliest UPCOMING task
     * 4. Otherwise: null (renders completed / empty state)
     */
    fun getNextTask(now: LocalDateTime = LocalDateTime.now()): Task? {
        val dateTasks = selectedDateTasks

        val inProgressTask = dateTasks.firstOrNull { task ->
            task.getStatus(now) == TaskStatus.IN_PROGRESS
        }
        if (inProgressTask != null) return inProgressTask

        val awaitingTask = dateTasks.firstOrNull { task ->
            task.getStatus(now) == TaskStatus.AWAITING_CONFIRMATION
        }
        if (awaitingTask != null) return awaitingTask

        return dateTasks.firstOrNull { task ->
            task.getStatus(now) == TaskStatus.UPCOMING
        }
    }

    val nextTask: Task? get() = getNextTask(lastEvaluatedAt)

    companion object {
        /**
         * Overlap Validation Algorithm:
         * Checks if [newTask] overlaps with any task in [existingTasks] on the same date.
         * Excludes the task's own ID when editing.
         * Returns the conflicting task if found, or null if valid.
         */
        fun findScheduleConflict(
            newTask: Task,
            existingTasks: List<Task>
        ): Task? {
            val newStart = LocalDateTime.of(newTask.date, newTask.startTime)
            val newEnd = LocalDateTime.of(newTask.date, newTask.endTime)

            return existingTasks.firstOrNull { existing ->
                if (existing.id == newTask.id) return@firstOrNull false
                if (existing.date != newTask.date) return@firstOrNull false

                val existingStart = LocalDateTime.of(existing.date, existing.startTime)
                val existingEnd = LocalDateTime.of(existing.date, existing.endTime)

                // Overlap condition: max(StartA, StartB) < min(EndA, EndB)
                val maxStart = if (newStart.isAfter(existingStart)) newStart else existingStart
                val minEnd = if (newEnd.isBefore(existingEnd)) newEnd else existingEnd

                maxStart.isBefore(minEnd)
            }
        }

        fun initialTasks(): List<Task> {
            val today = LocalDate.now()
            return listOf(
                Task(
                    id = "task_1",
                    title = "Morning Workout",
                    subtitle = "Fitness & Energy",
                    date = today,
                    startTime = LocalTime.of(6, 0),
                    endTime = LocalTime.of(7, 0),
                    category = TaskCategory.FITNESS,
                    points = 50
                ),
                Task(
                    id = "task_2",
                    title = "Study C++",
                    subtitle = "3 hours focus session",
                    date = today,
                    startTime = LocalTime.of(8, 0),
                    endTime = LocalTime.of(11, 0),
                    category = TaskCategory.STUDY,
                    points = 100
                ),
                Task(
                    id = "task_3",
                    title = "Online Class",
                    subtitle = "Live lecture & notes",
                    date = today,
                    startTime = LocalTime.of(12, 0),
                    endTime = LocalTime.of(13, 30),
                    category = TaskCategory.CLASS,
                    points = 50
                ),
                Task(
                    id = "task_4",
                    title = "Send message to Puchu",
                    subtitle = "Check-in message",
                    date = today,
                    startTime = LocalTime.of(16, 0),
                    endTime = LocalTime.of(16, 30),
                    category = TaskCategory.COMMUNICATION,
                    points = 30
                ),
                Task(
                    id = "task_5",
                    title = "Revision",
                    subtitle = "1 hour quick review",
                    date = today,
                    startTime = LocalTime.of(18, 0),
                    endTime = LocalTime.of(19, 0),
                    category = TaskCategory.STUDY,
                    points = 50
                ),
                Task(
                    id = "task_6",
                    title = "Go to Bed",
                    subtitle = "Rest & recover",
                    date = today,
                    startTime = LocalTime.of(22, 30),
                    endTime = LocalTime.of(23, 30),
                    category = TaskCategory.HEALTH,
                    points = 30
                )
            )
        }
    }
}
