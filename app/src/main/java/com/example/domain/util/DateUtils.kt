package com.example.domain.util

import com.example.domain.model.AppLanguage
import java.util.Calendar
import java.util.GregorianCalendar
import java.util.TimeZone

object DateUtils {
    private const val MILLIS_PER_DAY = 86_400_000L
    private val utcTimeZone: TimeZone = TimeZone.getTimeZone("UTC")

    private val shortMonthsEn = arrayOf(
        "Jan", "Feb", "Mar", "Apr", "May", "Jun",
        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
    )
    private val shortMonthsBn = arrayOf(
        "জানু", "ফেব্রু", "মার্চ", "এপ্রি", "মে", "জুন",
        "জুলা", "আগ", "সেপ্টে", "অক্টো", "নভে", "ডিসে"
    )
    private val fullMonthsEn = arrayOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )
    private val fullMonthsBn = arrayOf(
        "জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন",
        "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর"
    )
    private val shortDaysEn = arrayOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
    private val shortDaysBn = arrayOf("রবি", "সোম", "মঙ্গল", "বুধ", "বৃহ", "শুক্র", "শনি")

    data class DateParts(
        val year: Int,
        val month: Int, // 1..12
        val day: Int,   // 1..31
        val dayOfWeek: Int // Calendar.SUNDAY..Calendar.SATURDAY (1..7)
    )

    fun todayEpochDay(): Long {
        val cal = Calendar.getInstance()
        return of(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun currentTimeMinutes(): Int {
        val cal = Calendar.getInstance()
        return cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
    }

    fun of(year: Int, month: Int, day: Int): Long {
        val cal = GregorianCalendar(utcTimeZone).apply {
            clear()
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, day)
        }
        return cal.timeInMillis / MILLIS_PER_DAY
    }

    fun toParts(epochDay: Long): DateParts {
        val cal = GregorianCalendar(utcTimeZone).apply {
            timeInMillis = epochDay * MILLIS_PER_DAY
        }
        return DateParts(
            year = cal.get(Calendar.YEAR),
            month = cal.get(Calendar.MONTH) + 1,
            day = cal.get(Calendar.DAY_OF_MONTH),
            dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
        )
    }

    fun epochDayToUtcMillis(epochDay: Long): Long = epochDay * MILLIS_PER_DAY

    fun utcMillisToEpochDay(utcMillis: Long): Long =
        if (utcMillis >= 0) utcMillis / MILLIS_PER_DAY
        else (utcMillis - MILLIS_PER_DAY + 1) / MILLIS_PER_DAY

    fun startOfWeekEpochDay(epochDay: Long): Long {
        val parts = toParts(epochDay)
        val offsetFromMonday = when (parts.dayOfWeek) {
            Calendar.MONDAY -> 0
            Calendar.TUESDAY -> 1
            Calendar.WEDNESDAY -> 2
            Calendar.THURSDAY -> 3
            Calendar.FRIDAY -> 4
            Calendar.SATURDAY -> 5
            Calendar.SUNDAY -> 6
            else -> 0
        }
        return epochDay - offsetFromMonday
    }

    fun startOfMonthEpochDay(epochDay: Long): Long {
        val parts = toParts(epochDay)
        return of(parts.year, parts.month, 1)
    }

    fun endOfMonthEpochDay(epochDay: Long): Long {
        val parts = toParts(epochDay)
        val cal = GregorianCalendar(utcTimeZone).apply {
            clear()
            set(Calendar.YEAR, parts.year)
            set(Calendar.MONTH, parts.month - 1)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val maxDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        return of(parts.year, parts.month, maxDay)
    }

    fun startOfYearEpochDay(epochDay: Long): Long {
        val parts = toParts(epochDay)
        return of(parts.year, 1, 1)
    }

    fun endOfYearEpochDay(epochDay: Long): Long {
        val parts = toParts(epochDay)
        return of(parts.year, 12, 31)
    }

    fun addDays(epochDay: Long, days: Int): Long = epochDay + days

    fun addMonths(epochDay: Long, months: Int): Long {
        val parts = toParts(epochDay)
        val cal = GregorianCalendar(utcTimeZone).apply {
            clear()
            set(Calendar.YEAR, parts.year)
            set(Calendar.MONTH, parts.month - 1)
            set(Calendar.DAY_OF_MONTH, parts.day)
            add(Calendar.MONTH, months)
        }
        return cal.timeInMillis / MILLIS_PER_DAY
    }

    fun formatShortDate(epochDay: Long, language: AppLanguage): String {
        val p = toParts(epochDay)
        val dayStr = p.day.toString().padStart(2, '0')
        return if (language == AppLanguage.BN) {
            "${CurrencyFormatter.toBanglaDigits(dayStr)} ${shortMonthsBn[p.month - 1]}"
        } else {
            "$dayStr ${shortMonthsEn[p.month - 1]}"
        }
    }

    fun formatMediumDate(epochDay: Long, language: AppLanguage): String {
        val p = toParts(epochDay)
        val dayStr = p.day.toString().padStart(2, '0')
        val yearStr = p.year.toString()
        return if (language == AppLanguage.BN) {
            "${CurrencyFormatter.toBanglaDigits(dayStr)} ${shortMonthsBn[p.month - 1]} ${CurrencyFormatter.toBanglaDigits(yearStr)}"
        } else {
            "$dayStr ${shortMonthsEn[p.month - 1]} $yearStr"
        }
    }

    fun formatFullDateHeader(
        epochDay: Long,
        todayEpochDay: Long,
        language: AppLanguage
    ): String {
        return when (epochDay) {
            todayEpochDay -> {
                val label = if (language == AppLanguage.BN) "আজ" else "Today"
                "$label • ${formatShortDate(epochDay, language)}"
            }
            todayEpochDay - 1 -> {
                val label = if (language == AppLanguage.BN) "গতকাল" else "Yesterday"
                "$label • ${formatShortDate(epochDay, language)}"
            }
            else -> {
                val p = toParts(epochDay)
                val dow = if (language == AppLanguage.BN) shortDaysBn[p.dayOfWeek - 1] else shortDaysEn[p.dayOfWeek - 1]
                "$dow, ${formatMediumDate(epochDay, language)}"
            }
        }
    }

    fun formatIsoDate(epochDay: Long): String {
        val p = toParts(epochDay)
        return "${p.year.toString().padStart(4, '0')}-${p.month.toString().padStart(2, '0')}-${p.day.toString().padStart(2, '0')}"
    }

    fun formatMonthYear(year: Int, month: Int, language: AppLanguage): String {
        return if (language == AppLanguage.BN) {
            "${fullMonthsBn[month - 1]} ${CurrencyFormatter.toBanglaDigits(year.toString())}"
        } else {
            "${fullMonthsEn[month - 1]} $year"
        }
    }

    fun shortMonthLabel(month: Int, language: AppLanguage): String =
        if (language == AppLanguage.BN) shortMonthsBn[month - 1] else shortMonthsEn[month - 1]

    fun formatTime(timeMinutes: Int?, language: AppLanguage): String {
        if (timeMinutes == null) return ""
        val hour24 = (timeMinutes / 60).coerceIn(0, 23)
        val minute = (timeMinutes % 60).coerceIn(0, 59)
        val isPm = hour24 >= 12
        val hour12 = when (val h = hour24 % 12) {
            0 -> 12
            else -> h
        }
        val minStr = minute.toString().padStart(2, '0')
        val formatted = "$hour12:$minStr ${if (isPm) "PM" else "AM"}"
        return if (language == AppLanguage.BN) {
            val period = if (isPm) "অপরাহ্ণ" else "পূর্বাহ্ণ"
            "${CurrencyFormatter.toBanglaDigits("$hour12:$minStr")} $period"
        } else {
            formatted
        }
    }
}
