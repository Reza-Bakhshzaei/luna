package com.luna.womenshealth.core.localization

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Calendar conversion utilities for the Persian (Jalali) calendar.
 * Dates are converted at the UI boundary; persist LocalDate (Gregorian) in Room.
 */
data class JalaliDate(
    val year: Int,
    val month: Int,
    val day: Int
)

object LunaJalaliCalendar {

    val monthNames = listOf(
        "فروردین", "اردیبهشت", "خرداد", "تیر",
        "مرداد", "شهریور", "مهر", "آبان",
        "آذر", "دی", "بهمن", "اسفند"
    )

    private val englishFormatter =
        DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH)

    fun fromGregorian(date: LocalDate): JalaliDate =
        gregorianToJalali(date.year, date.monthValue, date.dayOfMonth)

    fun toGregorian(date: JalaliDate): LocalDate {
        require(date.month in 1..12) { "Jalali month must be between 1 and 12." }
        require(date.day in 1..daysInMonth(date.year, date.month)) {
            "Invalid day for the selected Jalali month."
        }

        var jy = date.year + 1595
        var days = -355668L +
                365L * jy +
                (jy / 33) * 8L +
                ((jy % 33 + 3) / 4) +
                date.day

        days += if (date.month < 7) {
            (date.month - 1) * 31L
        } else {
            (date.month - 7) * 30L + 186L
        }

        var gy = (400L * (days / 146097L)).toInt()
        days %= 146097L

        if (days > 36524L) {
            gy += (100L * ((days - 1L) / 36524L)).toInt()
            days = (days - 1L) % 36524L
            if (days >= 365L) days++
        }

        gy += (4L * (days / 1461L)).toInt()
        days %= 1461L

        if (days > 365L) {
            gy += ((days - 1L) / 365L).toInt()
            days = (days - 1L) % 365L
        }

        var gd = days.toInt() + 1
        val monthLengths = intArrayOf(
            31,
            if (isGregorianLeapYear(gy)) 29 else 28,
            31, 30, 31, 30, 31, 31, 30, 31, 30, 31
        )

        var gm = 1
        while (gm <= 12 && gd > monthLengths[gm - 1]) {
            gd -= monthLengths[gm - 1]
            gm++
        }

        return LocalDate.of(gy, gm, gd)
    }

    fun gregorianToJalali(gy: Int, gm: Int, gd: Int): JalaliDate {
        require(gm in 1..12)
        require(gd in 1..LocalDate.of(gy, gm, 1).lengthOfMonth())

        val cumulativeGregorianDays = intArrayOf(
            0, 31, 59, 90, 120, 151,
            181, 212, 243, 273, 304, 334
        )

        val gy2 = if (gm > 2) gy + 1 else gy
        var days = 355666L +
                365L * gy +
                (gy2 + 3) / 4 -
                (gy2 + 99) / 100 +
                (gy2 + 399) / 400 +
                gd +
                cumulativeGregorianDays[gm - 1]

        var jy = -1595 + (33L * (days / 12053L)).toInt()
        days %= 12053L
        jy += (4L * (days / 1461L)).toInt()
        days %= 1461L

        if (days > 365L) {
            jy += ((days - 1L) / 365L).toInt()
            days = (days - 1L) % 365L
        }

        val jm: Int
        val jd: Int
        if (days < 186L) {
            jm = 1 + (days / 31L).toInt()
            jd = 1 + (days % 31L).toInt()
        } else {
            jm = 7 + ((days - 186L) / 30L).toInt()
            jd = 1 + ((days - 186L) % 30L).toInt()
        }

        return JalaliDate(jy, jm, jd)
    }

    fun daysInMonth(year: Int, month: Int): Int {
        require(month in 1..12)
        return when (month) {
            in 1..6 -> 31
            in 7..11 -> 30
            else -> {
                val thisYearStart = toGregorian(JalaliDate(year, 1, 1))
                val nextYearStart = toGregorian(JalaliDate(year + 1, 1, 1))
                (nextYearStart.toEpochDay() - thisYearStart.toEpochDay()).toInt() - 336
            }
        }
    }

    fun format(date: LocalDate, language: String): String {
        return if (language == AppLanguage.PERSIAN) {
            val jalali = fromGregorian(date)
            "${jalali.day.toString().toPersianDigits()} " +
                    "${monthNames[jalali.month - 1]} " +
                    jalali.year.toString().toPersianDigits()
        } else {
            date.format(englishFormatter)
        }
    }

    fun formatDigits(value: Int, language: String): String =
        if (language == AppLanguage.PERSIAN) value.toString().toPersianDigits()
        else value.toString()

    fun String.toPersianDigits(): String {
        val digits = charArrayOf(
            '۰', '۱', '۲', '۳', '۴',
            '۵', '۶', '۷', '۸', '۹'
        )
        return map { char ->
            if (char in '0'..'9') digits[char - '0'] else char
        }.joinToString("")
    }

    private fun isGregorianLeapYear(year: Int): Boolean =
        year % 4 == 0 && (year % 100 != 0 || year % 400 == 0)
}


/**
 * Backward-compatible formatter name used by the existing dashboard.
 */
object LunaDateFormatter {
    fun format(date: LocalDate, language: String): String =
        LunaJalaliCalendar.format(date, language)
}
