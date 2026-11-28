package com.swayam.jarvisassistant.notification

import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.swayam.jarvisassistant.MainActivity
import com.swayam.jarvisassistant.data.model.Task
import com.swayam.jarvisassistant.ui.alarm.TaskAlarmActivity
import com.swayam.jarvisassistant.ui.alarm.TaskAlarmMode
import java.time.LocalDateTime
import java.time.ZoneId

object TaskNotificationHelper {
    const val CHANNEL_CONFIRMATION_ID = "jarvis_task_confirmation"
    const val CHANNEL_REMINDER_ID = "jarvis_task_pre_reminder"

    const val ACTION_YES = "com.swayam.jarvisassistant.ACTION_YES"
    const val ACTION_NO = "com.swayam.jarvisassistant.ACTION_NO"
    const val ACTION_TIMEOUT = "com.swayam.jarvisassistant.ACTION_TIMEOUT"
    const val ACTION_PRE_REMINDER = "com.swayam.jarvisassistant.ACTION_PRE_REMINDER"
    const val ACTION_START_ALERT = "com.swayam.jarvisassistant.ACTION_START_ALERT"

    const val EXTRA_TASK_ID = "extra_task_id"
    const val EXTRA_TASK_TITLE = "extra_task_title"

    fun createNotificationChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            val confirmationChannel = NotificationChannel(
                CHANNEL_CONFIRMATION_ID,
                "Task Completion Confirmations",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Full-screen alarms and notifications asking if tasks were completed"
                enableVibration(true)
                setShowBadge(true)
            }
            manager.createNotificationChannel(confirmationChannel)

            val reminderChannel = NotificationChannel(
                CHANNEL_REMINDER_ID,
                "Upcoming Task Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Reminders and start alerts before/at task start time"
                enableVibration(true)
                setShowBadge(true)
            }
            manager.createNotificationChannel(reminderChannel)
        }
    }

    @SuppressLint("MissingPermission")
    fun showPreTaskReminderNotification(
        context: Context,
        taskId: String,
        taskTitle: String,
        startTimeString: String,
        isStartNow: Boolean = false
    ) {
        createNotificationChannels(context)

        val notificationId = (taskId + if (isStartNow) "_start" else "_pre").hashCode()
        val alarmMode = if (isStartNow) TaskAlarmMode.START_ALERT else TaskAlarmMode.PRE_REMINDER

        val contentIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            contentIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Full-Screen Intent for TaskAlarmActivity
        val alarmIntent = Intent(context, TaskAlarmActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_TASK_ID, taskId)
            putExtra(TaskAlarmActivity.EXTRA_ALARM_MODE, alarmMode.name)
        }
        val alarmPendingIntent = PendingIntent.getActivity(
            context,
            notificationId + 101,
            alarmIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val titleText = if (isStartNow) "DAYNW — TASK STARTING NOW" else "DAYNW — UPCOMING TASK ALARM"
        val bodyText = if (isStartNow) "Your task '$taskTitle' starts now ($startTimeString). It's time to begin!"
                       else "Your task '$taskTitle' starts in 10 minutes ($startTimeString). Get ready!"

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val canFullScreen = if (Build.VERSION.SDK_INT >= 34) {
            notificationManager.canUseFullScreenIntent()
        } else {
            true
        }

        val notificationBuilder = NotificationCompat.Builder(context, CHANNEL_REMINDER_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(titleText)
            .setContentText(bodyText)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setContentIntent(contentPendingIntent)
            .setAutoCancel(true)

        if (canFullScreen) {
            notificationBuilder.setFullScreenIntent(alarmPendingIntent, true)
        }

        try {
            NotificationManagerCompat.from(context).notify(notificationId, notificationBuilder.build())
        } catch (_: SecurityException) {
        }
    }

    @SuppressLint("MissingPermission")
    fun showConfirmationNotification(context: Context, taskId: String, taskTitle: String) {
        createNotificationChannels(context)

        val notificationId = taskId.hashCode()

        // Content Intent pointing to MainActivity
        val contentIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            contentIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Full-Screen Intent for TaskAlarmActivity
        val alarmIntent = Intent(context, TaskAlarmActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_TASK_ID, taskId)
            putExtra(TaskAlarmActivity.EXTRA_ALARM_MODE, TaskAlarmMode.END_CONFIRMATION.name)
        }
        val alarmPendingIntent = PendingIntent.getActivity(
            context,
            notificationId + 101,
            alarmIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Action YES PendingIntent
        val yesIntent = Intent(context, TaskNotificationActionReceiver::class.java).apply {
            action = ACTION_YES
            data = Uri.parse("task://$taskId/yes")
            putExtra(EXTRA_TASK_ID, taskId)
            putExtra(EXTRA_TASK_TITLE, taskTitle)
        }
        val yesPendingIntent = PendingIntent.getBroadcast(
            context,
            notificationId + 202,
            yesIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Action NO PendingIntent
        val noIntent = Intent(context, TaskNotificationActionReceiver::class.java).apply {
            action = ACTION_NO
            data = Uri.parse("task://$taskId/no")
            putExtra(EXTRA_TASK_ID, taskId)
            putExtra(EXTRA_TASK_TITLE, taskTitle)
        }
        val noPendingIntent = PendingIntent.getBroadcast(
            context,
            notificationId + 303,
            noIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val canFullScreen = if (Build.VERSION.SDK_INT >= 34) {
            notificationManager.canUseFullScreenIntent()
        } else {
            true
        }

        val notificationBuilder = NotificationCompat.Builder(context, CHANNEL_CONFIRMATION_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("DAYNW — TASK COMPLETION ALARM")
            .setContentText("Have you completed $taskTitle?")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setContentIntent(contentPendingIntent)
            .setAutoCancel(true)
            .setOngoing(true)
            .addAction(android.R.drawable.checkbox_on_background, "YES, COMPLETED", yesPendingIntent)
            .addAction(android.R.drawable.ic_delete, "NO, MISSED", noPendingIntent)

        if (canFullScreen) {
            notificationBuilder.setFullScreenIntent(alarmPendingIntent, true)
        }

        try {
            NotificationManagerCompat.from(context).notify(notificationId, notificationBuilder.build())
        } catch (_: SecurityException) {
        }
    }

    @SuppressLint("ScheduleExactAlarm")
    fun scheduleTaskEndAlarms(context: Context, task: Task) {
        if (task.isAutomation || task.isFinalized) return

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val nowMillis = System.currentTimeMillis()

        val canExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }

        val startDateTime = LocalDateTime.of(task.date, task.startTime)
        val preReminderDateTime = startDateTime.minusMinutes(10)
        val preReminderEpochMillis = preReminderDateTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val startEpochMillis = startDateTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

        // Intelligent Scheduling Decision Tree:
        if (preReminderEpochMillis > nowMillis) {
            // Case 1: Pre-reminder trigger (10 mins before start) is in the future
            val preIntent = Intent(context, TaskPreReminderReceiver::class.java).apply {
                action = ACTION_PRE_REMINDER
                data = Uri.parse("task://${task.id}/pre_reminder")
                putExtra(EXTRA_TASK_ID, task.id)
                putExtra(EXTRA_TASK_TITLE, task.title)
            }
            val prePendingIntent = PendingIntent.getBroadcast(
                context,
                task.id.hashCode() - 777,
                preIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            scheduleAlarm(alarmManager, preReminderEpochMillis, prePendingIntent, canExact)
        } else if (startEpochMillis > nowMillis) {
            // Case 2: Pre-reminder trigger in past, but task start time is in future (e.g. created at 4:30 PM for 4:32 PM start)
            val startAlertIntent = Intent(context, TaskPreReminderReceiver::class.java).apply {
                action = ACTION_START_ALERT
                data = Uri.parse("task://${task.id}/start_alert")
                putExtra(EXTRA_TASK_ID, task.id)
                putExtra(EXTRA_TASK_TITLE, task.title)
            }
            val startPendingIntent = PendingIntent.getBroadcast(
                context,
                task.id.hashCode() - 888,
                startAlertIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            scheduleAlarm(alarmManager, startEpochMillis, startPendingIntent, canExact)
        }

        // 2. End-Time Confirmation Alarm
        val endDateTime = LocalDateTime.of(task.date, task.endTime)
        val endEpochMillis = endDateTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

        if (endEpochMillis > nowMillis) {
            val reminderIntent = Intent(context, TaskReminderReceiver::class.java).apply {
                data = Uri.parse("task://${task.id}/task_end")
                putExtra(EXTRA_TASK_ID, task.id)
                putExtra(EXTRA_TASK_TITLE, task.title)
            }
            val reminderPendingIntent = PendingIntent.getBroadcast(
                context,
                task.id.hashCode(),
                reminderIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            scheduleAlarm(alarmManager, endEpochMillis, reminderPendingIntent, canExact)
        }

        // 3. 10-Minute Timeout Alarm (end time + 10 mins)
        val timeoutDateTime = endDateTime.plusMinutes(10)
        val timeoutEpochMillis = timeoutDateTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

        if (timeoutEpochMillis > nowMillis) {
            val timeoutIntent = Intent(context, TaskNotificationActionReceiver::class.java).apply {
                action = ACTION_TIMEOUT
                data = Uri.parse("task://${task.id}/timeout")
                putExtra(EXTRA_TASK_ID, task.id)
                putExtra(EXTRA_TASK_TITLE, task.title)
            }
            val timeoutPendingIntent = PendingIntent.getBroadcast(
                context,
                task.id.hashCode() + 999,
                timeoutIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            scheduleAlarm(alarmManager, timeoutEpochMillis, timeoutPendingIntent, canExact)
        }
    }

    private fun scheduleAlarm(
        alarmManager: AlarmManager,
        triggerAtMillis: Long,
        pendingIntent: PendingIntent,
        canExact: Boolean
    ) {
        if (canExact && Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
        } else {
            alarmManager.setExact(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
        }
    }

    @SuppressLint("MissingPermission")
    fun cancelNotification(context: Context, taskId: String) {
        val notificationId = taskId.hashCode()
        NotificationManagerCompat.from(context).cancel(notificationId)
        NotificationManagerCompat.from(context).cancel((taskId + "_pre").hashCode())
        NotificationManagerCompat.from(context).cancel((taskId + "_start").hashCode())

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        // Cancel Pre-start alarm
        val preIntent = Intent(context, TaskPreReminderReceiver::class.java).apply {
            data = Uri.parse("task://$taskId/pre_reminder")
        }
        val prePendingIntent = PendingIntent.getBroadcast(
            context,
            taskId.hashCode() - 777,
            preIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(prePendingIntent)

        // Cancel Start-alert alarm
        val startAlertIntent = Intent(context, TaskPreReminderReceiver::class.java).apply {
            data = Uri.parse("task://$taskId/start_alert")
        }
        val startPendingIntent = PendingIntent.getBroadcast(
            context,
            taskId.hashCode() - 888,
            startAlertIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(startPendingIntent)

        // Cancel Task-end alarm
        val reminderIntent = Intent(context, TaskReminderReceiver::class.java).apply {
            data = Uri.parse("task://$taskId/task_end")
        }
        val reminderPendingIntent = PendingIntent.getBroadcast(
            context,
            notificationId,
            reminderIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(reminderPendingIntent)

        // Cancel Timeout alarm
        val timeoutIntent = Intent(context, TaskNotificationActionReceiver::class.java).apply {
            data = Uri.parse("task://$taskId/timeout")
        }
        val timeoutPendingIntent = PendingIntent.getBroadcast(
            context,
            notificationId + 999,
            timeoutIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(timeoutPendingIntent)
    }
}
