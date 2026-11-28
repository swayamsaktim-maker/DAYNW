package com.swayam.jarvisassistant.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import com.swayam.jarvisassistant.data.repository.TaskRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDateTime

class TaskPreReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val taskId = intent.getStringExtra(TaskNotificationHelper.EXTRA_TASK_ID) ?: return
        val action = intent.action ?: TaskNotificationHelper.ACTION_PRE_REMINDER

        val pendingResult = goAsync()
        val repository = TaskRepository(context.applicationContext)

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val task = repository.getTaskById(taskId)
                if (task != null && !task.isAutomation && !task.isFinalized) {
                    val now = LocalDateTime.now()
                    val startDateTime = LocalDateTime.of(task.date, task.startTime)

                    // Never deliver stale announcements for tasks that started > 1 minute ago
                    if (now.isAfter(startDateTime.plusMinutes(1))) {
                        return@launch
                    }

                    val isStartAlert = (action == TaskNotificationHelper.ACTION_START_ALERT)
                    val isNewlyAnnounced = if (isStartAlert) {
                        repository.markStartAlertAnnouncedAtomic(taskId)
                    } else {
                        repository.markPreReminderAnnouncedAtomic(taskId)
                    }

                    if (isNewlyAnnounced) {
                        // Visual Full-Screen Alarm Notification
                        TaskNotificationHelper.showPreTaskReminderNotification(
                            context,
                            task.id,
                            task.title,
                            task.startTimeString,
                            isStartNow = isStartAlert
                        )

                        // Voice Announcement Text Script
                        val speechText = if (isStartAlert) {
                            "Your task ${task.title} starts now. It's time to begin. Stay focused!"
                        } else {
                            "Hello! Your upcoming task is ${task.title}. It starts in 10 minutes, at ${task.startTimeString}. Please get ready. Stay focused!"
                        }

                        val ttsIntent = Intent(context, JarvisTtsService::class.java).apply {
                            putExtra(JarvisTtsService.EXTRA_SPEECH_TEXT, speechText)
                        }
                        try {
                            ContextCompat.startForegroundService(context, ttsIntent)
                        } catch (_: Exception) {
                        }
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
