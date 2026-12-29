package com.moaz.masareefy

import java.time.LocalDate
import java.time.YearMonth

data class CategoryTotal(val category: Category, val amount: Long, val share: Float)

data class MonthSummary(
    val month: YearMonth,
    val total: Long,
    val count: Int,
    val categories: List<CategoryTotal>
)

fun List<Expense>.todayTotal(today: LocalDate): Long =
    filter { it.epochDay == today.toEpochDay() }.sumOf { it.amount }

fun List<Expense>.monthTotal(month: YearMonth): Long =
    filter { YearMonth.from(it.date) == month }.sumOf { it.amount }

fun List<Expense>.monthSummary(month: YearMonth): MonthSummary {
    val inMonth = filter { YearMonth.from(it.date) == month }
    val total = inMonth.sumOf { it.amount }
    val categories = Category.entries.mapNotNull { category ->
        val amount = inMonth.filter { it.category == category }.sumOf { it.amount }
        if (amount <= 0L) null
        else CategoryTotal(category, amount, if (total > 0L) amount.toFloat() / total.toFloat() else 0f)
    }.sortedByDescending { it.amount }
    return MonthSummary(month, total, inMonth.size, categories)
}
