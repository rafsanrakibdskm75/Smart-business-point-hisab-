package com.example.domain.util

import com.example.domain.model.AppLanguage
import com.example.domain.model.CurrencyOption
import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.math.abs

object CurrencyFormatter {

    private val banglaDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')

    fun toBanglaDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            if (ch in '0'..'9') {
                sb.append(banglaDigits[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun toEnglishDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            val idx = banglaDigits.indexOf(ch)
            if (idx >= 0) sb.append(('0' + idx)) else sb.append(ch)
        }
        return sb.toString()
    }

    /**
     * Parses user-entered currency string (supports English or Bangla digits, optional decimal up to 2 digits)
     * into exact minor units (100 minor = 1.00 major). Returns null if invalid or negative.
     */
    fun parseAmountToMinor(rawInput: String): Long? {
        val normalized = toEnglishDigits(rawInput)
            .trim()
            .replace(",", "")
            .replace(" ", "")
        if (normalized.isEmpty()) return null
        if (normalized.startsWith("-")) return null
        if (!normalized.matches(Regex("^\\d+(\\.\\d{1,2})?$"))) return null
        return try {
            val bd = BigDecimal(normalized)
            val minor = bd.movePointRight(2).setScale(0, RoundingMode.UNNECESSARY)
            minor.longValueExact()
        } catch (_: Exception) {
            null
        }
    }

    fun minorToEditableString(amountMinor: Long): String {
        val bd = BigDecimal.valueOf(amountMinor).movePointLeft(2)
        return if (amountMinor % 100L == 0L) {
            bd.setScale(0, RoundingMode.UNNECESSARY).toPlainString()
        } else {
            bd.stripTrailingZeros().toPlainString()
        }
    }

    fun formatMinor(
        amountMinor: Long,
        currency: CurrencyOption,
        language: AppLanguage,
        showPlusSign: Boolean = false,
        compactWhole: Boolean = true
    ): String {
        val sign = when {
            amountMinor < 0 -> "-"
            showPlusSign && amountMinor > 0 -> "+"
            else -> ""
        }
        val absMinor = abs(amountMinor)
        val whole = absMinor / 100L
        val frac = (absMinor % 100L).toInt()
        val groupedWhole = formatGroupedInteger(whole, currency == CurrencyOption.BDT || currency == CurrencyOption.INR)
        val numberStr = if (compactWhole && frac == 0) {
            groupedWhole
        } else {
            "$groupedWhole.${frac.toString().padStart(2, '0')}"
        }
        val localizedNumber = if (language == AppLanguage.BN) toBanglaDigits(numberStr) else numberStr
        return "$sign${currency.symbol} $localizedNumber"
    }

    fun formatSignedNoSymbol(
        amountMinor: Long,
        language: AppLanguage,
        showPlusSign: Boolean = true
    ): String {
        val sign = when {
            amountMinor < 0 -> "-"
            showPlusSign && amountMinor > 0 -> "+"
            else -> ""
        }
        val absMinor = abs(amountMinor)
        val whole = absMinor / 100L
        val frac = (absMinor % 100L).toInt()
        val groupedWhole = formatGroupedInteger(whole, southAsianGrouping = true)
        val numberStr = if (frac == 0) groupedWhole else "$groupedWhole.${frac.toString().padStart(2, '0')}"
        val localized = if (language == AppLanguage.BN) toBanglaDigits(numberStr) else numberStr
        return "$sign$localized"
    }

    fun formatPlainDecimal(amountMinor: Long): String {
        return BigDecimal.valueOf(amountMinor).movePointLeft(2).setScale(2, RoundingMode.HALF_UP).toPlainString()
    }

    private fun formatGroupedInteger(value: Long, southAsianGrouping: Boolean): String {
        val digits = value.toString()
        if (digits.length <= 3) return digits
        return if (southAsianGrouping) {
            // South Asian grouping: 1,23,45,678
            val lastThree = digits.takeLast(3)
            val remaining = digits.dropLast(3)
            val sb = StringBuilder()
            var count = 0
            for (i in remaining.length - 1 downTo 0) {
                sb.append(remaining[i])
                count++
                if (count % 2 == 0 && i != 0) {
                    sb.append(',')
                }
            }
            "${sb.reverse()},$lastThree"
        } else {
            // International grouping: 1,234,567
            val sb = StringBuilder()
            var count = 0
            for (i in digits.length - 1 downTo 0) {
                sb.append(digits[i])
                count++
                if (count % 3 == 0 && i != 0) {
                    sb.append(',')
                }
            }
            sb.reverse().toString()
        }
    }
}
