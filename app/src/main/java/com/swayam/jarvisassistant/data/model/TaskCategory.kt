package com.swayam.jarvisassistant.data.model

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.swayam.jarvisassistant.ui.components.JarvisIcons

enum class TaskCategory(
    val displayName: String,
    val icon: ImageVector,
    val colorHex: Long
) {
    FITNESS("Fitness", JarvisIcons.Fitness, 0xFF00E5FF),
    STUDY("Study", JarvisIcons.Book, 0xFF7C4DFF),
    CLASS("Class", JarvisIcons.School, 0xFF00B0FF),
    COMMUNICATION("Communication", JarvisIcons.Messages, 0xFFFF4081),
    HEALTH("Health & Rest", JarvisIcons.Bed, 0xFF10B981),
    GENERAL("General", JarvisIcons.Completed, 0xFF64748B);

    val color: Color
        get() = Color(colorHex)
}
