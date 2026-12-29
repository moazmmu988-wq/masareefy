package com.moaz.masareefy

import java.time.LocalDate

/**
 * مصروف واحد. المبلغ محفوظ بالقروش (عدد صحيح) عشان مفيش أي خطأ عشري.
 * التاريخ محفوظ كرقم يوم من 1970 عشان التخزين يفضل بسيط وثابت.
 */
data class Expense(
    val id: Long,
    val amount: Long,
    val category: Category,
    val note: String,
    val epochDay: Long
) {
    val date: LocalDate get() = LocalDate.ofEpochDay(epochDay)
}
