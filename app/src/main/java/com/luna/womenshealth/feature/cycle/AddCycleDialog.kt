package com.luna.womenshealth.feature.cycle

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.luna.womenshealth.data.local.entity.CycleRecord
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale
import androidx.compose.ui.res.stringResource
import com.luna.womenshealth.R


@Composable
fun AddCycleDialog(
    viewModel: CycleViewModel,
    onDismiss: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val initialCount = remember { state.cycles.size }

    var startDate by remember { mutableStateOf(LocalDate.now()) }
    var endDate by remember { mutableStateOf<LocalDate?>(null) }
    var hasEnded by remember { mutableStateOf(false) }
    var flowIntensity by remember { mutableStateOf<Int?>(null) }
    var note by remember { mutableStateOf("") }

    var showStartPicker by remember { mutableStateOf(false) }
    var showEndPicker by remember { mutableStateOf(false) }

    val formatter = remember {
        DateTimeFormatter
            .ofLocalizedDate(FormatStyle.MEDIUM)
            .withLocale(Locale.getDefault())
    }

    // Close only after Room emits the newly saved record.
    LaunchedEffect(state.cycles.size) {
        if (state.cycles.size > initialCount) {
            onDismiss()
        }
    }

    Dialog(
        onDismissRequest = {
            if (!state.isSaving) onDismiss()
        },
        properties = DialogProperties(
            usePlatformDefaultWidth = false
        )
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(22.dp)
            ) {
                Text(
                    text = stringResource(R.string.add_period_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(Modifier.height(6.dp))

                Text(
                    text = stringResource(R.string.add_period_description),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(Modifier.height(22.dp))

                Text(
                    text = stringResource(R.string.start_date_label),
                    style = MaterialTheme.typography.titleSmall
                )

                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = startDate.format(formatter),
                    onValueChange = {},
                    readOnly = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    trailingIcon = {
                        TextButton(onClick = {
                            showStartPicker = true
                        }) {
                            Text(stringResource(R.string.change_date))
                        }
                    }
                )

                Spacer(Modifier.height(16.dp))

                Row(
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                ) {
                    androidx.compose.material3.Checkbox(
                        checked = hasEnded,
                        onCheckedChange = { checked ->
                            hasEnded = checked
                            if (!checked) endDate = null
                            else if (endDate == null) endDate = startDate
                        }
                    )

                    Text(
                        text = stringResource(R.string.period_has_ended),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                if (hasEnded) {
                    Spacer(Modifier.height(10.dp))

                    Text(
                        text = stringResource(R.string.end_date_label),
                        style = MaterialTheme.typography.titleSmall
                    )

                    Spacer(Modifier.height(8.dp))

                    OutlinedTextField(
                        value = endDate?.format(formatter).orEmpty(),
                        onValueChange = {},
                        readOnly = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        trailingIcon = {
                            TextButton(onClick = {
                                showEndPicker = true
                            }) {
                                Text(stringResource(R.string.change_date))
                            }
                        }
                    )
                }

                Spacer(Modifier.height(20.dp))

                Text(
                    text = stringResource(R.string.flow_intensity_label),
                    style = MaterialTheme.typography.titleSmall
                )

                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        1 to "Light",
                        2 to "Medium",
                        3 to "Heavy"
                    ).forEach { (value, label) ->
                        FilterChip(
                            selected = flowIntensity == value,
                            onClick = {
                                flowIntensity =
                                    if (flowIntensity == value) null else value
                            },
                            label = { Text(label) }
                        )
                    }
                }

                Spacer(Modifier.height(18.dp))

                Text(
                    text = stringResource(R.string.note_optional),
                    style = MaterialTheme.typography.titleSmall
                )

                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(14.dp),
                    placeholder = {
                        Text(stringResource(R.string.note_hint))
                    }
                )

                state.error?.let { error ->
                    Spacer(Modifier.height(12.dp))

                    Text(
                        text = cycleErrorText(error),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Spacer(Modifier.height(22.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TextButton(
                        onClick = {
                            viewModel.clearError()
                            onDismiss()
                        },
                        enabled = !state.isSaving
                    ) {
                        Text(stringResource(R.string.cancel))
                    }

                    Button(
                        onClick = {
                            viewModel.addCycle(
                                startDate = startDate,
                                endDate = if (hasEnded) endDate else null,
                                flowIntensity = flowIntensity,
                                note = note.trim().ifBlank { null }
                            )
                        },
                        enabled = !state.isSaving,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            if (state.isSaving) stringResource(R.string.saving) else stringResource(R.string.save_period)
                        )
                    }
                }
            }
        }
    }

    if (showStartPicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = startDate
                .atStartOfDay(ZoneOffset.UTC)
                .toInstant()
                .toEpochMilli()
        )

        DatePickerDialog(
            onDismissRequest = { showStartPicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { millis ->
                            startDate = Instant.ofEpochMilli(millis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()

                            if (endDate != null && endDate!! < startDate) {
                                endDate = startDate
                            }
                        }
                        showStartPicker = false
                    }
                ) {
                    Text(stringResource(R.string.select_date))
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showStartPicker = false
                }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }

    if (showEndPicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = (endDate ?: startDate)
                .atStartOfDay(ZoneOffset.UTC)
                .toInstant()
                .toEpochMilli()
        )

        DatePickerDialog(
            onDismissRequest = { showEndPicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { millis ->
                            endDate = Instant.ofEpochMilli(millis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                        }
                        showEndPicker = false
                    }
                ) {
                    Text(stringResource(R.string.select_date))
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showEndPicker = false
                }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}

@Composable
private fun cycleErrorText(error: CycleError): String {
    return when (error) {
        CycleError.INVALID_DATE_RANGE ->
            stringResource(R.string.error_invalid_date_range)

        CycleError.INVALID_FLOW_INTENSITY ->
            stringResource(R.string.error_invalid_flow_intensity)

        CycleError.DUPLICATE_START_DATE ->
            stringResource(R.string.error_duplicate_start_date)

        CycleError.RECORD_NOT_FOUND ->
            stringResource(R.string.error_record_not_found)

        CycleError.UNKNOWN ->
            stringResource(R.string.error_unknown)
    }
}