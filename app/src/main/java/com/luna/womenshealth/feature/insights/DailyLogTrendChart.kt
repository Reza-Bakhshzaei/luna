
package com.luna.womenshealth.feature.insights

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.luna.womenshealth.R
import com.luna.womenshealth.core.localization.LunaDateFormatter
import com.luna.womenshealth.data.local.entity.DailyLog
import java.time.LocalDate

@Composable
fun DailyLogTrendChart(
    dailyLogs: List<DailyLog>,
    language: String
) {
    val today = LocalDate.now()
    val startDate = today.minusDays(29)

    val recentLogs = dailyLogs
        .filter {
            !it.date.isBefore(startDate) &&
                    !it.date.isAfter(today)
        }
        .sortedBy { it.date }

    val energyLogs = recentLogs.filter {
        it.energyLevel != null
    }

    val sleepLogs = recentLogs.filter {
        it.sleepQuality != null
    }

    val hasData = energyLogs.isNotEmpty() ||
            sleepLogs.isNotEmpty()

    val energyColor = MaterialTheme.colorScheme.primary
    val sleepColor = MaterialTheme.colorScheme.tertiary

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
                text = stringResource(R.string.daily_trend_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = stringResource(R.string.daily_trend_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (!hasData) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(
                            R.string.daily_trend_no_data
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                ) {
                    val leftPadding = 12.dp.toPx()
                    val rightPadding = 12.dp.toPx()
                    val topPadding = 12.dp.toPx()
                    val bottomPadding = 12.dp.toPx()

                    val chartWidth = size.width -
                            leftPadding - rightPadding

                    val chartHeight = size.height -
                            topPadding - bottomPadding

                    fun xPosition(date: LocalDate): Float {
                        val dayOffset = (
                                date.toEpochDay() -
                                        startDate.toEpochDay()
                                ).toFloat()

                        return leftPadding +
                                (dayOffset / 29f) * chartWidth
                    }

                    fun yPosition(value: Int): Float {
                        return topPadding +
                                ((5f - value.coerceIn(1, 5)) / 4f) *
                                chartHeight
                    }

                    // Horizontal reference lines.
                    for (level in 1..5) {
                        val y = yPosition(level)

                        drawLine(
                            color = Color.Gray.copy(alpha = 0.18f),
                            start = Offset(leftPadding, y),
                            end = Offset(
                                size.width - rightPadding,
                                y
                            ),
                            strokeWidth = 1.dp.toPx()
                        )
                    }

                    fun drawSeries(
                        logs: List<DailyLog>,
                        color: Color,
                        valueSelector: (DailyLog) -> Int?
                    ) {
                        val points = logs.mapNotNull { log ->
                            valueSelector(log)?.let { value ->
                                Offset(
                                    x = xPosition(log.date),
                                    y = yPosition(value)
                                )
                            }
                        }

                        if (points.isEmpty()) return

                        if (points.size > 1) {
                            val path = Path().apply {
                                moveTo(
                                    points.first().x,
                                    points.first().y
                                )

                                points.drop(1).forEach { point ->
                                    lineTo(point.x, point.y)
                                }
                            }

                            drawPath(
                                path = path,
                                color = color,
                                style = Stroke(
                                    width = 3.dp.toPx(),
                                    cap = StrokeCap.Round
                                )
                            )
                        }

                        points.forEach { point ->
                            drawCircle(
                                color = color,
                                radius = 4.dp.toPx(),
                                center = point
                            )

                            drawCircle(
                                color = color.copy(alpha = 0.18f),
                                radius = 7.dp.toPx(),
                                center = point
                            )
                        }
                    }

                    drawSeries(
                        logs = energyLogs,
                        color = energyColor,
                        valueSelector = { it.energyLevel }
                    )

                    drawSeries(
                        logs = sleepLogs,
                        color = sleepColor,
                        valueSelector = { it.sleepQuality }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = LunaDateFormatter.format(
                            startDate,
                            language
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Text(
                        text = LunaDateFormatter.format(
                            today,
                            language
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TrendLegendItem(
                        color = energyColor,
                        label = stringResource(
                            R.string.daily_trend_energy
                        )
                    )

                    Spacer(modifier = Modifier.size(20.dp))

                    TrendLegendItem(
                        color = sleepColor,
                        label = stringResource(
                            R.string.daily_trend_sleep
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun TrendLegendItem(
    color: Color,
    label: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(9.dp)
                .background(color, CircleShape)
        )

        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
