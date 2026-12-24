
package com.luna.womenshealth.feature.pregnancy

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.luna.womenshealth.R

@Composable
fun PregnancyWeekInfoCard(
    week: Int,
    modifier: Modifier = Modifier
) {
    val safeWeek = week.coerceIn(1, 40)

    val trimester = when {
        safeWeek <= 13 -> 1
        safeWeek <= 27 -> 2
        else -> 3
    }

    val month = when {
        safeWeek <= 4 -> 1
        safeWeek <= 8 -> 2
        safeWeek <= 13 -> 3
        safeWeek <= 17 -> 4
        safeWeek <= 21 -> 5
        safeWeek <= 26 -> 6
        safeWeek <= 30 -> 7
        safeWeek <= 35 -> 8
        else -> 9
    }

    val developmentText = when (safeWeek) {
        in 1..4 -> R.string.pregnancy_week_development_early
        in 5..8 -> R.string.pregnancy_week_development_early_organs
        in 9..13 -> R.string.pregnancy_week_development_first_trimester
        in 14..17 -> R.string.pregnancy_week_development_growth
        in 18..21 -> R.string.pregnancy_week_development_movement
        in 22..26 -> R.string.pregnancy_week_development_senses
        in 27..30 -> R.string.pregnancy_week_development_brain
        in 31..35 -> R.string.pregnancy_week_development_weight
        else -> R.string.pregnancy_week_development_final
    }

    val maternalChangesText = when (trimester) {
        1 -> R.string.pregnancy_week_maternal_first
        2 -> R.string.pregnancy_week_maternal_second
        else -> R.string.pregnancy_week_maternal_third
    }

    val careTipText = when (trimester) {
        1 -> R.string.pregnancy_week_care_first
        2 -> R.string.pregnancy_week_care_second
        else -> R.string.pregnancy_week_care_third
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column {
                Text(
                    text = stringResource(R.string.pregnancy_week_info_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = stringResource(
                        R.string.pregnancy_week_info_subtitle,
                        safeWeek
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                InfoBadge(
                    modifier = Modifier.weight(1f),
                    title = stringResource(R.string.pregnancy_month_label),
                    value = stringResource(
                        R.string.pregnancy_month_format,
                        month
                    )
                )

                InfoBadge(
                    modifier = Modifier.weight(1f),
                    title = stringResource(R.string.pregnancy_trimester_label),
                    value = stringResource(
                        when (trimester) {
                            1 -> R.string.pregnancy_trimester_first
                            2 -> R.string.pregnancy_trimester_second
                            else -> R.string.pregnancy_trimester_third
                        }
                    )
                )
            }

            InfoSection(
                title = stringResource(R.string.pregnancy_week_development_title),
                description = stringResource(developmentText)
            )

            InfoSection(
                title = stringResource(R.string.pregnancy_week_maternal_title),
                description = stringResource(maternalChangesText)
            )

            InfoSection(
                title = stringResource(R.string.pregnancy_week_care_title),
                description = stringResource(careTipText)
            )
        }
    }
}

@Composable
private fun InfoBadge(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    }
}

@Composable
private fun InfoSection(
    title: String,
    description: String
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary
        )

        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
