
package com.luna.womenshealth.feature.cycle

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.luna.womenshealth.core.localization.AppLanguage
import com.luna.womenshealth.core.localization.JalaliDate
import com.luna.womenshealth.core.localization.LunaJalaliCalendar
import java.time.LocalDate
import java.time.Month
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.ceil

@Composable
fun LunaDatePickerDialog(
    initialDate: LocalDate,
    language: String,
    onDateSelected: (LocalDate) -> Unit,
    onDismiss: () -> Unit,
    title: String = if (language == AppLanguage.PERSIAN) {
        "انتخاب تاریخ"
    } else {
        "Select date"
    },
    minDate: LocalDate? = null,
    maxDate: LocalDate? = null
) {
    val persian = language == AppLanguage.PERSIAN

    val safeInitialDate = initialDate
        .let { date -> minDate?.let { if (date < it) it else date } ?: date }
        .let { date -> maxDate?.let { if (date > it) it else date } ?: date }

    val initialJalali = remember(safeInitialDate) {
        LunaJalaliCalendar.fromGregorian(safeInitialDate)
    }

    var displayYear by remember(safeInitialDate, language) {
        mutableIntStateOf(
            if (persian) initialJalali.year else safeInitialDate.year
        )
    }

    var displayMonth by remember(safeInitialDate, language) {
        mutableIntStateOf(
            if (persian) initialJalali.month else safeInitialDate.monthValue
        )
    }

    var selectedDate by remember(safeInitialDate) {
        mutableStateOf(safeInitialDate)
    }

    fun monthStart(year: Int, month: Int): LocalDate {
        return if (persian) {
            LunaJalaliCalendar.toGregorian(
                JalaliDate(year, month, 1)
            )
        } else {
            LocalDate.of(year, month, 1)
        }
    }

    fun previousMonth(year: Int, month: Int): Pair<Int, Int> {
        return if (month == 1) {
            (year - 1) to 12
        } else {
            year to (month - 1)
        }
    }

    fun nextMonth(year: Int, month: Int): Pair<Int, Int> {
        return if (month == 12) {
            (year + 1) to 1
        } else {
            year to (month + 1)
        }
    }

    val currentMonthStart = monthStart(displayYear, displayMonth)
    val daysInMonth = if (persian) {
        LunaJalaliCalendar.daysInMonth(displayYear, displayMonth)
    } else {
        currentMonthStart.lengthOfMonth()
    }
    val currentMonthEnd = currentMonthStart.plusDays(
        (daysInMonth - 1).toLong()
    )

    val previous = previousMonth(displayYear, displayMonth)
    val previousMonthEnd = monthStart(previous.first, previous.second)
        .plusMonths(1)
        .minusDays(1)

    val next = nextMonth(displayYear, displayMonth)
    val nextMonthStart = monthStart(next.first, next.second)

    val canGoPrevious = minDate == null ||
            previousMonthEnd >= minDate

    val canGoNext = maxDate == null ||
            nextMonthStart <= maxDate

    val monthTitle = if (persian) {
        "${LunaJalaliCalendar.monthNames[displayMonth - 1]} " +
                LunaJalaliCalendar.formatDigits(displayYear, language)
    } else {
        "${Month.of(displayMonth).getDisplayName(TextStyle.FULL, Locale.ENGLISH)} $displayYear"
    }

    val leadingDays = if (persian) {
        (currentMonthStart.dayOfWeek.value + 1) % 7
    } else {
        currentMonthStart.dayOfWeek.value - 1
    }

    val weekdays = if (persian) {
        listOf("ش", "ی", "د", "س", "چ", "پ", "ج")
    } else {
        listOf("M", "T", "W", "T", "F", "S", "S")
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false
        )
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            border = BorderStroke(
                1.dp,
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
            )
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(Modifier.size(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    CalendarArrow(
                        text = if (persian) "›" else "‹",
                        enabled = canGoPrevious,
                        onClick = {
                            displayYear = previous.first
                            displayMonth = previous.second
                        }
                    )

                    Text(
                        text = monthTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    CalendarArrow(
                        text = if (persian) "‹" else "›",
                        enabled = canGoNext,
                        onClick = {
                            displayYear = next.first
                            displayMonth = next.second
                        }
                    )
                }

                Spacer(Modifier.size(16.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    weekdays.forEach { day ->
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = day,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                Spacer(Modifier.size(8.dp))

                val totalCells = leadingDays + daysInMonth
                val rowCount = ceil(totalCells / 7.0).toInt()

                repeat(rowCount) { row ->
                    Row(modifier = Modifier.fillMaxWidth()) {
                        repeat(7) { column ->
                            val day = row * 7 + column - leadingDays + 1

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .padding(2.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                if (day in 1..daysInMonth) {
                                    val cellDate = currentMonthStart.plusDays(
                                        (day - 1).toLong()
                                    )

                                    val isAllowed =
                                        (minDate == null || cellDate >= minDate) &&
                                                (maxDate == null || cellDate <= maxDate)

                                    val isSelected = cellDate == selectedDate
                                    val isToday = cellDate == LocalDate.now()

                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .then(
                                                if (isSelected) {
                                                    Modifier.background(
                                                        MaterialTheme.colorScheme.primary
                                                    )
                                                } else if (isToday && isAllowed) {
                                                    Modifier.border(
                                                        1.dp,
                                                        MaterialTheme.colorScheme.primary,
                                                        CircleShape
                                                    )
                                                } else {
                                                    Modifier
                                                }
                                            )
                                            .clickable(
                                                enabled = isAllowed
                                            ) {
                                                selectedDate = cellDate
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = LunaJalaliCalendar.formatDigits(
                                                day,
                                                language
                                            ),
                                            color = when {
                                                isSelected ->
                                                    MaterialTheme.colorScheme.onPrimary

                                                !isAllowed ->
                                                    MaterialTheme.colorScheme.onSurface
                                                        .copy(alpha = 0.25f)

                                                else ->
                                                    MaterialTheme.colorScheme.onSurface
                                            },
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = if (isSelected || isToday) {
                                                FontWeight.Bold
                                            } else {
                                                FontWeight.Normal
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.size(18.dp))

                Text(
                    text = LunaJalaliCalendar.format(
                        selectedDate,
                        language
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(Modifier.size(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            if (persian) "انصراف" else "Cancel"
                        )
                    }

                    Button(
                        onClick = {
                            onDateSelected(selectedDate)
                        },
                        enabled = (minDate == null || selectedDate >= minDate) &&
                                (maxDate == null || selectedDate <= maxDate),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Text(
                            if (persian) "تأیید تاریخ" else "Confirm"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarArrow(
    text: String,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(13.dp))
            .background(
                MaterialTheme.colorScheme.surfaceVariant.copy(
                    alpha = if (enabled) 1f else 0.4f
                )
            )
            .clickable(
                enabled = enabled,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(
                alpha = if (enabled) 1f else 0.35f
            ),
            fontWeight = FontWeight.Bold
        )
    }
}
