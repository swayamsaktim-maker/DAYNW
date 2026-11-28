package com.swayam.jarvisassistant.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.swayam.jarvisassistant.data.model.FinalConfirmationResult
import com.swayam.jarvisassistant.data.repository.TaskRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDateTime

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action == Intent.ACTION_BOOT_COMPLETED ||
            action == Intent.ACTION_MY_PACKAGE_REPLACED ||
            action == Intent.ACTION_TIME_CHANGED ||
            action == Intent.ACTION_TIMEZONE_CHANGED
        ) {
            TaskNotificationHelper.createNotificationChannels(context)

            val pendingResult = goAsync()
            val repository = TaskRepository(context.applicationContext)

            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val now = LocalDateTime.now()
                    val tasks = repository.getTasksSync()

                    tasks.forEach { task ->
                        if (!task.isFinalized) {
                            val endDateTime = LocalDateTime.of(task.date, task.endTime)
                            val timeoutDateTime = endDateTime.plusMinutes(10)

                            if (!now.isBefore(timeoutDateTime)) {
                                // Auto-expire past unfinalized tasks to MISSED
                                repository.updateFinalResultAtomic(task.id, FinalConfirmationResult.MISSED)
                            } else {
                                // Reconstruct exact alarms for valid upcoming/active tasks
                                TaskNotificationHelper.scheduleTaskEndAlarms(context, task)
                            }
                        }
                    }
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }
}
