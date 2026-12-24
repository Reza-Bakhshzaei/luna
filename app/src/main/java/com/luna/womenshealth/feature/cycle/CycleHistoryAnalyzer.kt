package com.luna.womenshealth.feature.cycle

import com.luna.womenshealth.data.local.entity.CycleRecord
import java.time.LocalDate
import java.time.temporal.ChronoUnit

internal data class CycleInterval(
    val startDate: LocalDate,
    val lengthDays: Int
)

internal object CycleHistoryAnalyzer {

    fun completedIntervals(cycles: List<CycleRecord>): List<CycleInterval> {
        val orderedCycles = cycles
            .distinctBy { it.id }
            .sortedBy { it.startDate }

        return orderedCycles
            .zipWithNext()
            .mapNotNull { (previous, next) ->
                val previousEnd = previous.endDate ?: return@mapNotNull null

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

                if (gapDays < CycleRules.MINIMUM_GAP_DAYS) {
                    return@mapNotNull null
                }

                val cycleLength = ChronoUnit.DAYS.between(
                    previous.startDate,
                    next.startDate
                ).toInt()

                cycleLength.takeIf { it > 0 }?.let { length ->
                    CycleInterval(
                        startDate = previous.startDate,
                        lengthDays = length
                    )
                }
            }
    }
}
