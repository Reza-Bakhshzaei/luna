
package com.luna.womenshealth.feature.pregnancy

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.luna.womenshealth.domain.repository.PregnancyRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

@HiltViewModel
class PregnancyViewModel @Inject constructor(
    private val repository: PregnancyRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PregnancyUiState())
    val uiState: StateFlow<PregnancyUiState> = _uiState.asStateFlow()

    init {
        observePregnancy()
    }

    private fun observePregnancy() {
        viewModelScope.launch {
            repository.observeProfile()
                .catch { exception ->
                    if (exception is CancellationException) throw exception
                    _uiState.value = PregnancyUiState(
                        isLoading = false,
                        error = PregnancyError.UNKNOWN.name
                    )
                }
                .collect { profile ->
                    _uiState.value = createUiState(
                        profile = profile,
                        isLoading = false
                    )
                }
        }
    }

    fun savePregnancy(lastMenstrualPeriod: LocalDate) {
        viewModelScope.launch {
            if (lastMenstrualPeriod.isAfter(LocalDate.now())) {
                _uiState.value = _uiState.value.copy(
                    error = PregnancyError.FUTURE_START_DATE.name
                )
                return@launch
            }

            _uiState.value = _uiState.value.copy(
                isSaving = true,
                error = null
            )

            try {
                repository.savePregnancy(lastMenstrualPeriod)
                _uiState.value = _uiState.value.copy(
                    isSaving = false
                )
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    error = PregnancyError.UNKNOWN.name
                )
            }
        }
    }

    fun setPregnancyActive(isActive: Boolean) {
        viewModelScope.launch {
            try {
                repository.setActive(isActive)
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = PregnancyError.UNKNOWN.name
                )
            }
        }
    }

    fun deletePregnancy() {
        viewModelScope.launch {
            try {
                repository.deletePregnancy()
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = PregnancyError.UNKNOWN.name
                )
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    private fun createUiState(
        profile: com.luna.womenshealth.data.local.entity.PregnancyProfile?,
        isLoading: Boolean
    ): PregnancyUiState {
        if (profile == null) {
            return PregnancyUiState(
                isLoading = isLoading
            )
        }

        val today = LocalDate.now()
        val elapsedDays = ChronoUnit.DAYS.between(
            profile.lastMenstrualPeriod,
            today
        ).coerceAtLeast(0)

        return PregnancyUiState(
            profile = profile,
            isLoading = isLoading,
            gestationalWeeks = elapsedDays / 7,
            gestationalDays = (elapsedDays % 7).toInt(),
            daysUntilDueDate = ChronoUnit.DAYS.between(
                today,
                profile.dueDate
            )
        )
    }
}
