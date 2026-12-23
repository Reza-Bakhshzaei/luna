package com.luna.womenshealth.feature.cycle

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.luna.womenshealth.R
import com.luna.womenshealth.core.localization.AppLanguage
import com.luna.womenshealth.core.localization.LunaJalaliCalendar.toPersianDigits
import com.luna.womenshealth.data.local.entity.CycleRecord
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.roundToInt

private data class CycleInterval(
    val startDate: LocalDate,
    val lengthDays: Int
)

private data class CycleStatistics(
    val averageCycleLength: Int?,
    val averagePeriodDuration: Int?,
    val shortestCycle: Int?,
    val longestCycle: Int?,
    val validIntervalCount: Int,
    val completedPeriodCount: Int,
    val intervals: List<CycleInterval>
)

private object CycleStatisticsEngine {

    fun calculate(cycles: List<CycleRecord>): CycleStatistics {
        val sortedCycles = cycles.sortedBy { it.startDate }

        val validIntervals = sortedCycles
            .zipWithNext()
            .mapNotNull { (previous, next) ->

                val previousEnd = previous.endDate
                    ?: return@mapNotNull null

                if (previousEnd.isBefore(previous.startDate)) {
                    return@mapNotNull null
                }

                if (!next.startDate.isAfter(previousEnd)) {
                    return@mapNotNull null
                }

                val gapDays = ChronoUnit.DAYS.between(
                    previousEnd,
                    next.startDate
                )

                if (gapDays < 14) {
                    return@mapNotNull null
                }

                val cycleLength = ChronoUnit.DAYS.between(
                    previous.startDate,
                    next.startDate
                ).toInt()

                if (cycleLength <= 0) {
                    return@mapNotNull null
                }

                CycleInterval(
                    startDate = previous.startDate,
                    lengthDays = cycleLength
                )
            }

        val completedPeriodDurations = sortedCycles.mapNotNull { cycle ->
            val endDate = cycle.endDate
                ?: return@mapNotNull null

            if (endDate.isBefore(cycle.startDate)) {
                return@mapNotNull null
            }

            ChronoUnit.DAYS.between(
                cycle.startDate,
                endDate
            ).toInt() + 1
        }

        val intervalLengths = validIntervals.map { it.lengthDays }

        return CycleStatistics(
            averageCycleLength = intervalLengths
                .takeIf { it.isNotEmpty() }
                ?.average()
                ?.roundToInt(),

            averagePeriodDuration = completedPeriodDurations
                .takeIf { it.isNotEmpty() }
                ?.average()
                ?.roundToInt(),

            shortestCycle = intervalLengths.minOrNull(),
            longestCycle = intervalLengths.maxOrNull(),

            validIntervalCount = validIntervals.size,
            completedPeriodCount = completedPeriodDurations.size,

            intervals = validIntervals.takeLast(6)
        )
    }
}

@Composable
fun CycleStatisticsCard(
    cycles: List<CycleRecord>,
    language: String
) {
    val statistics = remember(cycles) {
        CycleStatisticsEngine.calculate(cycles)
    }

    val isPersian = language == AppLanguage.PERSIAN

    val unavailable = stringResource(
        R.string.statistics_not_available
    )

    val averageCycle = statistics.averageCycleLength?.let {
        stringResource(R.string.statistics_days_value, it)
    } ?: unavailable

    val averagePeriod = statistics.averagePeriodDuration?.let {
        stringResource(R.string.statistics_days_value, it)
    } ?: unavailable

    val shortestCycle = statistics.shortestCycle?.let {
        stringResource(R.string.statistics_days_value, it)
    } ?: unavailable

    val longestCycle = statistics.longestCycle?.let {
        stringResource(R.string.statistics_days_value, it)
    } ?: unavailable

    val confidenceText = when {
        statistics.validIntervalCount == 0 ->
            stringResource(R.string.statistics_confidence_insufficient)

        statistics.validIntervalCount < 3 ->
            stringResource(R.string.statistics_confidence_limited)

        statistics.validIntervalCount < 6 ->
            stringResource(R.string.statistics_confidence_moderate)

        else ->
            stringResource(R.string.statistics_confidence_good)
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
                text = stringResource(R.string.statistics_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = stringResource(R.string.statistics_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatisticsMetric(
                    modifier = Modifier.weight(1f),
                    title = stringResource(
                        R.string.statistics_average_cycle
                    ),
                    value = averageCycle
                )

                StatisticsMetric(
                    modifier = Modifier.weight(1f),
                    title = stringResource(
                        R.string.statistics_average_period
                    ),
                    value = averagePeriod
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatisticsMetric(
                    modifier = Modifier.weight(1f),
                    title = stringResource(
                        R.string.statistics_shortest_cycle
                    ),
                    value = shortestCycle
                )

                StatisticsMetric(
                    modifier = Modifier.weight(1f),
                    title = stringResource(
                        R.string.statistics_longest_cycle
                    ),
                    value = longestCycle
                )
            }

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = stringResource(
                    R.string.statistics_chart_title
                ),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (statistics.intervals.isNotEmpty()) {
                CycleLengthChart(
                    intervals = statistics.intervals,
                    isPersian = isPersian
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            MaterialTheme.colorScheme.surfaceVariant.copy(
                                alpha = 0.45f
                            )
                        )
                        .padding(18.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(
                            R.string.statistics_chart_empty
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(
                        R.string.statistics_valid_intervals,
                        statistics.validIntervalCount
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(
                    text = confidenceText,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Text(
                text = stringResource(
                    R.string.statistics_completed_periods,
                    statistics.completedPeriodCount
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = stringResource(
                    R.string.statistics_disclaimer
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun StatisticsMetric(
    modifier: Modifier,
    title: String,
    value: String
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(
                MaterialTheme.colorScheme.surfaceVariant.copy(
                    alpha = 0.45f
                )
            )
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun CycleLengthChart(
    intervals: List<CycleInterval>,
    isPersian: Boolean
) {
    val maximum = intervals.maxOf { it.lengthDays }
        .coerceAtLeast(1)

    val minimum = intervals.minOf { it.lengthDays }
        .coerceAtLeast(1)

    val range = (maximum - minimum).coerceAtLeast(1)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(
                MaterialTheme.colorScheme.surfaceVariant.copy(
                    alpha = 0.35f
                )
            )
            .padding(horizontal = 10.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(126.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            intervals.forEachIndexed { index, interval ->
                val normalizedHeight = (
                        32f +
                                ((interval.lengthDays - minimum).toFloat() /
                                        range.toFloat()) * 48f
                        ).coerceIn(32f, 80f)

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .height(126.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom
                ) {
                    Text(
                        text = if (isPersian) {
                            interval.lengthDays.toString().toPersianDigits()
                        } else {
                            interval.lengthDays.toString()
                        },
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(5.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.65f)
                            .height(normalizedHeight.dp)
                            .clip(
                                RoundedCornerShape(
                                    topStart = 8.dp,
                                    topEnd = 8.dp
                                )
                            )
                            .background(
                                MaterialTheme.colorScheme.primary.copy(
                                    alpha = 0.75f
                                )
                            )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            intervals.forEachIndexed { index, _ ->
                Text(
                    text = if (isPersian) {
                        (index + 1).toString().toPersianDigits()
                    } else {
                        (index + 1).toString()
                    },
                    modifier = Modifier.weight(1f),
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        }
    }
}