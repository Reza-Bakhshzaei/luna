
package com.luna.womenshealth.feature.pregnancy

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.luna.womenshealth.R
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun PregnancyAppointmentsScreen(
    viewModel: PregnancyAppointmentViewModel,
    language: String,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }
    var showPastAppointments by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text(
                    text = stringResource(R.string.pregnancy_appointments_title),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(Modifier.height(6.dp))

                Text(
                    text = stringResource(R.string.pregnancy_appointments_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(18.dp)
                ) {
                    Text(
                        text = stringResource(R.string.pregnancy_appointments_upcoming_count),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(Modifier.height(6.dp))

                    Text(
                        text = state.upcomingAppointments.size.toString(),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        item {
            Button(
                onClick = { showAddDialog = true },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(stringResource(R.string.pregnancy_appointment_add))
            }
        }

        item {
            Text(
                text = stringResource(R.string.pregnancy_appointments_upcoming),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }

        if (state.isLoading) {
            item {
                Text(
                    text = stringResource(R.string.pregnancy_appointments_loading),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else if (state.upcomingAppointments.isEmpty()) {
            item {
                EmptyAppointmentsCard(
                    message = stringResource(
                        R.string.pregnancy_appointments_empty_upcoming
                    )
                )
            }
        } else {
            items(
                items = state.upcomingAppointments,
                key = { it.id }
            ) { appointment ->
                AppointmentCard(
                    appointment = appointment,
                    language = language,
                    onDelete = {
                        viewModel.deleteAppointment(appointment)
                    }
                )
            }
        }

        item {
            OutlinedButton(
                onClick = {
                    showPastAppointments = !showPastAppointments
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    text = stringResource(
                        if (showPastAppointments) {
                            R.string.pregnancy_appointments_hide_past
                        } else {
                            R.string.pregnancy_appointments_show_past
                        }
                    )
                )
            }
        }

        if (showPastAppointments) {
            if (state.pastAppointments.isEmpty()) {
                item {
                    EmptyAppointmentsCard(
                        message = stringResource(
                            R.string.pregnancy_appointments_empty_past
                        )
                    )
                }
            } else {
                items(
                    items = state.pastAppointments,
                    key = { it.id }
                ) { appointment ->
                    AppointmentCard(
                        appointment = appointment,
                        language = language,
                        onDelete = {
                            viewModel.deleteAppointment(appointment)
                        }
                    )
                }
            }
        }

        item {
            state.error?.let { error ->
                Text(
                    text = stringResource(
                        when (error) {
                            PregnancyAppointmentError.EMPTY_TITLE ->
                                R.string.pregnancy_appointment_error_title

                            PregnancyAppointmentError.INVALID_DATE ->
                                R.string.pregnancy_appointment_error_date

                            PregnancyAppointmentError.SAVE_FAILED ->
                                R.string.pregnancy_appointment_error_save

                            PregnancyAppointmentError.DELETE_FAILED ->
                                R.string.pregnancy_appointment_error_delete
                        }
                    ),
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }

    if (showAddDialog) {
        AddAppointmentDialog(
            isSaving = state.isSaving,
            onDismiss = {
                if (!state.isSaving) showAddDialog = false
            },
            onSave = { title, description, date ->
                viewModel.addAppointment(title, description, date)
                if (title.isNotBlank() && !date.isBefore(LocalDate.now())) {
                    showAddDialog = false
                }
            }
        )
    }
}

@Composable
private fun AppointmentCard(
    appointment: PregnancyAppointment,
    language: String,
    onDelete: () -> Unit
) {
    var showDeleteDialog by remember { mutableStateOf(false) }

    val locale = if (language == "fa") {
        Locale.forLanguageTag("fa")
    } else {
        Locale.ENGLISH
    }

    val formatter = remember(language) {
        DateTimeFormatter.ofPattern(
            if (language == "fa") "yyyy/MM/dd" else "MMM dd, yyyy",
            locale
        )
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = appointment.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = appointment.date.format(formatter),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )

            if (appointment.description.isNotBlank()) {
                Text(
                    text = appointment.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = { showDeleteDialog = true }) {
                    Text(stringResource(R.string.pregnancy_appointment_delete))
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = {
                Text(stringResource(R.string.pregnancy_appointment_delete_title))
            },
            text = {
                Text(stringResource(R.string.pregnancy_appointment_delete_message))
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onDelete()
                    }
                ) {
                    Text(stringResource(R.string.pregnancy_appointment_delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(stringResource(R.string.pregnancy_action_cancel))
                }
            }
        )
    }
}

@Composable
private fun EmptyAppointmentsCard(message: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Text(
            text = message,
            modifier = Modifier.padding(18.dp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun AddAppointmentDialog(
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSave: (String, String, LocalDate) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var showDatePicker by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(stringResource(R.string.pregnancy_appointment_add_title))
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = {
                        Text(stringResource(R.string.pregnancy_appointment_title_label))
                    },
                    singleLine = true
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = {
                        Text(stringResource(R.string.pregnancy_appointment_description_label))
                    },
                    minLines = 2,
                    maxLines = 4
                )

                Text(
                    text = stringResource(
                        R.string.pregnancy_appointment_selected_date,
                        selectedDate.toString()
                    ),
                    style = MaterialTheme.typography.bodyMedium
                )

                FilledTonalButton(
                    onClick = { showDatePicker = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.pregnancy_appointment_choose_date))
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = title.isNotBlank() && !isSaving,
                onClick = {
                    onSave(title, description, selectedDate)
                }
            ) {
                Text(
                    stringResource(
                        if (isSaving) R.string.pregnancy_saving
                        else R.string.pregnancy_action_save
                    )
                )
            }
        },
        dismissButton = {
            TextButton(
                enabled = !isSaving,
                onClick = onDismiss
            ) {
                Text(stringResource(R.string.pregnancy_action_cancel))
            }
        }
    )

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = selectedDate
                .atStartOfDay(ZoneOffset.UTC)
                .toInstant()
                .toEpochMilli()
        )

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { millis ->
                            selectedDate = Instant.ofEpochMilli(millis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                        }
                        showDatePicker = false
                    }
                ) {
                    Text(stringResource(R.string.pregnancy_action_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(stringResource(R.string.pregnancy_action_cancel))
                }
            }
        ) {
            DatePicker(
                state = pickerState,
                showModeToggle = false
            )
        }
    }
}
