package com.moaz.masareefy.ui

import java.time.LocalDate
import java.time.YearMonth

val MonthNames = listOf(
    "يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
    "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"
)

fun monthLabel(month: YearMonth): String = MonthNames[month.monthValue - 1] + " " + month.year

fun dayLabel(date: LocalDate, today: LocalDate): String = when (date) {
    today -> "النهاردة"
    today.minusDays(1) -> "امبارح"
    else -> date.dayOfMonth.toString() + " " + MonthNames[date.monthValue - 1]
}

/** صيغة الجمع الصح بالعربي: عملية واحدة، عمليتين، 6 عمليات، 11 عملية. */
fun countLabel(count: Int): String = when {
    count == 0 -> "مفيش عمليات"
    count == 1 -> "عملية واحدة"
    count == 2 -> "عمليتين"
    count <= 10 -> count.toString() + " عمليات"
    else -> count.toString() + " عملية"
}
