package com.luna.womenshealth.feature.cycle

import com.luna.womenshealth.data.local.entity.CycleRecord
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * A calendar-based estimate derived from recorded period starts.
 *
 * These dates are estimates only. They must not be presented as medical advice
 * or as a reliable method of contraception.
 */
data class CyclePrediction(
    val averageCycleLengthDays: Int?,
    val nextPeriodStartDate: LocalDate?,
    val nextPeriodEndDate: LocalDate?,
    val ovulationDate: LocalDate?,
    val fertileWindowStartDate: LocalDate?,
    val fertileWindowEndDate: LocalDate?,
    val averagePeriodDurationDays: Int,
    val intervalsUsed: Int,
    val confidence: PredictionConfidence
)

enum class PredictionConfidence {
    INSUFFICIENT_DATA,
    LOW,
    MODERATE
}

object CyclePredictionEngine {

    private const val DEFAULT_PERIOD_DURATION_DAYS = 5
    private const val MAX_INTERVALS_TO_USE = 3
    private const val MIN_VALID_CYCLE_LENGTH_DAYS = 15
    private const val MAX_VALID_CYCLE_LENGTH_DAYS = 90
    private const val OVULATION_OFFSET_DAYS = 14
    private const val FERTILE_WINDOW_BEFORE_OVULATION_DAYS = 5
    private const val FERTILE_WINDOW_AFTER_OVULATION_DAYS = 1

    /**
     * Requires at least two recorded period start dates to estimate a personal
     * cycle length. A pair contributes an interval only when the earlier
     * period has an end date and the required 14-day gap is respected.
     *
     * The median of up to the three most recent valid intervals is used to
     * reduce the influence of an unusually long or short cycle.
     */
    fun calculate(
        cycles: List<CycleRecord>
    ): CyclePrediction {
        val orderedCycles = cycles
            .distinctBy { it.id }
            .sortedBy { it.startDate }

        val validIntervals = orderedCycles
            .zipWithNext()
            .mapNotNull { (previous, next) ->
                val previousEnd = previous.endDate ?: return@mapNotNull null
                val daysBetweenEndAndNextStart =
                    ChronoUnit.DAYS.between(previousEnd, next.startDate)

                if (daysBetweenEndAndNextStart < 14) {
                    return@mapNotNull null
                }

                val cycleLength = ChronoUnit.DAYS
                    .between(previous.startDate, next.startDate)
                    .toInt()

                cycleLength.takeIf {
                    it in MIN_VALID_CYCLE_LENGTH_DAYS..MAX_VALID_CYCLE_LENGTH_DAYS
                }
            }
            .takeLast(MAX_INTERVALS_TO_USE)

        val averagePeriodDuration = calculateAveragePeriodDuration(orderedCycles)

        if (validIntervals.isEmpty()) {
            return CyclePrediction(
                averageCycleLengthDays = null,
                nextPeriodStartDate = null,
                nextPeriodEndDate = null,
                ovulationDate = null,
                fertileWindowStartDate = null,
                fertileWindowEndDate = null,
                averagePeriodDurationDays = averagePeriodDuration,
                intervalsUsed = 0,
                confidence = PredictionConfidence.INSUFFICIENT_DATA
            )
        }

        val cycleLength = median(validIntervals).roundToInt()
        val latestCycleStart = orderedCycles.lastOrNull()?.startDate

        if (latestCycleStart == null) {
            return CyclePrediction(
                averageCycleLengthDays = null,
                nextPeriodStartDate = null,
                nextPeriodEndDate = null,
                ovulationDate = null,
                fertileWindowStartDate = null,
                fertileWindowEndDate = null,
                averagePeriodDurationDays = averagePeriodDuration,
                intervalsUsed = validIntervals.size,
                confidence = PredictionConfidence.INSUFFICIENT_DATA
            )
        }

        val predictedStart = latestCycleStart.plusDays(cycleLength.toLong())
        val predictedEnd = predictedStart.plusDays((averagePeriodDuration - 1).toLong())
        val ovulationDate = predictedStart.minusDays(OVULATION_OFFSET_DAYS.toLong())
        val fertileStart = ovulationDate.minusDays(
            FERTILE_WINDOW_BEFORE_OVULATION_DAYS.toLong()
        )
        val fertileEnd = ovulationDate.plusDays(
            FERTILE_WINDOW_AFTER_OVULATION_DAYS.toLong()
        )

        val confidence = when {
            validIntervals.size >= 3 && isRelativelyConsistent(validIntervals) ->
                PredictionConfidence.MODERATE
            else -> PredictionConfidence.LOW
        }

        return CyclePrediction(
            averageCycleLengthDays = cycleLength,
            nextPeriodStartDate = predictedStart,
            nextPeriodEndDate = predictedEnd,
            ovulationDate = ovulationDate,
            fertileWindowStartDate = fertileStart,
            fertileWindowEndDate = fertileEnd,
            averagePeriodDurationDays = averagePeriodDuration,
            intervalsUsed = validIntervals.size,
            confidence = confidence
        )
    }

    private fun calculateAveragePeriodDuration(cycles: List<CycleRecord>): Int {
        val durations = cycles
            .mapNotNull { cycle ->
                val end = cycle.endDate ?: return@mapNotNull null
                val duration = ChronoUnit.DAYS
                    .between(cycle.startDate, end)
                    .toInt() + 1
                duration.takeIf { it in 1..15 }
            }
            .takeLast(MAX_INTERVALS_TO_USE)

        if (durations.isEmpty()) return DEFAULT_PERIOD_DURATION_DAYS

        return durations.average().roundToInt().coerceIn(1, 15)
    }

    private fun median(values: List<Int>): Double {
        val sorted = values.sorted()
        val middle = sorted.size / 2

        return if (sorted.size % 2 == 0) {
            (sorted[middle - 1] + sorted[middle]) / 2.0
        } else {
            sorted[middle].toDouble()
        }
    }

    private fun isRelativelyConsistent(intervals: List<Int>): Boolean {
        if (intervals.size < 3) return false
        val middle = median(intervals)
        return intervals.all { abs(it - middle) <= 7.0 }
    }
}
