package com.swayam.jarvisassistant.ui.reports

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.dp
import com.swayam.jarvisassistant.data.model.FinalConfirmationResult
import com.swayam.jarvisassistant.data.model.Task
import com.swayam.jarvisassistant.data.model.TaskCategory
import com.swayam.jarvisassistant.data.model.TaskStatus
import com.swayam.jarvisassistant.ui.components.JarvisCard
import com.swayam.jarvisassistant.ui.components.JarvisIcons
import com.swayam.jarvisassistant.ui.theme.CyanNeon
import com.swayam.jarvisassistant.ui.theme.DarkNavyBorder
import com.swayam.jarvisassistant.ui.theme.EmeraldSuccess
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit
import kotlin.math.roundToInt

enum class ReportPeriod(val displayName: String, val days: Int) {
    DAILY("Daily", 1),
    WEEKLY("Weekly", 7),
    MONTHLY("Monthly", 30)
}

@Composable
fun ReportsScreen(
    tasks: List<Task> = emptyList(),
    modifier: Modifier = Modifier,
    now: LocalDateTime = LocalDateTime.now()
) {
    var selectedPeriod by remember { mutableStateOf(ReportPeriod.WEEKLY) }
    val scrollState = rememberScrollState()

    val today = LocalDate.now()
    val periodTasks = remember(tasks, selectedPeriod) {
        val startDate = today.minusDays((selectedPeriod.days - 1).toLong())
        tasks.filter { it.date >= startDate && it.date <= today }
    }

    // Calculations based on actual Room records
    val totalTasks = periodTasks.size
    val completedTasks = periodTasks.filter { it.finalResult == FinalConfirmationResult.COMPLETED }
    val missedTasksCount = periodTasks.count { it.getStatus(now) == TaskStatus.MISSED }
    val completedCount = completedTasks.size

    val denominator = completedCount + missedTasksCount
    val completionRatePercentage = if (denominator == 0) 0 else ((completedCount.toFloat() / denominator.toFloat()) * 100).roundToInt()

    val completedFocusMinutes = completedTasks.sumOf { ChronoUnit.MINUTES.between(it.startTime, it.endTime) }
    val completedFocusHoursDisplay = if (completedFocusMinutes >= 60) {
        val hrs = (completedFocusMinutes / 60.0)
        String.format("%.1f hrs", hrs)
    } else {
        "$completedFocusMinutes mins"
    }

    val totalPointsEarned = completedTasks.sumOf { it.points }

    // Category Distribution based on Completed Focus Duration
    val categoryDurations = remember(completedTasks) {
        completedTasks.groupBy { it.category }
            .mapValues { (_, catTasks) -> catTasks.sumOf { ChronoUnit.MINUTES.between(it.startTime, it.endTime) } }
    }

    val topCategory = categoryDurations.maxByOrNull { it.value }?.key

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        Column {
            Text(
                text = "PERFORMANCE ANALYTICS",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Productivity Reports",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Daily, weekly and monthly execution analytics",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Period Selector Pills (Daily, Weekly, Monthly)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ReportPeriod.entries.forEach { period ->
                val isSelected = period == selectedPeriod
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                        )
                        .border(
                            1.dp,
                            if (isSelected) MaterialTheme.colorScheme.primary else DarkNavyBorder,
                            RoundedCornerShape(12.dp)
                        )
                        .clickable { selectedPeriod = period }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = period.displayName,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }

        // Key Performance Metrics Grid
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MetricCard(
                title = "Completion Rate",
                value = "$completionRatePercentage%",
                subtitle = "$completedCount of $denominator finalized",
                color = EmeraldSuccess,
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                title = "Completed Focus",
                value = completedFocusHoursDisplay,
                subtitle = "$totalPointsEarned PTS earned",
                color = CyanNeon,
                modifier = Modifier.weight(1f)
            )
        }

        // Secondary Metrics Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MetricCard(
                title = "Scheduled Tasks",
                value = totalTasks.toString(),
                subtitle = "${selectedPeriod.displayName} Total",
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                title = "Missed Tasks",
                value = missedTasksCount.toString(),
                subtitle = "Past deadlines",
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.weight(1f)
            )
        }

        // Category Distribution Breakdown
        JarvisCard(
            modifier = Modifier.fillMaxWidth(),
            glowEffect = true
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Category Distribution",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )

                    Icon(
                        imageVector = JarvisIcons.Analytics,
                        contentDescription = "Analytics",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (completedFocusMinutes == 0L) {
                    Text(
                        text = "No completed focus sessions in this ${selectedPeriod.displayName.lowercase()} period.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                } else {
                    TaskCategory.entries.forEach { cat ->
                        val catMins = categoryDurations[cat] ?: 0L
                        if (catMins > 0L) {
                            val catPercentage = ((catMins.toFloat() / completedFocusMinutes.toFloat()) * 100).roundToInt()
                            CategoryBar(
                                label = cat.displayName,
                                percentage = catMins.toFloat() / completedFocusMinutes.toFloat(),
                                color = cat.color,
                                value = "$catPercentage% ($catMins m)"
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                        }
                    }
                }
            }
        }

        // Rule-Based Productivity Insight (Transparently Labeled)
        JarvisCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = JarvisIcons.Sparkles,
                        contentDescription = "Productivity Insight",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column {
                    Text(
                        text = "Productivity Insight",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (completedCount == 0) {
                            "No completed tasks in the ${selectedPeriod.displayName.lowercase()} view yet. Focus on completing your upcoming active routines!"
                        } else {
                            "Achieved $completionRatePercentage% completion rate with $completedFocusHoursDisplay of focus time. ${if (topCategory != null) "Top domain: ${topCategory.displayName}." else ""}"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun MetricCard(
    title: String,
    value: String,
    subtitle: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    JarvisCard(modifier = modifier) {
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = color,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun CategoryBar(
    label: String,
    percentage: Float,
    color: Color,
    value: String
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge,
                color = color,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(percentage.coerceIn(0f, 1f))
                    .height(8.dp)
                    .clip(CircleShape)
                    .background(color)
            )
        }
    }
}
