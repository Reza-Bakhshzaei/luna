package com.luna.womenshealth.feature.cycle

import java.time.LocalDate

/**
 * A unified event model used by the main Luna calendar.
 * All dates are stored as Gregorian LocalDate.
 */
data class CalendarEvent(
    val id: String,
    val date: LocalDate,
    val endDate: LocalDate = date,
    val type: CalendarEventType,
    val title: String? = null,
    val description: String? = null,
    val isEstimated: Boolean = false
) {
    fun containsDate(target: LocalDate): Boolean =
        !target.isBefore(date) && !target.isAfter(endDate)
}

enum class CalendarEventType {
    PERIOD,
    PREDICTED_PERIOD,
    FERTILE_WINDOW,
    OVULATION,
    PREGNANCY_WEEK,
    PREGNANCY_MILESTONE,
    PREGNANCY_APPOINTMENT,
    REMINDER,
    DAILY_LOG
}