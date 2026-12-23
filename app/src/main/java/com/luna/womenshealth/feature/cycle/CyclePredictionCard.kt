package com.luna.womenshealth.feature.cycle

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
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.luna.womenshealth.R
import com.luna.womenshealth.core.localization.AppLanguage
import com.luna.womenshealth.core.localization.LunaDateFormatter
import com.luna.womenshealth.data.local.entity.CycleRecord
import java.time.LocalDate
import java.time.temporal.ChronoUnit

@Composable
fun CyclePredictionCard(
    cycles: List<CycleRecord>,
    language: String
) {
    val prediction = remember(cycles) {
        CyclePredictionEngine.calculate(cycles)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = stringResource(R.string.prediction_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(5.dp))

            Text(
                text = stringResource(R.string.prediction_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(18.dp))

            if (prediction.nextPeriodStartDate == null) {
                Text(
                    text = stringResource(R.string.prediction_need_more_data),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.prediction_default_duration, prediction.averagePeriodDurationDays),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                val today = LocalDate.now()
                val daysUntil = ChronoUnit.DAYS.between(
                    today,
                    prediction.nextPeriodStartDate
                ).toInt()

                PredictionRow(
                    title = stringResource(R.string.predicted_next_period),
                    value = LunaDateFormatter.format(
                        prediction.nextPeriodStartDate,
                        language
                    )
                )

                Spacer(modifier = Modifier.height(13.dp))

                PredictionRow(
                    title = stringResource(R.string.predicted_period_end),
                    value = LunaDateFormatter.format(
                        prediction.nextPeriodEndDate!!,
                        language
                    )
                )

                Spacer(modifier = Modifier.height(13.dp))

                PredictionRow(
                    title = stringResource(R.string.predicted_ovulation),
                    value = LunaDateFormatter.format(
                        prediction.ovulationDate!!,
                        language
                    )
                )

                Spacer(modifier = Modifier.height(13.dp))

                PredictionRow(
                    title = stringResource(R.string.predicted_fertile_window),
                    value = stringResource(
                        R.string.predicted_date_range,
                        LunaDateFormatter.format(
                            prediction.fertileWindowStartDate!!,
                            language
                        ),
                        LunaDateFormatter.format(
                            prediction.fertileWindowEndDate!!,
                            language
                        )
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = when {
                        daysUntil > 0 -> stringResource(
                            R.string.days_until_next_period,
                            daysUntil
                        )
                        daysUntil == 0 -> stringResource(R.string.predicted_period_today)
                        else -> stringResource(R.string.predicted_period_passed)
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = when (prediction.confidence) {
                        PredictionConfidence.MODERATE ->
                            stringResource(R.string.prediction_confidence_moderate)
                        PredictionConfidence.LOW ->
                            stringResource(R.string.prediction_confidence_low)
                        PredictionConfidence.INSUFFICIENT_DATA ->
                            stringResource(R.string.prediction_confidence_insufficient)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = stringResource(R.string.prediction_disclaimer),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun PredictionRow(
    title: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.SemiBold
        )
    }
}
