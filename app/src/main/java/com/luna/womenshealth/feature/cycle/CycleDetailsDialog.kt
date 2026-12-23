package com.luna.womenshealth.feature.cycle

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import com.luna.womenshealth.R
import com.luna.womenshealth.core.localization.LunaDateFormatter
import com.luna.womenshealth.data.local.entity.CycleRecord
import androidx.compose.ui.res.stringResource

@Composable
fun CycleDetailsDialog(
    cycle: CycleRecord,
    language: String,
    onEdit: (CycleRecord) -> Unit,
    onDelete: (CycleRecord) -> Unit,
    onDismiss: () -> Unit
) {
    var showDeleteConfirmation by remember(cycle.id) {
        mutableStateOf(false)
    }

    val flowText = when (cycle.flowIntensity) {
        1 -> stringResource(R.string.flow_light)
        2 -> stringResource(R.string.flow_medium)
        3 -> stringResource(R.string.flow_heavy)
        else -> stringResource(R.string.not_specified)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(28.dp),
        title = {
            Text(
                text = stringResource(R.string.cycle_details_title),
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                DetailRow(
                    title = stringResource(R.string.period_start_date),
                    value = LunaDateFormatter.format(cycle.startDate, language)
                )
                DetailRow(
                    title = stringResource(R.string.period_end_date),
                    value = cycle.endDate?.let {
                        LunaDateFormatter.format(it, language)
                    } ?: stringResource(R.string.period_not_finished)
                )
                DetailRow(
                    title = stringResource(R.string.flow_intensity),
                    value = flowText
                )
                if (!cycle.note.isNullOrBlank()) {
                    DetailRow(
                        title = stringResource(R.string.cycle_note),
                        value = cycle.note
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onEdit(cycle) }) {
                Text(stringResource(R.string.edit_period))
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = { showDeleteConfirmation = true }) {
                    Text(
                        text = stringResource(R.string.delete_period),
                        color = MaterialTheme.colorScheme.error
                    )
                }
                TextButton(onClick = onDismiss) {
                    Text(stringResource(R.string.close))
                }
            }
        }
    )

    if (showDeleteConfirmation) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmation = false },
            title = {
                Text(stringResource(R.string.delete_period_title))
            },
            text = {
                Text(stringResource(R.string.delete_period_confirmation))
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirmation = false
                        onDelete(cycle)
                    }
                ) {
                    Text(
                        text = stringResource(R.string.delete_period),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmation = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}

@Composable
private fun DetailRow(
    title: String,
    value: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
