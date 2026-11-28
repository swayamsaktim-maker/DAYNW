package com.swayam.jarvisassistant.data.repository

import android.content.Context
import com.swayam.jarvisassistant.data.db.JarvisDatabase
import com.swayam.jarvisassistant.data.db.TaskDao
import com.swayam.jarvisassistant.data.db.TaskEntity
import com.swayam.jarvisassistant.data.model.FinalConfirmationResult
import com.swayam.jarvisassistant.data.model.Task
import com.swayam.jarvisassistant.data.model.TaskStatus
import com.swayam.jarvisassistant.notification.TaskNotificationHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.time.LocalDateTime

class TaskRepository(
    private val context: Context,
    private val taskDao: TaskDao = JarvisDatabase.getInstance(context).taskDao()
) {
    val tasksFlow: Flow<List<Task>> = taskDao.getAllTasksFlow().map { entities ->
        entities.map { it.toDomainModel() }
    }

    suspend fun getTasksSync(): List<Task> = withContext(Dispatchers.IO) {
        taskDao.getAllTasksSync().map { it.toDomainModel() }
    }

    suspend fun getUnfinalizedTasksSync(): List<Task> = withContext(Dispatchers.IO) {
        taskDao.getUnfinalizedTasksSync().map { it.toDomainModel() }
    }

    suspend fun getTaskById(id: String): Task? = withContext(Dispatchers.IO) {
        taskDao.getTaskById(id)?.toDomainModel()
    }

    suspend fun saveTask(task: Task) = withContext(Dispatchers.IO) {
        val entity = TaskEntity.fromDomainModel(task)
        taskDao.insertOrUpdateTask(entity)
        TaskNotificationHelper.scheduleTaskEndAlarms(context, task)
    }

    suspend fun deleteTask(task: Task) = withContext(Dispatchers.IO) {
        TaskNotificationHelper.cancelNotification(context, task.id)
        taskDao.deleteTaskById(task.id)
    }

    suspend fun updateSelfTick(taskId: String, isSelfTicked: Boolean) = withContext(Dispatchers.IO) {
        val task = taskDao.getTaskById(taskId)?.toDomainModel() ?: return@withContext
        val now = LocalDateTime.now()
        if (task.getStatus(now) == TaskStatus.IN_PROGRESS && !task.isFinalized) {
            taskDao.updateSelfTickAtomic(taskId, isSelfTicked)
        }
    }

    suspend fun markPreReminderAnnouncedAtomic(taskId: String): Boolean = withContext(Dispatchers.IO) {
        taskDao.markPreReminderAnnouncedAtomic(taskId) > 0
    }

    suspend fun markStartAlertAnnouncedAtomic(taskId: String): Boolean = withContext(Dispatchers.IO) {
        taskDao.markStartAlertAnnouncedAtomic(taskId) > 0
    }

    suspend fun markEndAlertAnnouncedAtomic(taskId: String): Boolean = withContext(Dispatchers.IO) {
        taskDao.markEndAlertAnnouncedAtomic(taskId) > 0
    }

    suspend fun updateFinalResultAtomic(
        taskId: String,
        result: FinalConfirmationResult,
        isForceTimeout: Boolean = false
    ): Boolean = withContext(Dispatchers.IO) {
        val task = taskDao.getTaskById(taskId)?.toDomainModel() ?: return@withContext false
        val now = LocalDateTime.now()
        val status = task.getStatus(now)

        // Strict Lifecycle Validation Guard:
        // Reject premature YES completion for UPCOMING or IN_PROGRESS tasks!
        if (result == FinalConfirmationResult.COMPLETED && status != TaskStatus.AWAITING_CONFIRMATION) {
            return@withContext false
        }

        val updatedRows = taskDao.updateFinalResultAtomic(taskId, result.name)
        if (updatedRows > 0) {
            TaskNotificationHelper.cancelNotification(context, taskId)
            true
        } else {
            false
        }
    }
}
