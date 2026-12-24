
package com.luna.womenshealth.feature.pregnancy

import com.luna.womenshealth.data.local.entity.PregnancyAppointment


data class PregnancyAppointmentUiState(
    val appointments: List<PregnancyAppointment> = emptyList(),
    val upcomingAppointments: List<PregnancyAppointment> = emptyList(),
    val pastAppointments: List<PregnancyAppointment> = emptyList(),
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val saveSuccess: Boolean = false,
    val error: PregnancyAppointmentError? = null
)

enum class PregnancyAppointmentError {
    EMPTY_TITLE,
    INVALID_DATE,
    SAVE_FAILED,
    DELETE_FAILED
}
