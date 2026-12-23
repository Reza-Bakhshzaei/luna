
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.luna.womenshealth.R
import com.luna.womenshealth.data.local.entity.CycleRecord
import com.luna.womenshealth.data.local.entity.DailyLog
import java.time.temporal.ChronoUnit

private data class SymptomCyclePattern(
    val symptom: String,
    val totalCount: Int,
    val mostCommonCycleDay: Int,
    val mostCommonDayCount: Int
)

@Composable
fun CycleSymptomPatternCard(
    cycles: List<CycleRecord>,
    dailyLogs: List<DailyLog>
) {
    val patterns = remember(cycles, dailyLogs) {
        calculateSymptomPatterns(cycles, dailyLogs)
    }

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
                text = stringResource(
                    R.string.cycle_symptom_patterns_title
                ),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = stringResource(
                    R.string.cycle_symptom_patterns_subtitle
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (patterns.isEmpty()) {
                Text(
                    text = stringResource(
                        R.string.cycle_symptom_patterns_empty
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                patterns.forEachIndexed { index, pattern ->
                    SymptomPatternItem(pattern)

                    if (index != patterns.lastIndex) {
                        Spacer(modifier = Modifier.height(2.dp))
                    }
                }
            }

            Text(
                text = stringResource(
                    R.string.cycle_symptom_patterns_disclaimer
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SymptomPatternItem(
    pattern: SymptomCyclePattern
) {
    val symptomName = when (pattern.symptom) {
        "CRAMPS" ->
            stringResource(R.string.daily_log_cramps)

        "BACK_PAIN" ->
            stringResource(R.string.daily_log_back_pain)

        "HEADACHE" ->
            stringResource(R.string.daily_log_headache)

        "BLOATING" ->
            stringResource(R.string.daily_log_bloating)

        "BREAST_TENDERNESS" ->
            stringResource(R.string.daily_log_breast_tenderness)

        "FATIGUE" ->
            stringResource(R.string.daily_log_fatigue)

        "ACNE" ->
            stringResource(R.string.daily_log_acne)

        else -> pattern.symptom
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = symptomName,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = stringResource(
                    R.string.cycle_symptom_total_count,
                    pattern.totalCount
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Text(
            text = stringResource(
                R.string.cycle_symptom_peak_day,
                pattern.mostCommonCycleDay,
                pattern.mostCommonDayCount
            ),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

private fun calculateSymptomPatterns(
    cycles: List<CycleRecord>,
    dailyLogs: List<DailyLog>
): List<SymptomCyclePattern> {

    if (cycles.isEmpty() || dailyLogs.isEmpty()) {
        return emptyList()
    }

    val sortedCycles = cycles.sortedBy { it.startDate }

    val symptomDayCounts = mutableMapOf<String, MutableMap<Int, Int>>()

    dailyLogs.forEach { log ->

        val currentCycle = sortedCycles.lastOrNull {
            !it.startDate.isAfter(log.date)
        } ?: return@forEach

        val cycleDay = (
                ChronoUnit.DAYS.between(
                    currentCycle.startDate,
                    log.date
                ) + 1
                ).toInt()

        if (cycleDay < 1) return@forEach

        log.symptoms
            .split(",")
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinct()
            .forEach { symptom ->

                val dayCounts = symptomDayCounts.getOrPut(symptom) {
                    mutableMapOf()
                }

                dayCounts[cycleDay] =
                    (dayCounts[cycleDay] ?: 0) + 1
            }
    }

    return symptomDayCounts.mapNotNull { (symptom, dayCounts) ->

        if (dayCounts.isEmpty()) {
            return@mapNotNull null
        }

        val peak = dayCounts.entries
            .sortedWith(
                compareByDescending<Map.Entry<Int, Int>> {
                    it.value
                }.thenBy {
                    it.key
                }
            )
            .first()

        SymptomCyclePattern(
            symptom = symptom,
            totalCount = dayCounts.values.sum(),
            mostCommonCycleDay = peak.key,
            mostCommonDayCount = peak.value
        )
    }
        .sortedByDescending { it.totalCount }
        .take(5)
}
