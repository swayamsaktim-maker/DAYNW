package com.swayam.jarvisassistant.ui

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.swayam.jarvisassistant.data.model.DashboardState
import com.swayam.jarvisassistant.data.model.FinalConfirmationResult
import com.swayam.jarvisassistant.data.model.Task
import com.swayam.jarvisassistant.data.repository.TaskRepository
import com.swayam.jarvisassistant.notification.TaskNotificationActionReceiver
import com.swayam.jarvisassistant.notification.TaskNotificationHelper
import com.swayam.jarvisassistant.ui.achievements.AchievementsScreen
import com.swayam.jarvisassistant.ui.components.AddTaskDialog
import com.swayam.jarvisassistant.ui.components.JarvisBottomNavigation
import com.swayam.jarvisassistant.ui.components.JarvisScreen
import com.swayam.jarvisassistant.ui.dashboard.DashboardScreen
import com.swayam.jarvisassistant.ui.messages.MessagesScreen
import com.swayam.jarvisassistant.ui.reports.ReportsScreen
import com.swayam.jarvisassistant.ui.schedule.ScheduleScreen
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDateTime

@Composable
fun MainScreen() {
    val context = LocalContext.current
    val repository = remember { TaskRepository(context.applicationContext) }
    val jarvisPrefs = remember { com.swayam.jarvisassistant.data.preferences.JarvisPreferences(context.applicationContext) }
    val coroutineScope = rememberCoroutineScope()
    val dbTasks by repository.tasksFlow.collectAsState(initial = emptyList())

    var currentScreen by remember { mutableStateOf(JarvisScreen.HOME) }
    var dashboardState by remember { mutableStateOf(DashboardState()) }
    var currentTime by remember { mutableStateOf(LocalDateTime.now()) }
    var isVoiceEnabled by remember { mutableStateOf(jarvisPrefs.isVoiceEnabled()) }

    var showAddTaskDialog by remember { mutableStateOf(false) }
    var taskToEdit by remember { mutableStateOf<Task?>(null) }

    // Sync Room DB tasks into DashboardState whenever Room updates
    LaunchedEffect(dbTasks) {
        if (dbTasks.isNotEmpty()) {
            dashboardState = dashboardState.copy(
                tasks = dbTasks,
                lastEvaluatedAt = LocalDateTime.now()
            )
        }
    }

    // 1. Periodic Timer (refreshes current time every 10 seconds while app is active)
    LaunchedEffect(Unit) {
        while (true) {
            delay(10_000)
            currentTime = LocalDateTime.now()
            dashboardState = dashboardState.copy(lastEvaluatedAt = currentTime)
        }
    }

    // 2. Lifecycle Observer (refreshes current time & task statuses on app resume)
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME || event == Lifecycle.Event.ON_START) {
                currentTime = LocalDateTime.now()
                dashboardState = dashboardState.copy(lastEvaluatedAt = currentTime)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // 3. Notification Action BroadcastReceiver Listener
    DisposableEffect(context) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context, intent: Intent) {
                currentTime = LocalDateTime.now()
                dashboardState = dashboardState.copy(lastEvaluatedAt = currentTime)
            }
        }

        val filter = IntentFilter(TaskNotificationActionReceiver.ACTION_TASK_RESULT_UPDATED)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            context.registerReceiver(receiver, filter)
        }

        onDispose {
            context.unregisterReceiver(receiver)
        }
    }

    // 4. Temporary Self-Ticking (persists to Room)
    val onToggleSelfTick: (Task) -> Unit = { taskToTick ->
        if (!taskToTick.isFinalized) {
            coroutineScope.launch {
                repository.updateSelfTick(taskToTick.id, !taskToTick.isSelfTicked)
            }
        }
    }

    // 5. Final Confirmation (YES response / Confirm button click -> atomic Room update + awards points once)
    val onConfirmCompleted: (Task) -> Unit = { taskToConfirm ->
        if (!taskToConfirm.isFinalized) {
            coroutineScope.launch {
                repository.updateFinalResultAtomic(taskToConfirm.id, FinalConfirmationResult.COMPLETED)
            }
        }
    }

    // 6. Rejection (NO response / Not Completed button click -> atomic Room update + 0 points)
    val onRejectCompleted: (Task) -> Unit = { taskToReject ->
        if (!taskToReject.isFinalized) {
            coroutineScope.launch {
                repository.updateFinalResultAtomic(taskToReject.id, FinalConfirmationResult.MISSED)
            }
        }
    }

    val onSaveTask: (Task) -> Unit = { taskToSave ->
        coroutineScope.launch {
            repository.saveTask(taskToSave)
        }
        showAddTaskDialog = false
        taskToEdit = null
    }

    val onDeleteTask: (Task) -> Unit = { taskToDelete ->
        coroutineScope.launch {
            repository.deleteTask(taskToDelete)
        }
    }

    val onOpenEditDialog = { task: Task ->
        taskToEdit = task
        showAddTaskDialog = true
    }

    val onOpenCreateDialog = {
        taskToEdit = null
        showAddTaskDialog = true
    }

    Scaffold(
        bottomBar = {
            JarvisBottomNavigation(
                currentScreen = currentScreen,
                onScreenSelected = { screen -> currentScreen = screen }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentScreen) {
                JarvisScreen.HOME -> DashboardScreen(
                    state = dashboardState,
                    onToggleSelfTick = onToggleSelfTick,
                    onConfirmCompleted = onConfirmCompleted,
                    onRejectCompleted = onRejectCompleted,
                    onEditTask = onOpenEditDialog,
                    onDeleteTask = onDeleteTask,
                    onOpenAddTaskDialog = onOpenCreateDialog,
                    isVoiceEnabled = isVoiceEnabled,
                    onToggleVoice = {
                        val newVoiceState = !isVoiceEnabled
                        isVoiceEnabled = newVoiceState
                        jarvisPrefs.setVoiceEnabled(newVoiceState)
                    },
                    now = currentTime
                )
                JarvisScreen.SCHEDULE -> ScheduleScreen(
                    state = dashboardState,
                    onSelectDate = { date ->
                        dashboardState = dashboardState.copy(selectedDate = date)
                    },
                    onToggleSelfTick = onToggleSelfTick,
                    onEditTask = onOpenEditDialog,
                    onDeleteTask = onDeleteTask,
                    onOpenAddTaskDialog = onOpenCreateDialog,
                    now = currentTime
                )
                JarvisScreen.MESSAGES -> MessagesScreen()
                JarvisScreen.ACHIEVEMENTS -> AchievementsScreen(
                    tasks = dashboardState.tasks,
                    currentPoints = dashboardState.totalPoints
                )
                JarvisScreen.REPORTS -> ReportsScreen(
                    tasks = dashboardState.tasks,
                    now = currentTime
                )
            }

            if (showAddTaskDialog) {
                AddTaskDialog(
                    taskToEdit = taskToEdit,
                    existingTasks = dashboardState.tasks,
                    onDismissRequest = {
                        showAddTaskDialog = false
                        taskToEdit = null
                    },
                    onSaveTask = onSaveTask
                )
            }
        }
    }
}
