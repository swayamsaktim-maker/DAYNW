package com.swayam.jarvisassistant.ui.dashboard

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.swayam.jarvisassistant.data.model.Task
import com.swayam.jarvisassistant.data.model.TaskStatus
import com.swayam.jarvisassistant.ui.components.JarvisIcons
import com.swayam.jarvisassistant.ui.theme.CoralMissed
import com.swayam.jarvisassistant.ui.theme.CyanNeon
import com.swayam.jarvisassistant.ui.theme.DarkNavyBorder
import com.swayam.jarvisassistant.ui.theme.DarkNavySurface
import com.swayam.jarvisassistant.ui.theme.EmeraldSuccess
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit

@Composable
fun TaskItemRow(
    task: Task,
    onToggleSelfTick: (Task) -> Unit,
    onEditTask: (Task) -> Unit,
    onDeleteTask: (Task) -> Unit,
    modifier: Modifier = Modifier,
    now: LocalDateTime = LocalDateTime.now()
) {
    var showMenu by remember { mutableStateOf(false) }
    val status = task.getStatus(now)

    val statusColor = when (status) {
        TaskStatus.COMPLETED -> EmeraldSuccess
        TaskStatus.IN_PROGRESS -> CyanNeon
        TaskStatus.AWAITING_CONFIRMATION -> MaterialTheme.colorScheme.tertiary
        TaskStatus.UPCOMING -> MaterialTheme.colorScheme.secondary
        TaskStatus.MISSED -> CoralMissed
    }

    val durationMinutes = ChronoUnit.MINUTES.between(task.startTime, task.endTime)
    val durationDisplay = if (durationMinutes >= 60) "${durationMinutes / 60}h" else "${durationMinutes}m"

    val checkContainerColor by animateColorAsState(
        targetValue = if (task.isSelfTicked) CyanNeon.copy(alpha = 0.3f) else Color.Transparent,
        label = "check_bg"
    )

    val checkBorderColor by animateColorAsState(
        targetValue = if (task.isSelfTicked) CyanNeon else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
        label = "check_border"
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp)),
        shape = RoundedCornerShape(14.dp),
        color = DarkNavySurface,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (task.isCompleted) EmeraldSuccess.copy(alpha = 0.3f) else if (status == TaskStatus.IN_PROGRESS) CyanNeon.copy(alpha = 0.5f) else DarkNavyBorder
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Timeline Left Column (Fixed Width 68.dp)
            Column(
                horizontalAlignment = Alignment.Start,
                modifier = Modifier.width(68.dp)
            ) {
                Text(
                    text = task.startTimeString,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(statusColor)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = durationDisplay,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Vertical Timeline Separator Line
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(36.dp)
                    .background(DarkNavyBorder)
            )

            Spacer(modifier = Modifier.width(10.dp))

            // Main Details Section (Title, Category, Status Badge)
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = task.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (task.isCompleted) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                        modifier = Modifier.weight(1f, fill = false)
                    )

                    Spacer(modifier = Modifier.width(6.dp))

                    // Category Pill
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(task.category.color.copy(alpha = 0.15f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = task.category.displayName,
                            style = MaterialTheme.typography.labelSmall,
                            color = task.category.color,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Status Badge Pill
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(statusColor.copy(alpha = 0.15f))
                            .border(1.dp, statusColor.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 6.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = status.displayName.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = statusColor,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (task.subtitle.isNotEmpty()) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = task.subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Actions Column (Points, Self-Mark Checkbox & Options Menu)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "+${task.points}",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (task.isCompleted) EmeraldSuccess else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.width(6.dp))

                // Checkbox Control: Visible ONLY for IN_PROGRESS tasks (hidden for Upcoming, Awaiting Confirmation, Completed, Missed)
                if (status == TaskStatus.IN_PROGRESS) {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(checkContainerColor)
                            .border(1.5.dp, checkBorderColor, CircleShape)
                            .clickable { onToggleSelfTick(task) },
                        contentAlignment = Alignment.Center
                    ) {
                        if (task.isSelfTicked) {
                            Icon(
                                imageVector = JarvisIcons.Check,
                                contentDescription = "Ticked",
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }

                // Options Menu ($\vdots$)
                Box {
                    IconButton(
                        onClick = { showMenu = true },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = JarvisIcons.Settings,
                            contentDescription = "Task Actions",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp)
                        )
                    }

                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Edit Task") },
                            onClick = {
                                showMenu = false
                                onEditTask(task)
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Delete Task", color = CoralMissed) },
                            onClick = {
                                showMenu = false
                                onDeleteTask(task)
                            }
                        )
                    }
                }
            }
        }
    }
}
