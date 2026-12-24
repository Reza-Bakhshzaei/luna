
package com.luna.womenshealth.feature.pregnancy

import com.luna.womenshealth.data.local.entity.PregnancyProfile

data class PregnancyUiState(
    val profile: PregnancyProfile? = null,
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val error: String? = null,
    val gestationalWeeks: Long? = null,
    val gestationalDays: Int? = null,
    val daysUntilDueDate: Long? = null
) {
    val isActive: Boolean
        get() = profile?.isActive == true
}

enum class PregnancyError {
    FUTURE_START_DATE,
    UNKNOWN
}
