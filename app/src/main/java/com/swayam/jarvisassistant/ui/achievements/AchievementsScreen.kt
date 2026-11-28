package com.swayam.jarvisassistant.ui.achievements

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.swayam.jarvisassistant.data.model.FinalConfirmationResult
import com.swayam.jarvisassistant.data.model.Task
import com.swayam.jarvisassistant.data.model.TaskCategory
import com.swayam.jarvisassistant.ui.components.JarvisCard
import com.swayam.jarvisassistant.ui.components.JarvisIcons
import com.swayam.jarvisassistant.ui.theme.CyanNeon
import com.swayam.jarvisassistant.ui.theme.EmeraldSuccess
import com.swayam.jarvisassistant.ui.theme.PurpleFuturistic
import java.time.LocalTime
import java.time.temporal.ChronoUnit

@Composable
fun AchievementsScreen(
    tasks: List<Task> = emptyList(),
    currentPoints: Int = 0,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    // Calculate Discipline Level dynamically from actual points
    val levelTitle = when {
        currentPoints >= 500 -> "Level 4 Discipline Knight"
        currentPoints >= 250 -> "Level 3 Discipline Adept"
        currentPoints >= 100 -> "Level 2 Discipline Apprentice"
        else -> "Level 1 Discipline Initiate"
    }

    // Unlocking Logic
    val isEarlyRiserUnlocked = tasks.any { task ->
        task.finalResult == FinalConfirmationResult.COMPLETED &&
                task.startTime.isBefore(LocalTime.of(7, 0)) &&
                (task.category == TaskCategory.FITNESS || task.title.contains("workout", ignoreCase = true))
    }

    val isCppArchitectUnlocked = tasks.any { task ->
        task.finalResult == FinalConfirmationResult.COMPLETED &&
                task.title.contains("C++", ignoreCase = true) &&
                ChronoUnit.MINUTES.between(task.startTime, task.endTime) >= 180
    }

    val isConsistencyMasterUnlocked = tasks.isNotEmpty() && tasks.groupBy { it.date }.any { (_, dayTasks) ->
        dayTasks.isNotEmpty() && dayTasks.all { it.finalResult == FinalConfirmationResult.COMPLETED }
    }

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
                text = "DISCIPLINE REWARDS",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Achievements & Badges",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Earn discipline points and level up your focus",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Level & Points Showcase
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
                    Column {
                        Text(
                            text = "CURRENT TIER",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = levelTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        PurpleFuturistic,
                                        CyanNeon
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = JarvisIcons.Trophy,
                            contentDescription = "Trophy",
                            tint = Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Total Points Earned",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "$currentPoints PTS",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Badges Section Header
        Text(
            text = "Unlocked Badges",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Bold
        )

        BadgeItem(
            title = "Early Riser",
            description = "Complete a scheduled Morning Workout before 07:00 AM.",
            isUnlocked = isEarlyRiserUnlocked,
            iconColor = CyanNeon
        )

        BadgeItem(
            title = "C++ Architect",
            description = "Complete a 3-hour (180+ min) C++ study focus session.",
            isUnlocked = isCppArchitectUnlocked,
            iconColor = PurpleFuturistic
        )

        BadgeItem(
            title = "Consistency Master",
            description = "Complete 100% of all tasks scheduled for a date.",
            isUnlocked = isConsistencyMasterUnlocked,
            iconColor = EmeraldSuccess
        )
    }
}

@Composable
private fun BadgeItem(
    title: String,
    description: String,
    isUnlocked: Boolean,
    iconColor: Color
) {
    JarvisCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(if (isUnlocked) iconColor.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant)
                    .border(1.dp, if (isUnlocked) iconColor else MaterialTheme.colorScheme.outline, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = JarvisIcons.Achievements,
                    contentDescription = title,
                    tint = if (isUnlocked) iconColor else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (isUnlocked) EmeraldSuccess.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant
                            )
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = if (isUnlocked) "UNLOCKED" else "LOCKED",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isUnlocked) EmeraldSuccess else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
