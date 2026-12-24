package com.luna.womenshealth.feature.cycle

import java.time.LocalDate

/**
 * Calendar annotations backed by persisted pregnancy data.
 * All dates use Gregorian LocalDate.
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
    PREGNANCY_WEEK,
    PREGNANCY_MILESTONE,
    PREGNANCY_APPOINTMENT
}
