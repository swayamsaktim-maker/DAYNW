package com.swayam.jarvisassistant.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.swayam.jarvisassistant.data.model.AutomationStatus
import com.swayam.jarvisassistant.data.model.FinalConfirmationResult
import com.swayam.jarvisassistant.data.model.Task
import com.swayam.jarvisassistant.data.model.TaskCategory
import java.time.LocalDate
import java.time.LocalTime

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey val id: String,
    val title: String,
    val subtitle: String,
    val dateStr: String,
    val startTimeStr: String,
    val endTimeStr: String,
    val categoryName: String,
    val isSelfTicked: Boolean,
    val finalResultStr: String,
    val points: Int,
    val isAutomation: Boolean = false,
    val automationStatusStr: String = "SCHEDULED",
    val preReminderAnnounced: Boolean = false,
    val startAlertAnnounced: Boolean = false,
    val endAlertAnnounced: Boolean = false
) {
    fun toDomainModel(): Task {
        return Task(
            id = id,
            title = title,
            subtitle = subtitle,
            date = LocalDate.parse(dateStr),
            startTime = LocalTime.parse(startTimeStr),
            endTime = LocalTime.parse(endTimeStr),
            category = try { TaskCategory.valueOf(categoryName) } catch (_: Exception) { TaskCategory.GENERAL },
            isSelfTicked = isSelfTicked,
            finalResult = try { FinalConfirmationResult.valueOf(finalResultStr) } catch (_: Exception) { FinalConfirmationResult.PENDING },
            points = points,
            isAutomation = isAutomation,
            automationStatus = try { AutomationStatus.valueOf(automationStatusStr) } catch (_: Exception) { AutomationStatus.SCHEDULED },
            preReminderAnnounced = preReminderAnnounced,
            startAlertAnnounced = startAlertAnnounced,
            endAlertAnnounced = endAlertAnnounced
        )
    }

    companion object {
        fun fromDomainModel(task: Task): TaskEntity {
            return TaskEntity(
                id = task.id,
                title = task.title,
                subtitle = task.subtitle,
                dateStr = task.date.toString(),
                startTimeStr = task.startTime.toString(),
                endTimeStr = task.endTime.toString(),
                categoryName = task.category.name,
                isSelfTicked = task.isSelfTicked,
                finalResultStr = task.finalResult.name,
                points = task.points,
                isAutomation = task.isAutomation,
                automationStatusStr = task.automationStatus.name,
                preReminderAnnounced = task.preReminderAnnounced,
                startAlertAnnounced = task.startAlertAnnounced,
                endAlertAnnounced = task.endAlertAnnounced
            )
        }
    }
}
