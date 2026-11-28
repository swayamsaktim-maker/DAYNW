package com.swayam.jarvisassistant.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.widget.Toast
import com.swayam.jarvisassistant.data.model.FinalConfirmationResult
import com.swayam.jarvisassistant.data.repository.TaskRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class TaskNotificationActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        val taskId = intent.getStringExtra(TaskNotificationHelper.EXTRA_TASK_ID) ?: return
        val taskTitle = intent.getStringExtra(TaskNotificationHelper.EXTRA_TASK_TITLE) ?: "Task"

        // Bounded Async Execution via goAsync()
        val pendingResult = goAsync()
        val repository = TaskRepository(context.applicationContext)

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val finalResult = when (action) {
                    TaskNotificationHelper.ACTION_YES -> FinalConfirmationResult.COMPLETED
                    TaskNotificationHelper.ACTION_NO, TaskNotificationHelper.ACTION_TIMEOUT -> FinalConfirmationResult.MISSED
                    else -> null
                }

                if (finalResult != null) {
                    val isUpdated = repository.updateFinalResultAtomic(taskId, finalResult)
                    if (isUpdated) {
                        // Broadcast update event to active UI if running
                        val updateIntent = Intent(ACTION_TASK_RESULT_UPDATED).apply {
                            putExtra(TaskNotificationHelper.EXTRA_TASK_ID, taskId)
                            putExtra(EXTRA_ACTION_TYPE, action)
                        }
                        context.sendBroadcast(updateIntent)

                        if (action == TaskNotificationHelper.ACTION_YES) {
                            CoroutineScope(Dispatchers.Main).launch {
                                Toast.makeText(context, "Task completed: $taskTitle (+50 PTS)", Toast.LENGTH_SHORT).show()
                            }
                        } else if (action == TaskNotificationHelper.ACTION_NO) {
                            CoroutineScope(Dispatchers.Main).launch {
                                Toast.makeText(context, "Task marked missed: $taskTitle", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val ACTION_TASK_RESULT_UPDATED = "com.swayam.jarvisassistant.ACTION_TASK_RESULT_UPDATED"
        const val EXTRA_ACTION_TYPE = "extra_action_type"
    }
}
