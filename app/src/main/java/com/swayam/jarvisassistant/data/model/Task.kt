package com.swayam.jarvisassistant.data.model

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.UUID

enum class FinalConfirmationResult {
    PENDING,
    COMPLETED,
    MISSED
}

enum class AutomationStatus {
    SCHEDULED,
    EXECUTED,
    FAILED,
    CANCELLED
}

enum class TaskStatus(val displayName: String, val colorHex: Long) {
    UPCOMING("Upcoming", 0xFF00B0FF),
    IN_PROGRESS("In Progress", 0xFF00E5FF),
    AWAITING_CONFIRMATION("Awaiting Response", 0xFFF59E0B),
    COMPLETED("Completed", 0xFF10B981),
    MISSED("Missed", 0xFFEF4444)
}

data class Task(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val subtitle: String = "",
    val date: LocalDate = LocalDate.now(),
    val startTime: LocalTime,
    val endTime: LocalTime,
    val category: TaskCategory,
    val isSelfTicked: Boolean = false,
    val finalResult: FinalConfirmationResult = FinalConfirmationResult.PENDING,
    val points: Int = 50,
    val isAutomation: Boolean = false,
    val automationStatus: AutomationStatus = AutomationStatus.SCHEDULED,
    val preReminderAnnounced: Boolean = false,
    val startAlertAnnounced: Boolean = false,
    val endAlertAnnounced: Boolean = false
) {
    val startTimeString: String
        get() = startTime.format(timeFormatter)

    val endTimeString: String
        get() = endTime.format(timeFormatter)

    val timeRangeDisplay: String
        get() = "$startTimeString – $endTimeString"

    val isFinalized: Boolean
        get() = finalResult != FinalConfirmationResult.PENDING

    val isCompleted: Boolean
        get() = finalResult == FinalConfirmationResult.COMPLETED

    val isMissed: Boolean
        get() = finalResult == FinalConfirmationResult.MISSED

    val isInProgress: Boolean
        get() = getStatus() == TaskStatus.IN_PROGRESS

    val isUpcoming: Boolean
        get() = getStatus() == TaskStatus.UPCOMING

    val isAwaitingConfirmation: Boolean
        get() = getStatus() == TaskStatus.AWAITING_CONFIRMATION

    fun getStatus(now: LocalDateTime = LocalDateTime.now()): TaskStatus {
        val startDateTime = LocalDateTime.of(date, startTime)
        val endDateTime = LocalDateTime.of(date, endTime)
        val timeoutDateTime = endDateTime.plusMinutes(10)

        return when {
            finalResult == FinalConfirmationResult.COMPLETED -> TaskStatus.COMPLETED
            finalResult == FinalConfirmationResult.MISSED -> TaskStatus.MISSED
            !now.isBefore(timeoutDateTime) -> TaskStatus.MISSED
            !now.isBefore(endDateTime) -> TaskStatus.AWAITING_CONFIRMATION
            now.isBefore(startDateTime) -> TaskStatus.UPCOMING
            else -> TaskStatus.IN_PROGRESS
        }
    }

    companion object {
        val timeFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("hh:mm a")
    }
}
