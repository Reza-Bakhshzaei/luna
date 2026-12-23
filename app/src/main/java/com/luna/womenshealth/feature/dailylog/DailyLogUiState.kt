package com.luna.womenshealth.feature.dailylog

import com.luna.womenshealth.data.local.entity.DailyLog
import java.time.LocalDate

data class DailyLogUiState(
    val selectedDate: LocalDate = LocalDate.now(),
    val dailyLog: DailyLog? = null,
    val dailyLogs: List<DailyLog> = emptyList(),
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val error: DailyLogError? = null
)

enum class DailyLogError {
    INVALID_ENERGY_LEVEL,
    INVALID_SLEEP_QUALITY,
    INVALID_BLEEDING_INTENSITY,
    INVALID_MOOD,
    UNKNOWN
}