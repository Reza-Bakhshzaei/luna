package com.luna.womenshealth.feature.cycle

import com.luna.womenshealth.data.local.entity.CycleRecord

data class CycleUiState(
    val cycles: List<CycleRecord> = emptyList(),
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val error: CycleError? = null
)

enum class CycleError {
    INVALID_DATE_RANGE,
    INVALID_FLOW_INTENSITY,
    DUPLICATE_START_DATE,
    RECORD_NOT_FOUND,
    UNKNOWN,
    MINIMUM_GAP_NOT_MET
}