
package com.luna.womenshealth.feature.cycle

import android.database.sqlite.SQLiteConstraintException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.luna.womenshealth.data.local.entity.CycleRecord
import com.luna.womenshealth.domain.repository.CycleRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import javax.inject.Inject

@HiltViewModel
class CycleViewModel @Inject constructor(
    private val repository: CycleRepository
) : ViewModel() {

    companion object {
        private const val MINIMUM_GAP_DAYS = 14
    }

    private val _uiState = MutableStateFlow(CycleUiState())

    val uiState: StateFlow<CycleUiState> = _uiState.asStateFlow()

    init {
        observeCycles()
    }

    private fun observeCycles() {
        viewModelScope.launch {
            repository.observeAllCycles()
                .catch { exception ->
                    if (exception is CancellationException) throw exception

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = CycleError.UNKNOWN
                        )
                    }
                }
                .collect { cycles ->
                    _uiState.update {
                        it.copy(
                            cycles = cycles,
                            isLoading = false
                        )
                    }
                }
        }
    }

    fun addCycle(
        startDate: LocalDate,
        endDate: LocalDate? = null,
        flowIntensity: Int? = null,
        note: String? = null
    ) {
        if (!validateCycle(startDate, endDate, flowIntensity)) return

        if (!validateMinimumGap(startDate, endDate)) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(isSaving = true, error = null)
            }

            try {
                repository.insertCycle(
                    CycleRecord(
                        startDate = startDate,
                        endDate = endDate,
                        flowIntensity = flowIntensity,
                        note = note?.trim()?.takeIf { it.isNotEmpty() }
                    )
                )
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: SQLiteConstraintException) {
                setError(CycleError.DUPLICATE_START_DATE)
            } catch (exception: Exception) {
                setError(CycleError.UNKNOWN)
            } finally {
                _uiState.update {
                    it.copy(isSaving = false)
                }
            }
        }
    }

    fun updateCycle(cycle: CycleRecord) {
        if (!validateCycle(
                cycle.startDate,
                cycle.endDate,
                cycle.flowIntensity
            )
        ) return

        if (!validateMinimumGap(
                startDate = cycle.startDate,
                endDate = cycle.endDate,
                editingCycleId = cycle.id
            )
        ) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(isSaving = true, error = null)
            }

            try {
                repository.updateCycle(cycle)
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: SQLiteConstraintException) {
                setError(CycleError.DUPLICATE_START_DATE)
            } catch (exception: Exception) {
                setError(CycleError.UNKNOWN)
            } finally {
                _uiState.update {
                    it.copy(isSaving = false)
                }
            }
        }
    }

    fun deleteCycle(cycle: CycleRecord) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isSaving = true, error = null)
            }

            try {
                repository.deleteCycle(cycle)
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                setError(CycleError.UNKNOWN)
            } finally {
                _uiState.update {
                    it.copy(isSaving = false)
                }
            }
        }
    }

    fun clearError() {
        _uiState.update {
            it.copy(error = null)
        }
    }

    private fun validateCycle(
        startDate: LocalDate,
        endDate: LocalDate?,
        flowIntensity: Int?
    ): Boolean {

        val error = when {
            endDate != null && endDate.isBefore(startDate) ->
                CycleError.INVALID_DATE_RANGE

            flowIntensity != null && flowIntensity !in 1..3 ->
                CycleError.INVALID_FLOW_INTENSITY

            else -> null
        }

        if (error != null) {
            setError(error)
            return false
        }

        return true
    }

    private fun validateMinimumGap(
        startDate: LocalDate,
        endDate: LocalDate?,
        editingCycleId: Long? = null
    ): Boolean {

        val existingCycles = _uiState.value.cycles
            .filter { it.id != editingCycleId }

        val candidate = CycleRecord(
            id = editingCycleId ?: 0L,
            startDate = startDate,
            endDate = endDate
        )

        val orderedCycles = (existingCycles + candidate)
            .sortedWith(
                compareBy<CycleRecord> { it.startDate }
                    .thenBy { it.id }
            )

        val candidateIndex = orderedCycles.indexOf(candidate)

        if (candidateIndex == -1) {
            setError(CycleError.UNKNOWN)
            return false
        }

        // Check the previous period against the candidate.
        if (candidateIndex > 0) {
            val previousCycle = orderedCycles[candidateIndex - 1]

            val previousEndDate = previousCycle.endDate

            if (previousEndDate == null) {
                setError(CycleError.MINIMUM_GAP_NOT_MET)
                return false
            }

            val gapDays = ChronoUnit.DAYS.between(
                previousEndDate,
                candidate.startDate
            )

            if (gapDays < MINIMUM_GAP_DAYS) {
                setError(CycleError.MINIMUM_GAP_NOT_MET)
                return false
            }
        }

        // Check the candidate against the next period.
        if (candidateIndex < orderedCycles.lastIndex) {
            val nextCycle = orderedCycles[candidateIndex + 1]

            val candidateEndDate = candidate.endDate

            if (candidateEndDate == null) {
                setError(CycleError.MINIMUM_GAP_NOT_MET)
                return false
            }

            val gapDays = ChronoUnit.DAYS.between(
                candidateEndDate,
                nextCycle.startDate
            )

            if (gapDays < MINIMUM_GAP_DAYS) {
                setError(CycleError.MINIMUM_GAP_NOT_MET)
                return false
            }
        }

        return true
    }

    private fun setError(error: CycleError) {
        _uiState.update {
            it.copy(error = error)
        }
    }
}
