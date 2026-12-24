package com.luna.womenshealth.feature.cycle

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.luna.womenshealth.R
import com.luna.womenshealth.core.localization.AppLanguage
import com.luna.womenshealth.core.localization.JalaliDate
import com.luna.womenshealth.core.localization.LunaDateFormatter
import com.luna.womenshealth.core.localization.LunaJalaliCalendar
import com.luna.womenshealth.core.localization.LunaJalaliCalendar.toPersianDigits
import com.luna.womenshealth.data.local.entity.CycleRecord
import com.luna.womenshealth.data.local.entity.DailyLog
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private enum class CalendarDayKind {
    NONE,
    PERIOD,
    PREDICTED_PERIOD,
    FERTILE,
    OVULATION
}

@Composable
fun CycleCalendarCard(
    cycles: List<CycleRecord>,
    language: String,
    dailyLogDates: Set<LocalDate> = emptySet(),
    selectedDailyLog: DailyLog? = null,
    events: List<CalendarEvent> = emptyList(),
    onDateSelected: (LocalDate) -> Unit,
    onOpenDailyLog: (LocalDate) -> Unit
) {
    val today = remember { LocalDate.now() }

    val prediction = remember(cycles) {
        CyclePredictionEngine.calculate(cycles)
    }

    var selectedDate by remember(language) {
        mutableStateOf(today)
    }

    var monthStart by remember(language) {
        mutableStateOf(getMonthStart(today, language))
    }

    val isPersian = language == AppLanguage.PERSIAN

    val currentDailyLog = selectedDailyLog?.takeIf {
        it.date == selectedDate
    }

    val monthTitle = if (isPersian) {
        val jalali = LunaJalaliCalendar.fromGregorian(monthStart)
        "${LunaJalaliCalendar.monthNames[jalali.month - 1]} " +
                LunaJalaliCalendar.formatDigits(jalali.year, language)
    } else {
        monthStart.format(
            DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH)
        )
    }

    val daysInMonth = if (isPersian) {
        val jalali = LunaJalaliCalendar.fromGregorian(monthStart)
        LunaJalaliCalendar.daysInMonth(jalali.year, jalali.month)
    } else {
        monthStart.lengthOfMonth()
    }

    val leadingDays = if (isPersian) {
        (monthStart.dayOfWeek.value + 1) % 7
    } else {
        monthStart.dayOfWeek.value - 1
    }

    val calendarDays = buildList<LocalDate?> {
        repeat(leadingDays) { add(null) }

        repeat(daysInMonth) { index ->
            add(monthStart.plusDays(index.toLong()))
        }

        while (size % 7 != 0) {
            add(null)
        }
    }

    val weekdays = if (isPersian) {
        listOf(
            stringResource(R.string.calendar_sat),
            stringResource(R.string.calendar_sun),
            stringResource(R.string.calendar_mon),
            stringResource(R.string.calendar_tue),
            stringResource(R.string.calendar_wed),
            stringResource(R.string.calendar_thu),
            stringResource(R.string.calendar_fri)
        )
    } else {
        listOf(
            stringResource(R.string.calendar_mon),
            stringResource(R.string.calendar_tue),
            stringResource(R.string.calendar_wed),
            stringResource(R.string.calendar_thu),
            stringResource(R.string.calendar_fri),
            stringResource(R.string.calendar_sat),
            stringResource(R.string.calendar_sun)
        )
    }

    val selectedKind = getCalendarDayKind(
        date = selectedDate,
        cycles = cycles,
        prediction = prediction
    )

    val selectedEvents = events.filter { event ->
        event.containsDate(selectedDate)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
        ) {
            Text(
                text = stringResource(R.string.calendar_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(5.dp))

            Text(
                text = stringResource(R.string.calendar_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MonthNavigationButton(
                    text = "‹",
                    description = stringResource(R.string.calendar_previous_month),
                    onClick = {
                        val newMonth = shiftMonth(
                            monthStart,
                            -1,
                            language
                        )
                        monthStart = newMonth
                        selectedDate = newMonth
                        onDateSelected(newMonth)
                    }
                )

                Text(
                    text = monthTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                MonthNavigationButton(
                    text = "›",
                    description = stringResource(R.string.calendar_next_month),
                    onClick = {
                        val newMonth = shiftMonth(
                            monthStart,
                            1,
                            language
                        )
                        monthStart = newMonth
                        selectedDate = newMonth
                        onDateSelected(newMonth)
                    }
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                weekdays.forEach { weekday ->
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = weekday,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            calendarDays.chunked(7).forEach { week ->
                Row(modifier = Modifier.fillMaxWidth()) {
                    week.forEach { date ->
                        if (date == null) {
                            Spacer(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                            )
                        } else {
                            val kind = getCalendarDayKind(
                                date = date,
                                cycles = cycles,
                                prediction = prediction
                            )

                            val displayDay = if (isPersian) {
                                LunaJalaliCalendar
                                    .fromGregorian(date)
                                    .day
                                    .toString()
                                    .toPersianDigits()
                            } else {
                                date.dayOfMonth.toString()
                            }

                            val eventTypes = events
                                .filter { it.containsDate(date) }
                                .map { it.type }
                                .distinct()

                            CalendarDayCell(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f),
                                day = displayDay,
                                kind = kind,
                                isSelected = date == selectedDate,
                                isToday = date == today,
                                isEnabled = true,
                                hasDailyLog = date in dailyLogDates,
                                eventTypes = eventTypes,
                                onClick = {
                                    selectedDate = date
                                    onDateSelected(date)
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            CalendarLegend()

            Spacer(modifier = Modifier.height(18.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        MaterialTheme.colorScheme.surfaceVariant.copy(
                            alpha = 0.45f
                        )
                    )
                    .padding(14.dp)
            ) {
                Column {
                    Text(
                        text = LunaDateFormatter.format(
                            selectedDate,
                            language
                        ),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(5.dp))

                    Text(
                        text = when (selectedKind) {
                            CalendarDayKind.PERIOD ->
                                stringResource(R.string.calendar_status_period)

                            CalendarDayKind.PREDICTED_PERIOD ->
                                stringResource(R.string.calendar_status_predicted)

                            CalendarDayKind.FERTILE ->
                                stringResource(R.string.calendar_status_fertile)

                            CalendarDayKind.OVULATION ->
                                stringResource(R.string.calendar_status_ovulation)

                            CalendarDayKind.NONE ->
                                stringResource(R.string.calendar_status_none)
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (selectedEvents.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            MaterialTheme.colorScheme.surfaceVariant.copy(
                                alpha = 0.45f
                            )
                        )
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = stringResource(R.string.calendar_events_title),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    selectedEvents.forEach { event ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 5.dp)
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(calendarEventColor(event.type))
                            )

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = event.title
                                        ?: stringResource(
                                            event.type.calendarTitleResource()
                                        ),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                event.description
                                    ?.takeIf { it.isNotBlank() }
                                    ?.let { description ->
                                        Text(
                                            text = description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                if (event.isEstimated) {
                                    Text(
                                        text = stringResource(
                                            R.string.calendar_event_estimated
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (currentDailyLog != null) {
                DailyLogSummaryCard(
                    log = currentDailyLog,
                    onEditClick = {
                        onOpenDailyLog(selectedDate)
                    }
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            MaterialTheme.colorScheme.surfaceVariant.copy(
                                alpha = 0.45f
                            )
                        )
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.calendar_daily_log_empty),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    TextButton(
                        onClick = {
                            onOpenDailyLog(selectedDate)
                        }
                    ) {
                        Text(
                            text = stringResource(R.string.calendar_daily_log_add)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = stringResource(R.string.calendar_disclaimer),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun DailyLogSummaryCard(
    log: DailyLog,
    onEditClick: () -> Unit
) {
    val bleedingLabel = when (log.bleedingIntensity) {
        "NONE" -> stringResource(R.string.daily_log_none)
        "LIGHT" -> stringResource(R.string.daily_log_light)
        "MEDIUM" -> stringResource(R.string.daily_log_medium)
        "HEAVY" -> stringResource(R.string.daily_log_heavy)
        else -> null
    }

    val moodLabel = when (log.mood) {
        "HAPPY" -> stringResource(R.string.daily_log_happy)
        "CALM" -> stringResource(R.string.daily_log_calm)
        "ANXIOUS" -> stringResource(R.string.daily_log_anxious)
        "SAD" -> stringResource(R.string.daily_log_sad)
        "IRRITABLE" -> stringResource(R.string.daily_log_irritable)
        else -> null
    }

    val symptomLabels = log.symptoms
        .split(",")
        .mapNotNull { symptom ->
            when (symptom.trim()) {
                "CRAMPS" -> stringResource(R.string.daily_log_cramps)
                "BACK_PAIN" -> stringResource(R.string.daily_log_back_pain)
                "HEADACHE" -> stringResource(R.string.daily_log_headache)
                "BLOATING" -> stringResource(R.string.daily_log_bloating)
                "BREAST_TENDERNESS" ->
                    stringResource(R.string.daily_log_breast_tenderness)
                "FATIGUE" -> stringResource(R.string.daily_log_fatigue)
                "ACNE" -> stringResource(R.string.daily_log_acne)
                else -> null
            }
        }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(
                MaterialTheme.colorScheme.surfaceVariant.copy(
                    alpha = 0.45f
                )
            )
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = stringResource(R.string.calendar_daily_log_title),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )

        if (bleedingLabel != null) {
            DailyLogSummaryRow(
                title = stringResource(R.string.daily_log_bleeding_title),
                value = bleedingLabel
            )
        }

        if (moodLabel != null) {
            DailyLogSummaryRow(
                title = stringResource(R.string.daily_log_mood_title),
                value = moodLabel
            )
        }

        if (log.energyLevel != null) {
            DailyLogSummaryRow(
                title = stringResource(R.string.daily_log_energy_title),
                value = stringResource(
                    R.string.daily_log_selected_rating,
                    log.energyLevel
                )
            )
        }

        if (log.sleepQuality != null) {
            DailyLogSummaryRow(
                title = stringResource(R.string.daily_log_sleep_title),
                value = stringResource(
                    R.string.daily_log_selected_rating,
                    log.sleepQuality
                )
            )
        }

        if (symptomLabels.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.calendar_daily_log_symptoms),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(
                    text = symptomLabels.joinToString(" • "),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        log.note?.takeIf { it.isNotBlank() }?.let { note ->
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.calendar_daily_log_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(
                    text = note,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        TextButton(
            onClick = onEditClick,
            modifier = Modifier.align(Alignment.End)
        ) {
            Text(
                text = stringResource(R.string.calendar_daily_log_edit)
            )
        }
    }
}

@Composable
private fun DailyLogSummaryRow(
    title: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun MonthNavigationButton(
    text: String,
    description: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 26.sp,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Light
        )
    }
}

@Composable
private fun calendarEventColor(type: CalendarEventType): Color {
    return when (type) {
        CalendarEventType.PREGNANCY_APPOINTMENT ->
            MaterialTheme.colorScheme.primary

        CalendarEventType.PREGNANCY_WEEK ->
            MaterialTheme.colorScheme.secondary

        CalendarEventType.PREGNANCY_MILESTONE ->
            MaterialTheme.colorScheme.tertiary
    }
}

@Composable
private fun CalendarDayCell(
    modifier: Modifier,
    day: String,
    kind: CalendarDayKind,
    isSelected: Boolean,
    isToday: Boolean,
    isEnabled: Boolean,
    hasDailyLog: Boolean = false,
    onClick: () -> Unit,
    eventTypes: List<CalendarEventType> = emptyList()
) {
    val backgroundColor = when (kind) {
        CalendarDayKind.PERIOD ->
            MaterialTheme.colorScheme.errorContainer

        CalendarDayKind.PREDICTED_PERIOD ->
            MaterialTheme.colorScheme.primaryContainer

        CalendarDayKind.FERTILE ->
            MaterialTheme.colorScheme.secondaryContainer

        CalendarDayKind.OVULATION ->
            MaterialTheme.colorScheme.tertiaryContainer

        CalendarDayKind.NONE ->
            Color.Transparent
    }

    val textColor = when (kind) {
        CalendarDayKind.PERIOD ->
            MaterialTheme.colorScheme.onErrorContainer

        CalendarDayKind.PREDICTED_PERIOD ->
            MaterialTheme.colorScheme.onPrimaryContainer

        CalendarDayKind.FERTILE ->
            MaterialTheme.colorScheme.onSecondaryContainer

        CalendarDayKind.OVULATION ->
            MaterialTheme.colorScheme.onTertiaryContainer

        CalendarDayKind.NONE ->
            MaterialTheme.colorScheme.onSurface
    }

    Box(
        modifier = modifier
            .padding(2.dp)
            .clip(CircleShape)
            .background(backgroundColor)
            .then(
                if (isSelected) {
                    Modifier.border(
                        width = 2.dp,
                        color = MaterialTheme.colorScheme.primary,
                        shape = CircleShape
                    )
                } else {
                    Modifier
                }
            )
            .clickable(
                enabled = isEnabled,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = day,
                fontSize = 13.sp,
                fontWeight = if (isSelected || isToday) {
                    FontWeight.Bold
                } else {
                    FontWeight.Normal
                },
                color = if (isEnabled) {
                    textColor
                } else {
                    textColor.copy(alpha = 0.35f)
                }
            )

            if (eventTypes.isNotEmpty()) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    eventTypes.take(3).forEach { type ->
                        Box(
                            modifier = Modifier
                                .size(4.dp)
                                .clip(CircleShape)
                                .background(calendarEventColor(type))
                        )
                    }
                }
            }

            if (isToday) {
                Spacer(modifier = Modifier.height(2.dp))
                Box(
                    modifier = Modifier
                        .size(3.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                )
            }
        }

        if (hasDailyLog) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 3.dp)
                    .size(5.dp)
                    .background(
                        color = MaterialTheme.colorScheme.tertiary,
                        shape = CircleShape
                    )
            )
        }
    }
}

@Composable
private fun CalendarLegend() {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LegendItem(
                modifier = Modifier.weight(1f),
                color = MaterialTheme.colorScheme.errorContainer,
                text = stringResource(R.string.calendar_legend_period)
            )

            LegendItem(
                modifier = Modifier.weight(1f),
                color = MaterialTheme.colorScheme.primaryContainer,
                text = stringResource(R.string.calendar_legend_predicted)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LegendItem(
                modifier = Modifier.weight(1f),
                color = MaterialTheme.colorScheme.secondaryContainer,
                text = stringResource(R.string.calendar_legend_fertile)
            )

            LegendItem(
                modifier = Modifier.weight(1f),
                color = MaterialTheme.colorScheme.tertiaryContainer,
                text = stringResource(R.string.calendar_legend_ovulation)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            EventLegendItem(
                modifier = Modifier.weight(1f),
                type = CalendarEventType.PREGNANCY_APPOINTMENT,
                text = stringResource(R.string.calendar_event_appointment)
            )

            EventLegendItem(
                modifier = Modifier.weight(1f),
                type = CalendarEventType.PREGNANCY_WEEK,
                text = stringResource(R.string.calendar_event_pregnancy_week)
            )

            EventLegendItem(
                modifier = Modifier.weight(1f),
                type = CalendarEventType.PREGNANCY_MILESTONE,
                text = stringResource(R.string.calendar_event_pregnancy_milestone)
            )
        }
    }
}

@Composable
private fun EventLegendItem(
    modifier: Modifier,
    type: CalendarEventType,
    text: String
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(calendarEventColor(type))
        )

        Text(
            text = text,
            fontSize = 9.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun LegendItem(
    modifier: Modifier,
    color: Color,
    text: String
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(11.dp)
                .clip(CircleShape)
                .background(color)
        )

        Spacer(modifier = Modifier.size(6.dp))

        Text(
            text = text,
            fontSize = 10.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun getCalendarDayKind(
    date: LocalDate,
    cycles: List<CycleRecord>,
    prediction: CyclePrediction
): CalendarDayKind {
    val isRecordedPeriod = cycles.any { cycle ->
        val endDate = cycle.endDate ?: cycle.startDate
        !date.isBefore(cycle.startDate) && !date.isAfter(endDate)
    }

    if (isRecordedPeriod) {
        return CalendarDayKind.PERIOD
    }

    val predictedStart = prediction.nextPeriodStartDate
    val predictedEnd = prediction.nextPeriodEndDate

    if (
        predictedStart != null &&
        predictedEnd != null &&
        date in predictedStart..predictedEnd
    ) {
        return CalendarDayKind.PREDICTED_PERIOD
    }

    if (date == prediction.ovulationDate) {
        return CalendarDayKind.OVULATION
    }

    val fertileStart = prediction.fertileWindowStartDate
    val fertileEnd = prediction.fertileWindowEndDate

    if (
        fertileStart != null &&
        fertileEnd != null &&
        date in fertileStart..fertileEnd
    ) {
        return CalendarDayKind.FERTILE
    }

    return CalendarDayKind.NONE
}

private fun getMonthStart(
    date: LocalDate,
    language: String
): LocalDate {
    return if (language == AppLanguage.PERSIAN) {
        val jalali = LunaJalaliCalendar.fromGregorian(date)
        LunaJalaliCalendar.toGregorian(
            JalaliDate(
                year = jalali.year,
                month = jalali.month,
                day = 1
            )
        )
    } else {
        date.withDayOfMonth(1)
    }
}

private fun shiftMonth(
    currentMonth: LocalDate,
    amount: Int,
    language: String
): LocalDate {
    if (language != AppLanguage.PERSIAN) {
        return currentMonth.plusMonths(amount.toLong()).withDayOfMonth(1)
    }

    val current = LunaJalaliCalendar.fromGregorian(currentMonth)

    var year = current.year
    var month = current.month + amount

    while (month < 1) {
        month += 12
        year--
    }

    while (month > 12) {
        month -= 12
        year++
    }

    return LunaJalaliCalendar.toGregorian(
        JalaliDate(
            year = year,
            month = month,
            day = 1
        )
    )
}

private fun CalendarEventType.calendarTitleResource(): Int {
    return when (this) {
        CalendarEventType.PREGNANCY_WEEK ->
            R.string.calendar_event_pregnancy_week

        CalendarEventType.PREGNANCY_MILESTONE ->
            R.string.calendar_event_pregnancy_milestone

        CalendarEventType.PREGNANCY_APPOINTMENT ->
            R.string.calendar_event_appointment
    }
}
