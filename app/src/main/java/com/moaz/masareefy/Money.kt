package com.moaz.masareefy

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.abs

/** تحويل وطباعة المبالغ. كل حاجة بالقروش: 12.50 جنيه = 1250. */
object Money {

    private val groupedFormat = DecimalFormat("#,##0", DecimalFormatSymbols(Locale.US))
    private val plainFormat = DecimalFormat("0", DecimalFormatSymbols(Locale.US))

    /** الأرقام العربية والفارسية والفواصل العربية تتحول لأرقام عادية. */
    fun normalizeDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (c in input) {
            sb.append(
                when (c) {
                    in '\u0660'..'\u0669' -> ('0' + (c - '\u0660'))
                    in '\u06F0'..'\u06F9' -> ('0' + (c - '\u06F0'))
                    '\u066B' -> '.'
                    '\u066C' -> ','
                    else -> c
                }
            )
        }
        return sb.toString()
    }

    /** "1,234.5" أو "١٢٣٤.٥" -> 123450 قرش. null لو المدخل مش مبلغ مفهوم. */
    fun parseToPiastres(input: String): Long? {
        var s = normalizeDigits(input).trim().replace(" ", "")
        if (s.isEmpty()) return null
        s = s.replace(",", "")
        if (s.count { it == '.' } > 1) return null
        if (!s.matches(Regex("^\\d*\\.?\\d*$"))) return null
        val intPart = s.substringBefore('.')
        val fracPart = s.substringAfter('.', "")
        if (intPart.isEmpty() && fracPart.isEmpty()) return null
        val whole = if (intPart.isEmpty()) 0L else intPart.toLongOrNull() ?: return null
        if (whole > 999_999_999L) return null
        val frac = (fracPart + "00").take(2).toLongOrNull() ?: 0L
        return whole * 100 + frac
    }

    /** 123450 -> "1,234.50" أو "1,234" لو مفيش قروش. */
    fun format(piastres: Long, grouped: Boolean = true): String {
        val negative = piastres < 0
        val value = abs(piastres)
        val whole = value / 100
        val frac = value % 100
        val nf = if (grouped) groupedFormat else plainFormat
        val body = if (frac == 0L) nf.format(whole) else nf.format(whole) + "." + frac.toString().padStart(2, '0')
        return if (negative) "-" + body else body
    }

    fun formatEgp(piastres: Long): String = format(piastres) + " ج.م"
}
