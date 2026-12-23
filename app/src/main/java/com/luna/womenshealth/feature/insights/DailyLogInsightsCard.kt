
package com.luna.womenshealth.feature.insights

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
import com.luna.womenshealth.data.local.entity.DailyLog
import java.time.LocalDate

@Composable
fun DailyLogInsightsCard(
    dailyLogs: List<DailyLog>
) {
    val today = LocalDate.now()
    val startDate = today.minusDays(29)

    val recentLogs = dailyLogs.filter {
        !it.date.isBefore(startDate) &&
                !it.date.isAfter(today)
    }

    val symptomCounts = recentLogs
        .flatMap { log ->
            log.symptoms
                .split(",")
                .map { it.trim() }
                .filter { it.isNotBlank() }
        }
        .groupingBy { it }
        .eachCount()
        .toList()
        .sortedByDescending { it.second }
        .take(5)

    val averageEnergy = recentLogs
        .mapNotNull { it.energyLevel }
        .takeIf { it.isNotEmpty() }
        ?.average()
        ?.let { it.toInt() }

    val averageSleep = recentLogs
        .mapNotNull { it.sleepQuality }
        .takeIf { it.isNotEmpty() }
        ?.average()
        ?.let { it.toInt() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 1.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = stringResource(R.string.daily_insights_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = stringResource(R.string.daily_insights_period),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            InsightMetricRow(
                title = stringResource(
                    R.string.daily_insights_logged_days
                ),
                value = stringResource(
                    R.string.daily_insights_days_value,
                    recentLogs.size
                )
            )

            InsightMetricRow(
                title = stringResource(
                    R.string.daily_insights_average_energy
                ),
                value = averageEnergy?.let {
                    stringResource(
                        R.string.daily_insights_rating_value,
                        it
                    )
                } ?: stringResource(R.string.daily_insights_no_data)
            )

            InsightMetricRow(
                title = stringResource(
                    R.string.daily_insights_average_sleep
                ),
                value = averageSleep?.let {
                    stringResource(
                        R.string.daily_insights_rating_value,
                        it
                    )
                } ?: stringResource(R.string.daily_insights_no_data)
            )

            if (symptomCounts.isEmpty()) {
                Text(
                    text = stringResource(
                        R.string.daily_insights_no_symptoms
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Text(
                    text = stringResource(
                        R.string.daily_insights_symptoms_title
                    ),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                symptomCounts.forEach { (symptom, count) ->
                    InsightMetricRow(
                        title = symptomLabel(symptom),
                        value = count.toString()
                    )
                }
            }
        }
    }
}

@Composable
private fun InsightMetricRow(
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
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun symptomLabel(symptom: String): String {
    return when (symptom) {
        "CRAMPS" -> stringResource(R.string.daily_log_cramps)
        "BACK_PAIN" -> stringResource(R.string.daily_log_back_pain)
        "HEADACHE" -> stringResource(R.string.daily_log_headache)
        "BLOATING" -> stringResource(R.string.daily_log_bloating)
        "BREAST_TENDERNESS" ->
            stringResource(R.string.daily_log_breast_tenderness)
        "FATIGUE" -> stringResource(R.string.daily_log_fatigue)
        "ACNE" -> stringResource(R.string.daily_log_acne)
        else -> symptom
    }
}
