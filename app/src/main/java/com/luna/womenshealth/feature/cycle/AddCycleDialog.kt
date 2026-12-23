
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
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.luna.womenshealth.R
import com.luna.womenshealth.core.localization.AppLanguage
import com.luna.womenshealth.core.localization.LunaDateFormatter
import com.luna.womenshealth.data.local.entity.CycleRecord
import java.time.LocalDate

@Composable
fun AddCycleDialog(
    viewModel: CycleViewModel,
    onDismiss: () -> Unit,
    cycleToEdit: CycleRecord? = null
) {
    val state by viewModel.uiState.collectAsState()

    val context = LocalContext.current

    val language = remember(context) {
        AppLanguage.getLanguage(context)
    }

    var startDate by remember(cycleToEdit?.id) {
        mutableStateOf(
            cycleToEdit?.startDate ?: LocalDate.now()
        )
    }

    var endDate by remember(cycleToEdit?.id) {
        mutableStateOf(cycleToEdit?.endDate)
    }

    var hasEnded by remember(cycleToEdit?.id) {
        mutableStateOf(cycleToEdit?.endDate != null)
    }

    var flowIntensity by remember(cycleToEdit?.id) {
        mutableStateOf(cycleToEdit?.flowIntensity)
    }

    var note by remember(cycleToEdit?.id) {
        mutableStateOf(cycleToEdit?.note.orEmpty())
    }

    var showStartPicker by remember {
        mutableStateOf(false)
    }

    var showEndPicker by remember {
        mutableStateOf(false)
    }

    var saveStarted by remember {
        mutableStateOf(false)
    }

    // Close the dialog only after a successful save or update.
    LaunchedEffect(
        state.isSaving,
        state.error,
        state.cycles
    ) {
        if (state.isSaving) {
            saveStarted = true
        } else if (saveStarted) {
            saveStarted = false

            if (state.error == null) {
                onDismiss()
            }
        }
    }

    Dialog(
        onDismissRequest = {
            if (!state.isSaving) {
                viewModel.clearError()
                onDismiss()
            }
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

                // Title
                Text(
                    text = stringResource(
                        if (cycleToEdit == null) {
                            R.string.add_period_title
                        } else {
                            R.string.edit_period_title
                        }
                    ),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(Modifier.height(6.dp))

                Text(
                    text = stringResource(
                        if (cycleToEdit == null) {
                            R.string.add_period_description
                        } else {
                            R.string.edit_period_description
                        }
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(Modifier.height(22.dp))

                // Start date
                Text(
                    text = stringResource(R.string.start_date_label),
                    style = MaterialTheme.typography.titleSmall
                )

                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = LunaDateFormatter.format(
                        date = startDate,
                        language = language
                    ),
                    onValueChange = {},
                    readOnly = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    trailingIcon = {
                        TextButton(
                            onClick = {
                                showStartPicker = true
                            },
                            enabled = !state.isSaving
                        ) {
                            Text(
                                stringResource(R.string.change_date)
                            )
                        }
                    }
                )

                Spacer(Modifier.height(16.dp))

                // Period ended checkbox
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = hasEnded,
                        enabled = !state.isSaving,
                        onCheckedChange = { checked ->
                            hasEnded = checked

                            if (!checked) {
                                endDate = null
                            } else if (endDate == null) {
                                endDate = startDate
                            }
                        }
                    )

                    Text(
                        text = stringResource(R.string.period_has_ended),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                // End date
                if (hasEnded) {
                    Spacer(Modifier.height(10.dp))

                    Text(
                        text = stringResource(R.string.end_date_label),
                        style = MaterialTheme.typography.titleSmall
                    )

                    Spacer(Modifier.height(8.dp))

                    OutlinedTextField(
                        value = endDate?.let {
                            LunaDateFormatter.format(
                                date = it,
                                language = language
                            )
                        }.orEmpty(),
                        onValueChange = {},
                        readOnly = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        trailingIcon = {
                            TextButton(
                                onClick = {
                                    showEndPicker = true
                                },
                                enabled = !state.isSaving
                            ) {
                                Text(
                                    stringResource(R.string.change_date)
                                )
                            }
                        }
                    )
                }

                Spacer(Modifier.height(20.dp))

                // Flow intensity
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
                        1 to stringResource(R.string.flow_light),
                        2 to stringResource(R.string.flow_medium),
                        3 to stringResource(R.string.flow_heavy)
                    ).forEach { (value, label) ->
                        FilterChip(
                            selected = flowIntensity == value,
                            enabled = !state.isSaving,
                            onClick = {
                                flowIntensity =
                                    if (flowIntensity == value) {
                                        null
                                    } else {
                                        value
                                    }
                            },
                            label = {
                                Text(label)
                            }
                        )
                    }
                }

                Spacer(Modifier.height(18.dp))

                // Optional note
                Text(
                    text = stringResource(R.string.note_optional),
                    style = MaterialTheme.typography.titleSmall
                )

                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = note,
                    onValueChange = {
                        note = it
                    },
                    enabled = !state.isSaving,
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(14.dp),
                    placeholder = {
                        Text(
                            stringResource(R.string.note_hint)
                        )
                    }
                )

                // Error message
                state.error?.let { error ->
                    Spacer(Modifier.height(12.dp))

                    Text(
                        text = cycleErrorText(error),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Spacer(Modifier.height(22.dp))

                // Actions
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
                        Text(
                            stringResource(R.string.cancel)
                        )
                    }

                    Button(
                        onClick = {
                            val finalEndDate =
                                if (hasEnded) endDate else null

                            val finalNote =
                                note.trim().ifBlank { null }

                            viewModel.clearError()

                            if (cycleToEdit == null) {
                                viewModel.addCycle(
                                    startDate = startDate,
                                    endDate = finalEndDate,
                                    flowIntensity = flowIntensity,
                                    note = finalNote
                                )
                            } else {
                                viewModel.updateCycle(
                                    cycleToEdit.copy(
                                        startDate = startDate,
                                        endDate = finalEndDate,
                                        flowIntensity = flowIntensity,
                                        note = finalNote
                                    )
                                )
                            }
                        },
                        enabled = !state.isSaving,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = when {
                                state.isSaving ->
                                    stringResource(R.string.saving)

                                cycleToEdit == null ->
                                    stringResource(R.string.save_period)

                                else ->
                                    stringResource(R.string.update_period)
                            }
                        )
                    }
                }
            }
        }
    }

    // Start date picker
    if (showStartPicker) {
        LunaDatePickerDialog(
            initialDate = startDate,
            language = language,
            title = stringResource(R.string.start_date_label),
            maxDate = LocalDate.now(),
            onDateSelected = { selectedDate ->
                startDate = selectedDate

                if (endDate != null && endDate!!.isBefore(selectedDate)) {
                    endDate = selectedDate
                }

                showStartPicker = false
            },
            onDismiss = {
                showStartPicker = false
            }
        )
    }

    // End date picker
    if (showEndPicker) {
        LunaDatePickerDialog(
            initialDate = endDate ?: startDate,
            language = language,
            title = stringResource(R.string.end_date_label),
            minDate = startDate,
            maxDate = LocalDate.now(),
            onDateSelected = { selectedDate ->
                endDate = selectedDate
                showEndPicker = false
            },
            onDismiss = {
                showEndPicker = false
            }
        )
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

        CycleError.MINIMUM_GAP_NOT_MET ->
            stringResource(R.string.error_minimum_gap_not_met)
    }
}
