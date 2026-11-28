package com.swayam.jarvisassistant.ui.dashboard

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.swayam.jarvisassistant.data.model.DashboardState
import com.swayam.jarvisassistant.data.model.Task
import com.swayam.jarvisassistant.ui.components.JarvisAssistantCard
import com.swayam.jarvisassistant.ui.components.JarvisIcons
import java.time.LocalDateTime

@Composable
fun DashboardScreen(
    state: DashboardState,
    onToggleSelfTick: (Task) -> Unit,
    onConfirmCompleted: (Task) -> Unit,
    onRejectCompleted: (Task) -> Unit,
    onEditTask: (Task) -> Unit,
    onDeleteTask: (Task) -> Unit,
    onOpenAddTaskDialog: () -> Unit,
    isVoiceEnabled: Boolean = true,
    onToggleVoice: () -> Unit = {},
    modifier: Modifier = Modifier,
    now: LocalDateTime = LocalDateTime.now()
) {
    val scrollState = rememberScrollState()

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // A. Header Section
            HeaderSection(
                userName = state.userName,
                statusText = state.statusText,
                isOnline = state.isOnline,
                isVoiceEnabled = isVoiceEnabled,
                onToggleVoice = onToggleVoice
            )

            // E. Jarvis AI Assistant Conversational Card
            JarvisAssistantCard(userName = state.userName)

            // B. Daily Progress Card
            DailyProgressCard(
                totalTasks = state.totalTasks,
                completedTasks = state.getCompletedCount(now),
                pendingTasks = state.getPendingCount(now),
                missedTasks = state.getMissedCount(now),
                pointsEarned = state.totalPoints,
                completionPercentage = state.completionPercentage
            )

            // C. Next Task Card (Selected dynamically based on priority)
            NextTaskCard(
                nextTask = state.getNextTask(now),
                onConfirmCompleted = onConfirmCompleted,
                onRejectCompleted = onRejectCompleted,
                onToggleSelfTick = onToggleSelfTick,
                now = now
            )

            // D. Today's Schedule Section Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Today's Timetable",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "${state.getCompletedCount(now)}/${state.totalTasks} Completed",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }

            // Today's Schedule Task List (Redesigned compact timetable hybrid)
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (state.selectedDateTasks.isEmpty()) {
                    Text(
                        text = "No tasks scheduled for today. Tap + to add a routine!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                } else {
                    state.selectedDateTasks.forEach { task ->
                        TaskItemRow(
                            task = task,
                            onToggleSelfTick = onToggleSelfTick,
                            onEditTask = onEditTask,
                            onDeleteTask = onDeleteTask,
                            now = now
                        )
                    }
                }
            }

            // Non-obscuring bottom spacer for FAB
            Spacer(modifier = Modifier.height(88.dp))
        }

        // Floating Action Button (+ Add Task)
        FloatingActionButton(
            onClick = onOpenAddTaskDialog,
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Icon(
                    imageVector = JarvisIcons.Add,
                    contentDescription = "Add Task",
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Add Task",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
