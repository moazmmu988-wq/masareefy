package com.moaz.masareefy

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files

class ExpenseStoreTest {

    @Test
    fun savesAndLoadsFromDisk() {
        val dir = Files.createTempDirectory("masareefy").toFile()
        val file = File(dir, "expenses.json")
        val store = ExpenseStore(file)
        store.load()
        store.add(Expense(10, 4500, Category.FOOD, "ساندوتش", 20_000L))
        store.add(Expense(11, 1000, Category.TOPUP, "", 20_001L))

        val reopened = ExpenseStore(file)
        reopened.load()
        assertEquals(2, reopened.items.value.size)
        assertEquals("ساندوتش", reopened.items.value.first { it.id == 10L }.note)
    }

    @Test
    fun replaceAndDeleteWork() {
        val dir = Files.createTempDirectory("masareefy").toFile()
        val store = ExpenseStore(File(dir, "expenses.json"))
        store.load()
        store.add(Expense(1, 1000, Category.FOOD, "", 10L))
        store.replace(Expense(1, 2500, Category.OUTINGS, "سينما", 10L))
        assertEquals(2500L, store.items.value.first().amount)
        assertEquals(Category.OUTINGS, store.items.value.first().category)
        store.delete(1)
        assertTrue(store.items.value.isEmpty())
    }

    @Test
    fun encodeParseRoundTripKeepsOrder() {
        val items = listOf(
            Expense(2, 200, Category.OTHER, "ب", 2L),
            Expense(1, 100, Category.FOOD, "أ", 1L)
        )
        val parsed = ExpenseStore.parse(ExpenseStore.encode(items))
        assertEquals(items, parsed)
    }

    @Test
    fun brokenFileDoesNotCrash() {
        val dir = Files.createTempDirectory("masareefy").toFile()
        val file = File(dir, "expenses.json")
        file.writeText("{not json")
        val store = ExpenseStore(file)
        store.load()
        assertTrue(store.items.value.isEmpty())
    }
}
