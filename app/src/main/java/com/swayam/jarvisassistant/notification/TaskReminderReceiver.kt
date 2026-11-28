package com.swayam.jarvisassistant.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import com.swayam.jarvisassistant.data.repository.TaskRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class TaskReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val taskId = intent.getStringExtra(TaskNotificationHelper.EXTRA_TASK_ID) ?: return

        val pendingResult = goAsync()
        val repository = TaskRepository(context.applicationContext)

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val task = repository.getTaskById(taskId)
                if (task != null && !task.isAutomation && !task.isFinalized) {
                    val isNewlyAnnounced = repository.markEndAlertAnnouncedAtomic(taskId)
                    if (isNewlyAnnounced) {
                        // Visual Task Completion Confirmation Alarm
                        TaskNotificationHelper.showConfirmationNotification(context, task.id, task.title)

                        // Voice Announcement Text Script for End Confirmation
                        val speechText = "Your task ${task.title} has reached its scheduled end time. Did you complete it?"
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
