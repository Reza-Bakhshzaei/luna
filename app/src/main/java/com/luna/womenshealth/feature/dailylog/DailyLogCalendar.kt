
package com.luna.womenshealth.feature.dailylog

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.luna.womenshealth.R
import com.luna.womenshealth.core.localization.AppLanguage
import com.luna.womenshealth.core.localization.JalaliDate
import com.luna.womenshealth.core.localization.LunaJalaliCalendar
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.TextStyle
import java.time.temporal.WeekFields
import java.util.Locale

@Composable
fun DailyLogCalendar(
    selectedDate: LocalDate,
    loggedDates: Set<LocalDate>,
    language: String,
    onDateSelected: (LocalDate) -> Unit
) {
    val isPersian = language == AppLanguage.PERSIAN

    val locale = remember(language) {
        Locale.forLanguageTag(language)
    }

    val firstDayOfWeek = remember(language, locale) {
        if (isPersian) {
            DayOfWeek.SATURDAY
        } else {
            WeekFields.of(locale).firstDayOfWeek
        }
    }

    // Always keep the displayed month aligned with the selected date.
    var displayedMonthStart by remember {
        mutableStateOf(
            jalaliMonthStart(selectedDate)
        )
    }

    LaunchedEffect(selectedDate) {
        displayedMonthStart = jalaliMonthStart(selectedDate)
    }

    val jalaliMonth = remember(displayedMonthStart) {
        LunaJalaliCalendar.fromGregorian(displayedMonthStart)
    }

    val weekdays = remember(language, firstDayOfWeek) {
        (0..6).map { offset ->
            firstDayOfWeek
                .plus(offset.toLong())
                .getDisplayName(
                    TextStyle.SHORT,
                    locale
                )
        }
    }

    val offset = remember(displayedMonthStart, firstDayOfWeek) {
        (
                displayedMonthStart.dayOfWeek.value -
                        firstDayOfWeek.value + 7
                ) % 7
    }

    val calendarStart = remember(displayedMonthStart, offset) {
        displayedMonthStart.minusDays(offset.toLong())
    }

    val calendarDates = remember(calendarStart) {
        (0 until 42).map { index ->
            calendarStart.plusDays(index.toLong())
        }
    }

    val monthTitle = remember(jalaliMonth, displayedMonthStart, language) {
        if (isPersian) {
            val monthName =
                LunaJalaliCalendar.monthNames[jalaliMonth.month - 1]

            "${monthName} ${
                LunaJalaliCalendar.formatDigits(
                    jalaliMonth.year,
                    language
                )
            }"
        } else {
            displayedMonthStart.format(
                java.time.format.DateTimeFormatter.ofPattern(
                    "MMMM yyyy",
                    Locale.ENGLISH
                )
            )
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // Month navigation
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = {
                        val previousMonth = if (jalaliMonth.month == 1) {
                            JalaliDate(
                                year = jalaliMonth.year - 1,
                                month = 12,
                                day = 1
                            )
                        } else {
                            JalaliDate(
                                year = jalaliMonth.year,
                                month = jalaliMonth.month - 1,
                                day = 1
                            )
                        }

                        displayedMonthStart =
                            LunaJalaliCalendar.toGregorian(previousMonth)
                    }
                ) {
                    Text(
                        text = "‹",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Text(
                    text = monthTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                IconButton(
                    onClick = {
                        val nextMonth = if (jalaliMonth.month == 12) {
                            JalaliDate(
                                year = jalaliMonth.year + 1,
                                month = 1,
                                day = 1
                            )
                        } else {
                            JalaliDate(
                                year = jalaliMonth.year,
                                month = jalaliMonth.month + 1,
                                day = 1
                            )
                        }

                        displayedMonthStart =
                            LunaJalaliCalendar.toGregorian(nextMonth)
                    }
                ) {
                    Text(
                        text = "›",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Weekday names
            Row(
                modifier = Modifier.fillMaxWidth()
            ) {
                weekdays.forEach { day ->
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = day,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Calendar days
            calendarDates.chunked(7).forEach { week ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    week.forEach { date ->
                        val dateJalali =
                            LunaJalaliCalendar.fromGregorian(date)

                        val isCurrentMonth =
                            dateJalali.year == jalaliMonth.year &&
                                    dateJalali.month == jalaliMonth.month

                        val isSelected = date == selectedDate
                        val hasLog = date in loggedDates

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isSelected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.surface
                                    }
                                )
                                .then(
                                    if (hasLog && !isSelected) {
                                        Modifier.border(
                                            width = 1.dp,
                                            color = MaterialTheme.colorScheme.primary.copy(
                                                alpha = 0.5f
                                            ),
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                    } else {
                                        Modifier
                                    }
                                )
                                .clickable {
                                    onDateSelected(date)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = LunaJalaliCalendar.formatDigits(
                                        dateJalali.day,
                                        language
                                    ),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (isSelected) {
                                        FontWeight.Bold
                                    } else {
                                        FontWeight.Normal
                                    },
                                    color = when {
                                        isSelected ->
                                            MaterialTheme.colorScheme.onPrimary

                                        !isCurrentMonth ->
                                            MaterialTheme.colorScheme.onSurface.copy(
                                                alpha = 0.3f
                                            )

                                        else ->
                                            MaterialTheme.colorScheme.onSurface
                                    }
                                )

                                Box(
                                    modifier = Modifier
                                        .size(5.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                hasLog && isSelected ->
                                                    MaterialTheme.colorScheme.onPrimary

                                                hasLog ->
                                                    MaterialTheme.colorScheme.primary

                                                else ->
                                                    MaterialTheme.colorScheme.surface
                                            }
                                        )
                                )
                            }
                        }
                    }
                }
            }

            // Calendar legend
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                )

                Text(
                    text = stringResource(
                        R.string.daily_log_calendar_has_entry
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private fun jalaliMonthStart(date: LocalDate): LocalDate {
    val jalali = LunaJalaliCalendar.fromGregorian(date)

    return LunaJalaliCalendar.toGregorian(
        JalaliDate(
            year = jalali.year,
            month = jalali.month,
            day = 1
        )
    )
}
