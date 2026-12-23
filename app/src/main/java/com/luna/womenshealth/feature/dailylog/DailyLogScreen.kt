
package com.luna.womenshealth.feature.dailylog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.luna.womenshealth.R
import com.luna.womenshealth.core.localization.LunaDateFormatter
import com.luna.womenshealth.feature.cycle.LunaDatePickerDialog
import androidx.compose.foundation.clickable
import androidx.compose.ui.text.style.TextOverflow

@Composable
fun DailyLogScreen(
    viewModel: DailyLogViewModel,
    language: String
) {
    val state by viewModel.uiState.collectAsState()

    var bleedingIntensity by remember {
        mutableStateOf<String?>(null)
    }

    var selectedSymptoms by remember {
        mutableStateOf<Set<String>>(emptySet())
    }

    var mood by remember {
        mutableStateOf<String?>(null)
    }

    var energyLevel by remember {
        mutableStateOf(3)
    }

    var sleepQuality by remember {
        mutableStateOf(3)
    }

    var note by remember {
        mutableStateOf("")
    }

    var showDatePicker by remember {
        mutableStateOf(false)
    }

    var showDeleteConfirmation by remember {
        mutableStateOf(false)
    }

    // Load the selected day's saved information.
    LaunchedEffect(state.selectedDate, state.dailyLog) {
        val log = state.dailyLog

        bleedingIntensity = log?.bleedingIntensity

        selectedSymptoms = log?.symptoms
            ?.split(",")
            ?.filter { it.isNotBlank() }
            ?.toSet()
            ?: emptySet()

        mood = log?.mood
        energyLevel = log?.energyLevel ?: 3
        sleepQuality = log?.sleepQuality ?: 3
        note = log?.note.orEmpty()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        // Header
        Column(
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = stringResource(R.string.daily_log_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )

            Text(
                text = stringResource(R.string.daily_log_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        LogSection(
            title = stringResource(R.string.daily_log_calendar_title),
            subtitle = stringResource(R.string.daily_log_calendar_subtitle)
        ) {
            DailyLogCalendar(
                selectedDate = state.selectedDate,
                loggedDates = state.dailyLogs.map { it.date }.toSet(),
                language = language,
                onDateSelected = { date ->
                    viewModel.selectDate(date)
                }
            )
        }

        // Daily history
        LogSection(
            title = stringResource(R.string.daily_log_history_title),
            subtitle = stringResource(R.string.daily_log_history_subtitle)
        ) {
            if (state.dailyLogs.isEmpty()) {
                Text(
                    text = stringResource(R.string.daily_log_history_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    state.dailyLogs
                        .sortedByDescending { it.date }
                        .take(10)
                        .forEach { log ->

                            val isSelected = log.date == state.selectedDate

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        viewModel.selectDate(log.date)
                                    },
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) {
                                        MaterialTheme.colorScheme.primaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant
                                    }
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = LunaDateFormatter.format(
                                            log.date,
                                            language
                                        ),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )

                                    val symptomCount = log.symptoms
                                        .split(",")
                                        .count { it.isNotBlank() }

                                    Text(
                                        text = stringResource(
                                            R.string.daily_log_history_summary,
                                            symptomCount
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    if (!log.note.isNullOrBlank()) {
                                        Text(
                                            text = log.note,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                }
            }
        }

        // Date selection
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = stringResource(R.string.daily_log_date),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Text(
                        text = LunaDateFormatter.format(
                            state.selectedDate,
                            language
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                OutlinedButton(
                    onClick = {
                        showDatePicker = true
                    }
                ) {
                    Text(
                        text = stringResource(
                            R.string.daily_log_change_date
                        )
                    )
                }
            }
        }

        if (state.isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        } else {

            // Bleeding intensity
            LogSection(
                title = stringResource(R.string.daily_log_bleeding_title),
                subtitle = stringResource(R.string.daily_log_bleeding_subtitle)
            ) {
                val options = listOf(
                    "NONE" to R.string.daily_log_none,
                    "LIGHT" to R.string.daily_log_light,
                    "MEDIUM" to R.string.daily_log_medium,
                    "HEAVY" to R.string.daily_log_heavy
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    options.forEach { (value, labelRes) ->
                        FilterChip(
                            selected = bleedingIntensity == value,
                            onClick = {
                                bleedingIntensity = value
                            },
                            label = {
                                Text(stringResource(labelRes))
                            }
                        )
                    }
                }
            }

            // Physical symptoms
            LogSection(
                title = stringResource(R.string.daily_log_symptoms_title),
                subtitle = stringResource(R.string.daily_log_symptoms_subtitle)
            ) {
                val options = listOf(
                    "CRAMPS" to R.string.daily_log_cramps,
                    "BACK_PAIN" to R.string.daily_log_back_pain,
                    "HEADACHE" to R.string.daily_log_headache,
                    "BLOATING" to R.string.daily_log_bloating,
                    "BREAST_TENDERNESS" to R.string.daily_log_breast_tenderness,
                    "FATIGUE" to R.string.daily_log_fatigue,
                    "ACNE" to R.string.daily_log_acne
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    options.forEach { (value, labelRes) ->
                        FilterChip(
                            selected = value in selectedSymptoms,
                            onClick = {
                                selectedSymptoms =
                                    if (value in selectedSymptoms) {
                                        selectedSymptoms - value
                                    } else {
                                        selectedSymptoms + value
                                    }
                            },
                            label = {
                                Text(stringResource(labelRes))
                            }
                        )
                    }
                }
            }

            // Mood
            LogSection(
                title = stringResource(R.string.daily_log_mood_title),
                subtitle = stringResource(R.string.daily_log_mood_subtitle)
            ) {
                val options = listOf(
                    "HAPPY" to R.string.daily_log_happy,
                    "CALM" to R.string.daily_log_calm,
                    "ANXIOUS" to R.string.daily_log_anxious,
                    "SAD" to R.string.daily_log_sad,
                    "IRRITABLE" to R.string.daily_log_irritable
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    options.forEach { (value, labelRes) ->
                        FilterChip(
                            selected = mood == value,
                            onClick = {
                                mood = if (mood == value) null else value
                            },
                            label = {
                                Text(stringResource(labelRes))
                            }
                        )
                    }
                }
            }

            // Energy
            LogSection(
                title = stringResource(R.string.daily_log_energy_title),
                subtitle = stringResource(R.string.daily_log_energy_subtitle)
            ) {
                RatingSelector(
                    value = energyLevel,
                    onValueChange = {
                        energyLevel = it
                    }
                )
            }

            // Sleep quality
            LogSection(
                title = stringResource(R.string.daily_log_sleep_title),
                subtitle = stringResource(R.string.daily_log_sleep_subtitle)
            ) {
                RatingSelector(
                    value = sleepQuality,
                    onValueChange = {
                        sleepQuality = it
                    }
                )
            }

            // Notes
            LogSection(
                title = stringResource(R.string.daily_log_notes_title),
                subtitle = stringResource(R.string.daily_log_notes_subtitle)
            ) {
                OutlinedTextField(
                    value = note,
                    onValueChange = {
                        note = it
                    },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    placeholder = {
                        Text(
                            stringResource(R.string.daily_log_notes_hint)
                        )
                    }
                )
            }

            // Error
            state.error?.let { error ->
                val errorMessage = when (error) {
                    DailyLogError.INVALID_ENERGY_LEVEL ->
                        R.string.daily_log_error_energy

                    DailyLogError.INVALID_SLEEP_QUALITY ->
                        R.string.daily_log_error_sleep

                    DailyLogError.INVALID_BLEEDING_INTENSITY ->
                        R.string.daily_log_error_bleeding

                    DailyLogError.INVALID_MOOD ->
                        R.string.daily_log_error_mood

                    DailyLogError.UNKNOWN ->
                        R.string.daily_log_error_unknown
                }

                Text(
                    text = stringResource(errorMessage),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            // Save
            Button(
                onClick = {
                    viewModel.saveDailyLog(
                        bleedingIntensity = bleedingIntensity,
                        symptoms = selectedSymptoms,
                        mood = mood,
                        energyLevel = energyLevel,
                        sleepQuality = sleepQuality,
                        note = note
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                enabled = !state.isSaving
            ) {
                if (state.isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.height(22.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        stringResource(R.string.daily_log_save)
                    )
                }
            }

            // Delete
            if (state.dailyLog != null) {
                TextButton(
                    onClick = {
                        showDeleteConfirmation = true
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = stringResource(R.string.daily_log_delete),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }

    // Date picker
    if (showDatePicker) {
        LunaDatePickerDialog(
            initialDate = state.selectedDate,
            language = language,
            title = stringResource(R.string.daily_log_select_date),
            onDateSelected = { date ->
                viewModel.selectDate(date)
                showDatePicker = false
            },
            onDismiss = {
                showDatePicker = false
            }
        )
    }

    // Delete confirmation
    if (showDeleteConfirmation) {
        AlertDialog(
            onDismissRequest = {
                showDeleteConfirmation = false
            },
            title = {
                Text(
                    stringResource(R.string.daily_log_delete_title)
                )
            },
            text = {
                Text(
                    stringResource(
                        R.string.daily_log_delete_confirmation
                    )
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteDailyLog()
                        showDeleteConfirmation = false
                    }
                ) {
                    Text(
                        text = stringResource(R.string.daily_log_delete),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirmation = false
                    }
                ) {
                    Text(
                        stringResource(R.string.daily_log_cancel)
                    )
                }
            }
        )
    }
}

@Composable
private fun LogSection(
    title: String,
    subtitle: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            content()
        }
    }
}

@Composable
private fun RatingSelector(
    value: Int,
    onValueChange: (Int) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.daily_log_low),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = stringResource(R.string.daily_log_high),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Slider(
            value = value.toFloat(),
            onValueChange = {
                onValueChange(it.toInt().coerceIn(1, 5))
            },
            valueRange = 1f..5f,
            steps = 3
        )

        Text(
            text = stringResource(
                R.string.daily_log_selected_rating,
                value
            ),
            modifier = Modifier.align(Alignment.CenterHorizontally),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary
        )
    }
}
