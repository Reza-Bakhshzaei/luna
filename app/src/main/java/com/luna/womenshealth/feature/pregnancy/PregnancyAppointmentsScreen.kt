package com.luna.womenshealth.feature.pregnancy

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.luna.womenshealth.R
import com.luna.womenshealth.data.local.entity.PregnancyAppointment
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

    var showAddDialog by remember {
        mutableStateOf(false)
    }

    var showPastAppointments by remember {
        mutableStateOf(false)
    }

    var editingAppointment by remember {
        mutableStateOf<PregnancyAppointment?>(null)
    }

    val context = LocalContext.current

    val notificationPermissionLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission(),
            onResult = { }
        )

    val openAddAppointmentDialog = {
        editingAppointment = null

        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermissionLauncher.launch(
                Manifest.permission.POST_NOTIFICATIONS
            )
        }

        showAddDialog = true
    }

    // بستن فرم فقط پس از ذخیره موفق
    LaunchedEffect(state.saveSuccess) {
        if (state.saveSuccess) {
            showAddDialog = false
            editingAppointment = null
            viewModel.consumeSaveSuccess()
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text(
                    text = stringResource(
                        R.string.pregnancy_appointments_title
                    ),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(Modifier.height(6.dp))

                Text(
                    text = stringResource(
                        R.string.pregnancy_appointments_subtitle
                    ),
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
                        text = stringResource(
                            R.string.pregnancy_appointments_upcoming_count
                        ),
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
            androidx.compose.material3.Button(
                onClick = {
                    openAddAppointmentDialog()
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    stringResource(R.string.pregnancy_appointment_add)
                )
            }
        }

        item {
            Text(
                text = stringResource(
                    R.string.pregnancy_appointments_upcoming
                ),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }

        if (state.isLoading) {
            item {
                Text(
                    text = stringResource(
                        R.string.pregnancy_appointments_loading
                    ),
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
                    onEdit = {
                        editingAppointment = appointment
                        showAddDialog = true
                    },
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
                        onEdit = {
                            editingAppointment = appointment
                            showAddDialog = true
                        },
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
            appointment = editingAppointment,
            language = language,
            isSaving = state.isSaving,
            onDismiss = {
                if (!state.isSaving) {
                    showAddDialog = false
                    editingAppointment = null
                }
            },
            onSave = { title, description, date ->
                val appointment = editingAppointment

                if (appointment == null) {
                    viewModel.addAppointment(
                        title = title,
                        description = description,
                        date = date
                    )
                } else {
                    viewModel.updateAppointment(
                        appointment = appointment,
                        title = title,
                        description = description,
                        date = date
                    )
                }
            }
        )
    }
}

@Composable
private fun AppointmentCard(
    appointment: PregnancyAppointment,
    language: String,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var showDeleteDialog by remember {
        mutableStateOf(false)
    }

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
        elevation = CardDefaults.cardElevation(
            defaultElevation = 1.dp
        )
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
                TextButton(
                    onClick = onEdit
                ) {
                    Text(
                        stringResource(
                            R.string.pregnancy_appointment_edit
                        )
                    )
                }

                TextButton(
                    onClick = {
                        showDeleteDialog = true
                    }
                ) {
                    Text(
                        stringResource(
                            R.string.pregnancy_appointment_delete
                        ),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = {
                showDeleteDialog = false
            },
            title = {
                Text(
                    stringResource(
                        R.string.pregnancy_appointment_delete_title
                    )
                )
            },
            text = {
                Text(
                    stringResource(
                        R.string.pregnancy_appointment_delete_message
                    )
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onDelete()
                    }
                ) {
                    Text(
                        stringResource(
                            R.string.pregnancy_appointment_delete
                        )
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                    }
                ) {
                    Text(
                        stringResource(
                            R.string.pregnancy_action_cancel
                        )
                    )
                }
            }
        )
    }
}

@Composable
private fun EmptyAppointmentsCard(
    message: String
) {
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
    appointment: PregnancyAppointment?,
    language: String,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSave: (String, String, LocalDate) -> Unit
) {
    var title by remember(appointment?.id) {
        mutableStateOf(appointment?.title.orEmpty())
    }

    var description by remember(appointment?.id) {
        mutableStateOf(appointment?.description.orEmpty())
    }

    var selectedDate by remember(appointment?.id) {
        mutableStateOf(
            appointment?.date ?: LocalDate.now()
        )
    }

    var showDatePicker by remember {
        mutableStateOf(false)
    }

    val locale = if (language == "fa") {
        Locale.forLanguageTag("fa")
    } else {
        Locale.ENGLISH
    }

    val dateFormatter = remember(language) {
        DateTimeFormatter.ofPattern(
            if (language == "fa") "yyyy/MM/dd" else "MMM dd, yyyy",
            locale
        )
    }

    AlertDialog(
        onDismissRequest = {
            if (!isSaving) onDismiss()
        },
        title = {
            Text(
                stringResource(
                    if (appointment == null) {
                        R.string.pregnancy_appointment_add_title
                    } else {
                        R.string.pregnancy_appointment_edit
                    }
                )
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = {
                        Text(
                            stringResource(
                                R.string.pregnancy_appointment_title_label
                            )
                        )
                    },
                    singleLine = true,
                    enabled = !isSaving
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = {
                        description = it
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = {
                        Text(
                            stringResource(
                                R.string.pregnancy_appointment_description_label
                            )
                        )
                    },
                    minLines = 2,
                    maxLines = 4,
                    enabled = !isSaving
                )

                Text(
                    text = stringResource(
                        R.string.pregnancy_appointment_selected_date,
                        selectedDate.format(dateFormatter)
                    ),
                    style = MaterialTheme.typography.bodyMedium
                )

                FilledTonalButton(
                    onClick = {
                        showDatePicker = true
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isSaving
                ) {
                    Text(
                        stringResource(
                            R.string.pregnancy_appointment_choose_date
                        )
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = title.isNotBlank() && !isSaving,
                onClick = {
                    onSave(
                        title,
                        description,
                        selectedDate
                    )
                }
            ) {
                if (isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .size(18.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        stringResource(
                            R.string.pregnancy_action_save
                        )
                    )
                }
            }
        },
        dismissButton = {
            TextButton(
                enabled = !isSaving,
                onClick = onDismiss
            ) {
                Text(
                    stringResource(
                        R.string.pregnancy_action_cancel
                    )
                )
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
            onDismissRequest = {
                showDatePicker = false
            },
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
                    Text(
                        stringResource(
                            R.string.pregnancy_action_confirm
                        )
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDatePicker = false
                    }
                ) {
                    Text(
                        stringResource(
                            R.string.pregnancy_action_cancel
                        )
                    )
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