
package ir.mostafavi.sewing.data

import android.icu.util.Calendar
import android.icu.util.ULocale
import java.util.Locale
import java.util.TimeZone

/**
 * Jalali date utilities.
 * Supports Persian and Arabic digits.
 */
object JalaliDate {

    private val persianLocale = ULocale("fa_IR@calendar=persian")

    private fun newCalendar(): Calendar {
        return Calendar.getInstance(
            TimeZone.getDefault(),
            persianLocale
        )
    }

    private fun formatDate(year: Int, month: Int, day: Int): String {
        return String.format(
            Locale.ROOT,
            "%04d/%02d/%02d",
            year,
            month,
            day
        )
    }

    fun normalize(input: String): String? {
        val digits = input.trim().map { ch ->
            when (ch) {
                in '۰'..'۹' ->
                    ('0'.code + ch.code - '۰'.code).toChar()

                in '٠'..'٩' ->
                    ('0'.code + ch.code - '٠'.code).toChar()

                else -> ch
            }
        }.joinToString("")

        val match = Regex(
            """^(\d{4})[/-](\d{1,2})[/-](\d{1,2})$"""
        ).matchEntire(digits) ?: return null

        val year = match.groupValues[1].toIntOrNull() ?: return null
        val month = match.groupValues[2].toIntOrNull() ?: return null
        val day = match.groupValues[3].toIntOrNull() ?: return null

        if (year !in 1300..1500 || month !in 1..12) {
            return null
        }

        val maxDay = when (month) {
            in 1..6 -> 31
            in 7..11 -> 30
            else -> if (isLeapYear(year)) 30 else 29
        }

        if (day !in 1..maxDay) {
            return null
        }

        return formatDate(year, month, day)
    }

    fun isLeapYear(jy: Int): Boolean {
        val calendar = newCalendar()

        calendar.clear()
        calendar.set(Calendar.YEAR, jy)
        calendar.set(Calendar.MONTH, 11)
        calendar.set(Calendar.DAY_OF_MONTH, 1)

        return calendar.getActualMaximum(Calendar.DAY_OF_MONTH) == 30
    }

    fun today(): String {
        val calendar = newCalendar()

        return formatDate(
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH) + 1,
            calendar.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun monthOf(epochMillis: Long): String {
        val calendar = newCalendar()
        calendar.timeInMillis = epochMillis

        return String.format(
            Locale.ROOT,
            "%04d/%02d",
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH) + 1
        )
    }

    fun dateOf(epochMillis: Long): String {
        val calendar = newCalendar()
        calendar.timeInMillis = epochMillis

        return formatDate(
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH) + 1,
            calendar.get(Calendar.DAY_OF_MONTH)
        )
    }
}
