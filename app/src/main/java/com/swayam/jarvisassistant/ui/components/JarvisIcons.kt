package com.swayam.jarvisassistant.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp

object JarvisIcons {
    val Home = Icons.Default.Home
    val Schedule = Icons.Default.DateRange
    val Messages = Icons.Default.Email
    val Achievements = Icons.Default.Star
    val Reports = Icons.Default.Info
    val Start = Icons.Default.PlayArrow
    val Completed = Icons.Default.CheckCircle
    val Profile = Icons.Default.Person
    val Bell = Icons.Default.Notifications
    val Refresh = Icons.Default.Refresh
    val Settings = Icons.Default.Settings
    val Add = Icons.Default.Add
    val Check = Icons.Default.Check

    private fun createVector(name: String, pathData: String): ImageVector {
        return ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).addPath(
            pathData = PathParser().parsePathString(pathData).toNodes(),
            fill = SolidColor(Color.White)
        ).build()
    }

    val Fitness: ImageVector by lazy {
        createVector("Fitness", "M20.57 14.86L22 13.43 20.57 12 19.14 13.43zM3.43 9.14L2 10.57 3.43 12 4.86 10.57zM6.29 6.29L4.86 7.71 7.71 10.57 9.14 9.14zM17.71 17.71l1.43-1.42-2.85-2.86-1.43 1.43zM12 13.41L10.59 12 12 10.59 13.41 12zM7.71 4.86l-1.42 1.43 2.86 2.85 1.43-1.43zM16.29 19.14l1.42-1.43-2.85-2.85-1.43 1.42z")
    }

    val Mic: ImageVector by lazy {
        createVector("Mic", "M12 14c1.66 0 3-1.34 3-3V5c0-1.66-1.34-3-3-3S9 3.34 9 5v6c0 1.66 1.34 3 3 3zm5-3c0 2.76-2.24 5-5 5s-5-2.24-5-5H5c0 3.53 2.61 6.43 6 6.92V21h2v-3.08c3.39-.49 6-3.39 6-6.92h-2z")
    }

    val Book: ImageVector by lazy {
        createVector("Book", "M18 2H6c-1.1 0-2 .9-2 2v16c0 1.1.9 2 2 2h12c1.1 0 2-.9 2-2V4c0-1.1-.9-2-2-2zM6 4h5v8l-2.5-1.5L6 12V4z")
    }

    val School: ImageVector by lazy {
        createVector("School", "M5 13.18v4L12 21l7-3.82v-4L12 17l-7-3.82zM12 3L1 9l11 6 9-4.91V17h2V9L12 3z")
    }

    val Bed: ImageVector by lazy {
        createVector("Bed", "M19 7h-8v8H3V5H1v15h2v-3h18v3h2v-9c0-2.21-1.79-4-4-4zm-11 6c-1.1 0-2-.9-2-2s.9-2 2-2 2 .9 2 2-.9 2-2 2z")
    }

    val Trophy: ImageVector by lazy {
        createVector("Trophy", "M19 5h-2V3H7v2H5c-1.1 0-2 .9-2 2v1c0 2.55 1.92 4.63 4.39 4.94A5.01 5.01 0 0 0 11 15.9V18H8v2h8v-2h-3v-2.1c2.12-.38 3.75-2.05 4.39-4.36A5.01 5.01 0 0 0 21 8V7c0-1.1-.9-2-2-2zM5 8V7h2v3.82C5.84 10.4 5 9.3 5 8zm14 0c0 1.3-.84 2.4-2 2.82V7h2v1z")
    }

    val Analytics: ImageVector by lazy {
        createVector("Analytics", "M19 3H5c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h14c1.1 0 2-.9 2-2V5c0-1.1-.9-2-2-2zM9 17H7v-7h2v7zm4 0h-2V7h2v10zm4 0h-2v-4h2v4z")
    }

    val Sparkles: ImageVector by lazy {
        createVector("Sparkles", "M12 2L9.5 8.5 3 11l6.5 2.5L12 20l2.5-6.5L21 11l-6.5-2.5z")
    }
}
