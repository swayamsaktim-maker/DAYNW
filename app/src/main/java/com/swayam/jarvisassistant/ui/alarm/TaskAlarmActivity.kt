package com.swayam.jarvisassistant.ui.alarm

import android.app.KeyguardManager
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.swayam.jarvisassistant.data.model.FinalConfirmationResult
import com.swayam.jarvisassistant.data.model.Task
import com.swayam.jarvisassistant.data.repository.TaskRepository
import com.swayam.jarvisassistant.notification.TaskNotificationHelper
import com.swayam.jarvisassistant.ui.components.JarvisIcons
import com.swayam.jarvisassistant.ui.theme.CoralMissed
import com.swayam.jarvisassistant.ui.theme.DarkNavySurface
import com.swayam.jarvisassistant.ui.theme.EmeraldSuccess
import com.swayam.jarvisassistant.ui.theme.JarvisTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class TaskAlarmMode {
    PRE_REMINDER,
    START_ALERT,
    END_CONFIRMATION
}

class TaskAlarmActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Lockscreen & Turn Screen On configuration for Android 11 (API 30)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
            val keyguardManager = getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager
            keyguardManager.requestDismissKeyguard(this, null)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                        WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD or
                        WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                        WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
            )
        }

        val taskId = intent.getStringExtra(TaskNotificationHelper.EXTRA_TASK_ID) ?: ""
        val modeName = intent.getStringExtra(EXTRA_ALARM_MODE) ?: TaskAlarmMode.END_CONFIRMATION.name
        val mode = try { TaskAlarmMode.valueOf(modeName) } catch (_: Exception) { TaskAlarmMode.END_CONFIRMATION }

        setContent {
            JarvisTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AlarmContent(
                        taskId = taskId,
                        mode = mode,
                        onFinish = { finish() }
                    )
                }
            }
        }
    }

    companion object {
        const val EXTRA_ALARM_MODE = "extra_alarm_mode"
    }
}

@Composable
private fun AlarmContent(
    taskId: String,
    mode: TaskAlarmMode,
    onFinish: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val repository = remember { TaskRepository(context.applicationContext) }
    val scope = rememberCoroutineScope()
    var task by remember { mutableStateOf<Task?>(null) }

    LaunchedEffect(taskId) {
        if (taskId.isNotEmpty()) {
            task = repository.getTaskById(taskId)
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "orb_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        if (task != null) {
            val currentTask = task!!

            val headerText = when (mode) {
                TaskAlarmMode.PRE_REMINDER -> "DAYNW — UPCOMING TASK ALARM"
                TaskAlarmMode.START_ALERT -> "DAYNW — TASK STARTING NOW"
                TaskAlarmMode.END_CONFIRMATION -> "DAYNW — TASK COMPLETION ALARM"
            }

            val headerColor = when (mode) {
                TaskAlarmMode.PRE_REMINDER -> MaterialTheme.colorScheme.primary
                TaskAlarmMode.START_ALERT -> MaterialTheme.colorScheme.primary
                TaskAlarmMode.END_CONFIRMATION -> MaterialTheme.colorScheme.tertiary
            }

            Surface(
                shape = RoundedCornerShape(28.dp),
                color = DarkNavySurface,
                border = BorderStroke(1.5.dp, headerColor.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Header Status
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(headerColor)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = headerText,
                            style = MaterialTheme.typography.labelMedium,
                            color = headerColor,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Pulsing Orb Core
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .scale(pulseScale)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        headerColor,
                                        MaterialTheme.colorScheme.secondary,
                                        Color.Transparent
                                    )
                                )
                            )
                            .border(2.dp, headerColor, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = JarvisIcons.Sparkles,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(36.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Task Title & Details
                    Text(
                        text = currentTask.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )

                    if (currentTask.subtitle.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = currentTask.subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Scheduled: ${currentTask.timeRangeDisplay}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Mode-Specific Body Text & Action Controls
                    when (mode) {
                        TaskAlarmMode.PRE_REMINDER -> {
                            Text(
                                text = "Your task starts in 10 minutes (${currentTask.startTimeString}). Please get ready!",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Medium
                            )

                            Spacer(modifier = Modifier.height(24.dp))

                            Button(
                                onClick = onFinish,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                            ) {
                                Text(
                                    text = "GOT IT, DISMISS",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }

                        TaskAlarmMode.START_ALERT -> {
                            Text(
                                text = "Your task starts now. It's time to begin. Stay focused!",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Medium
                            )

                            Spacer(modifier = Modifier.height(24.dp))

                            Button(
                                onClick = onFinish,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                            ) {
                                Text(
                                    text = "BEGIN TASK NOW",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }

                        TaskAlarmMode.END_CONFIRMATION -> {
                            Text(
                                text = "Nanu, did you complete this task?",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.SemiBold
                            )

                            Spacer(modifier = Modifier.height(20.dp))

                            Column(
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Button(
                                    onClick = {
                                        scope.launch {
                                            val success = repository.updateFinalResultAtomic(currentTask.id, FinalConfirmationResult.COMPLETED)
                                            if (success) {
                                                withContext(Dispatchers.Main) {
                                                    Toast.makeText(context, "Task completed! (+${currentTask.points} PTS)", Toast.LENGTH_SHORT).show()
                                                }
                                            }
                                            onFinish()
                                        }
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                ) {
                                    Icon(imageVector = JarvisIcons.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "YES, COMPLETED (+${currentTask.points} PTS)",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }

                                OutlinedButton(
                                    onClick = {
                                        scope.launch {
                                            repository.updateFinalResultAtomic(currentTask.id, FinalConfirmationResult.MISSED)
                                            withContext(Dispatchers.Main) {
                                                Toast.makeText(context, "Task marked missed", Toast.LENGTH_SHORT).show()
                                            }
                                            onFinish()
                                        }
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.5.dp, CoralMissed),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CoralMissed),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                ) {
                                    Text(
                                        text = "NO, NOT COMPLETED",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
