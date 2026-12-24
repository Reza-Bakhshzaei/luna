
package com.luna.womenshealth.feature.pregnancy

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class PregnancyAppointmentViewModel @Inject constructor(
    private val repository: PregnancyAppointmentRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        PregnancyAppointmentUiState()
    )

    val uiState: StateFlow<PregnancyAppointmentUiState> =
        _uiState.asStateFlow()

    init {
        observeAppointments()
    }

    private fun observeAppointments() {
        viewModelScope.launch {
            repository.observeAll()
                .catch {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = PregnancyAppointmentError.SAVE_FAILED
                        )
                    }
                }
                .collect { appointments ->
                    val today = LocalDate.now()

                    _uiState.update {
                        it.copy(
                            appointments = appointments,
                            upcomingAppointments = appointments.filter {
                                !it.date.isBefore(today)
                            },
                            pastAppointments = appointments.filter {
                                it.date.isBefore(today)
                            },
                            isLoading = false
                        )
                    }
                }
        }
    }

    fun addAppointment(
        title: String,
        description: String,
        date: LocalDate
    ) {
        val cleanTitle = title.trim()

        if (cleanTitle.isBlank()) {
            _uiState.update {
                it.copy(
                    error = PregnancyAppointmentError.EMPTY_TITLE
                )
            }
            return
        }

        if (date.isBefore(LocalDate.now())) {
            _uiState.update {
                it.copy(
                    error = PregnancyAppointmentError.INVALID_DATE
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSaving = true,
                    error = null
                )
            }

            try {
                repository.add(
                    PregnancyAppointment(
                        title = cleanTitle,
                        description = description.trim(),
                        date = date
                    )
                )

                _uiState.update {
                    it.copy(
                        isSaving = false,
                        error = null
                    )
                }
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        error = PregnancyAppointmentError.SAVE_FAILED
                    )
                }
            }
        }
    }

    fun deleteAppointment(appointment: PregnancyAppointment) {
        viewModelScope.launch {
            try {
                repository.delete(appointment)
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        error = PregnancyAppointmentError.DELETE_FAILED
                    )
                }
            }
        }
    }

    fun clearError() {
        _uiState.update {
            it.copy(error = null)
        }
    }
}
