package com.moaz.masareefy

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MoneyTest {

    @Test
    fun parsesPlainNumber() {
        assertEquals(1250L, Money.parseToPiastres("12.5"))
        assertEquals(1200L, Money.parseToPiastres("12"))
        assertEquals(12345L, Money.parseToPiastres("123.45"))
    }

    @Test
    fun parsesGroupedAndArabicDigits() {
        assertEquals(123450L, Money.parseToPiastres("1,234.50"))
        assertEquals(123450L, Money.parseToPiastres("١٢٣٤.٥"))
        assertEquals(9900L, Money.parseToPiastres(" 99.00 "))
    }

    @Test
    fun rejectsGarbage() {
        assertNull(Money.parseToPiastres(""))
        assertNull(Money.parseToPiastres("abc"))
        assertNull(Money.parseToPiastres("1.2.3"))
        assertNull(Money.parseToPiastres("."))
    }

    @Test
    fun formatsWithGroupingAndPiastres() {
        assertEquals("1,234.50", Money.format(123450L))
        assertEquals("1,234", Money.format(123400L))
        assertEquals("0.05", Money.format(5L))
        assertEquals("1,234.50 ج.م", Money.formatEgp(123450L))
    }

    @Test
    fun roundTrip() {
        val value = 9876543L
        assertEquals(value, Money.parseToPiastres(Money.format(value, grouped = false)))
    }
}
