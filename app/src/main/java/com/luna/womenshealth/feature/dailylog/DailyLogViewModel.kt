
package com.luna.womenshealth.feature.dailylog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.luna.womenshealth.data.local.entity.DailyLog
import com.luna.womenshealth.domain.repository.DailyLogRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class DailyLogViewModel @Inject constructor(
    private val repository: DailyLogRepository
) : ViewModel() {

    private val selectedDate = MutableStateFlow(LocalDate.now())

    private val _uiState = MutableStateFlow(DailyLogUiState())

    val uiState = _uiState.asStateFlow()

    init {
        observeSelectedDate()
        observeAllDailyLogs()
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun observeSelectedDate() {
        viewModelScope.launch {
            selectedDate
                .flatMapLatest { date ->
                    repository.observeDailyLog(date)
                        .map { log -> date to log }
                }
                .onEach { (date, log) ->
                    _uiState.update {
                        it.copy(
                            selectedDate = date,
                            dailyLog = log,
                            isLoading = false
                        )
                    }
                }
                .collect { }
        }
    }

    private fun observeAllDailyLogs() {
        viewModelScope.launch {
            repository.observeAllDailyLogs()
                .collect { logs ->
                    _uiState.update {
                        it.copy(dailyLogs = logs)
                    }
                }
        }
    }

    fun selectDate(date: LocalDate) {
        if (selectedDate.value == date) return

        selectedDate.value = date

        _uiState.update {
            it.copy(
                selectedDate = date,
                dailyLog = null,
                isLoading = true,
                error = null
            )
        }
    }

    fun saveDailyLog(
        bleedingIntensity: String?,
        symptoms: Set<String>,
        mood: String?,
        energyLevel: Int?,
        sleepQuality: Int?,
        note: String?
    ) {
        val error = validate(
            bleedingIntensity = bleedingIntensity,
            mood = mood,
            energyLevel = energyLevel,
            sleepQuality = sleepQuality
        )

        if (error != null) {
            _uiState.update {
                it.copy(error = error)
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(isSaving = true, error = null)
            }

            try {
                val date = selectedDate.value
                val existingLog = repository.getDailyLog(date)

                val log = DailyLog(
                    date = date,
                    bleedingIntensity = bleedingIntensity,
                    symptoms = symptoms
                        .map { it.trim() }
                        .filter { it.isNotEmpty() }
                        .distinct()
                        .sorted()
                        .joinToString(","),
                    mood = mood,
                    energyLevel = energyLevel,
                    sleepQuality = sleepQuality,
                    note = note?.trim()?.takeIf { it.isNotEmpty() },
                    createdAt = existingLog?.createdAt
                        ?: System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis()
                )

                repository.saveDailyLog(log)

            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(error = DailyLogError.UNKNOWN)
                }
            } finally {
                _uiState.update {
                    it.copy(isSaving = false)
                }
            }
        }
    }

    fun deleteDailyLog() {
        viewModelScope.launch {
            val log = _uiState.value.dailyLog ?: return@launch

            _uiState.update {
                it.copy(isSaving = true, error = null)
            }

            try {
                repository.deleteDailyLog(log)
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(error = DailyLogError.UNKNOWN)
                }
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

    private fun validate(
        bleedingIntensity: String?,
        mood: String?,
        energyLevel: Int?,
        sleepQuality: Int?
    ): DailyLogError? {

        val validBleedingIntensities = setOf(
            "NONE",
            "LIGHT",
            "MEDIUM",
            "HEAVY"
        )

        val validMoods = setOf(
            "HAPPY",
            "CALM",
            "ANXIOUS",
            "SAD",
            "IRRITABLE"
        )

        if (
            bleedingIntensity != null &&
            bleedingIntensity !in validBleedingIntensities
        ) {
            return DailyLogError.INVALID_BLEEDING_INTENSITY
        }

        if (mood != null && mood !in validMoods) {
            return DailyLogError.INVALID_MOOD
        }

        if (energyLevel != null && energyLevel !in 1..5) {
            return DailyLogError.INVALID_ENERGY_LEVEL
        }

        if (sleepQuality != null && sleepQuality !in 1..5) {
            return DailyLogError.INVALID_SLEEP_QUALITY
        }

        return null
    }
}
