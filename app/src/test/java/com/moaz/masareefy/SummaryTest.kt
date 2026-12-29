package com.moaz.masareefy

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class SummaryTest {

    private val today = LocalDate.of(2026, 12, 30)

    private val items = listOf(
        Expense(1, 5000, Category.FOOD, "فطار", today.toEpochDay()),
        Expense(2, 2500, Category.TRANSPORT, "مشروع", today.toEpochDay()),
        Expense(3, 10000, Category.FOOD, "عشا", today.minusDays(1).toEpochDay()),
        Expense(4, 30000, Category.CLOTHES, "جزمة", LocalDate.of(2026, 11, 20).toEpochDay())
    )

    @Test
    fun todayTotalCountsOnlyToday() {
        assertEquals(7500L, items.todayTotal(today))
    }

    @Test
    fun monthTotalSkipsOtherMonths() {
        assertEquals(17500L, items.monthTotal(YearMonth.of(2026, 12)))
        assertEquals(30000L, items.monthTotal(YearMonth.of(2026, 11)))
    }

    @Test
    fun summaryBreaksDownByCategory() {
        val summary = items.monthSummary(YearMonth.of(2026, 12))
        assertEquals(17500L, summary.total)
        assertEquals(3, summary.count)
        assertEquals(Category.FOOD, summary.categories.first().category)
        assertEquals(15000L, summary.categories.first().amount)
        assertEquals(2, summary.categories.size)
    }
}
