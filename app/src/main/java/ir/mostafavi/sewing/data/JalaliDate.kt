[18/09/1405 10:18 ق.ظ] Mostafavi 7357: package ir.mostafavi.sewing.data

import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

/**
 * Jalali date utilities.
 * Supports Persian and Arabic digits.
 */
object JalaliDate {

    private val breaks = intArrayOf(
        -61, 9, 38, 199, 426, 686, 756, 818,
        1111, 1181, 1210, 1635, 2060, 2097,
        2192, 2262, 2324, 2394, 2456, 3178
    )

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
            "^(\\d{4})[/-](\\d{1,2})[/-](\\d{1,2})$"
        ).matchEntire(digits) ?: return null

        val year = match.groupValues[1].toIntOrNull() ?: return null
        val month = match.groupValues[2].toIntOrNull() ?: return null
        val day = match.groupValues[3].toIntOrNull() ?: return null

        if (year !in 1300..1500 || month !in 1..12) return null

        val maxDay = when (month) {
            in 1..6 -> 31
            in 7..11 -> 30
            else -> if (isLeapYear(year)) 30 else 29
        }

        if (day !in 1..maxDay) return null

        return String.format(
            Locale.ROOT, "%04d/%02d/%02d",
            year, month, day
        )
    }

    private fun jalaliFromGregorian(
        gy: Int,
        gm: Int,
        gd: Int
    ): IntArray {
        val gDaysInMonth = intArrayOf(
            31, 28, 31, 30, 31, 30,
            31, 31, 30, 31, 30, 31
        )

        var jy = gy - 621
        var days = 0

        for (i in 0 until gm - 1) {
            days += gDaysInMonth[i]
        }

        days += gd

        val gregorianLeap =
            Calendar.getInstance().run {
                set(gy, Calendar.JANUARY, 1)
                getActualMaximum(Calendar.DAY_OF_YEAR) == 366
            }

        if (gregorianLeap && gm > 2) days++

        val newYear = if (isLeapYear(jy)) 366 else 365

        if (days <= 79) {
            jy--
            days += if (isLeapYear(jy)) 366 else 365
        } else {
            days -= 79
        }

        val month: Int
        val day: Int

        if (days <= 186) {
            month = (days - 1) / 31 + 1
            day = (days - 1) % 31 + 1
        } else {
            val remaining = days - 186
            month = (remaining - 1) / 30 + 7
            day = (remaining - 1) % 30 + 1
        }

        return intArrayOf(jy, month, day)
    }

    private fun currentJalaliDate(): IntArray {
        val calendar = Calendar.getInstance(
            TimeZone.getDefault(),
            Locale.ROOT
        )

        return jalaliFromGregorian(
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH) + 1,
            calendar.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun today(): String {
        val date = currentJalaliDate()
        return String.format(
            Locale.ROOT, "%04d/%02d/%02d",
            date[0], date[1], date[2]
        )
    }

    fun monthOf(epochMillis: Long): String {
        val calendar = Calendar.getInstance().apply {
            timeInMillis = epochMillis
        }

        val date = jalaliFromGregorian(
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH) + 1,
            calendar.get(Calendar.DAY_OF_MONTH)
        )

        return String.format(
            Locale.ROOT, "%04d/%02d",
            date[0], date[1]
        )
    }

    fun dateOf(epochMillis: Long): String {
        val calendar = Calendar.getInstance().apply {
            timeInMillis = epochMillis
        }

        val date = jalaliFromGregorian(
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH) + 1,
            calendar.get(Calendar.DAY_OF_MONTH)
        )

        return String.format(
            Locale.ROOT, "%04d/%02d/%02d",
            date[0], date[1], date[2]
        )
    }
[18/09/1405 10:18 ق.ظ] Mostafavi 7357: fun isLeapYear(jy: Int): Boolean {
        if (jy < breaks.first() || jy >= breaks.last()) {
            return false
        }

        var jp = breaks[0]
        var jump = 0
        var leapJ = -14

        for (i in 1 until breaks.size) {
            val jm = breaks[i]
            jump = jm - jp

            if (jy < jm) break

            leapJ += (jump / 33) * 8 + (jump % 33) / 4
            jp = jm
        }

        val n = jy - jp
        leapJ += (n / 33) * 8 + ((n % 33) + 3) / 4

        if (jump % 33 == 4 && jump - n == 4) {
            leapJ++
        }

        val gy = jy + 621
        val leapG =
            gy / 4 - ((gy / 100 + 1) * 3) / 4 - 150

        val march = 20 + leapJ - leapG

        var remainder = n
        if (jump - n < 6) {
            remainder = n - jump + ((jump + 4) / 33) * 33
        }

        var leap = (((remainder + 1) % 33) - 1) % 4
        if (leap == -1) leap = 4

        @Suppress("UNUSED_VARIABLE")
        val unusedMarch = march

        return leap == 0
    }
}
