package com.moaz.masareefy

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * تخزين محلي بحت: ملف JSON واحد جوه مساحة التطبيق.
 * مفيش نت، مفيش صلاحيات، مفيش حساب.
 */
class ExpenseStore(private val file: File) {

    private val _items = MutableStateFlow<List<Expense>>(emptyList())
    val items: StateFlow<List<Expense>> = _items.asStateFlow()

    fun load() {
        _items.value = try {
            if (file.exists()) parse(file.readText()) else emptyList()
        } catch (t: Throwable) {
            emptyList()
        }
    }

    fun add(expense: Expense) = change { it + expense }

    fun replace(expense: Expense) = change { list -> list.map { if (it.id == expense.id) expense else it } }

    fun delete(id: Long) = change { list -> list.filterNot { it.id == id } }

    private fun change(block: (List<Expense>) -> List<Expense>) {
        val next = block(_items.value)
            .sortedWith(compareByDescending<Expense> { it.epochDay }.thenByDescending { it.id })
        _items.value = next
        runCatching {
            file.parentFile?.mkdirs()
            file.writeText(encode(next))
        }
    }

    companion object {
        fun encode(items: List<Expense>): String {
            val arr = JSONArray()
            items.forEach { e ->
                arr.put(
                    JSONObject()
                        .put("id", e.id)
                        .put("amount", e.amount)
                        .put("category", e.category.id)
                        .put("note", e.note)
                        .put("date", e.epochDay)
                )
            }
            return arr.toString()
        }

        fun parse(text: String): List<Expense> {
            if (text.isBlank()) return emptyList()
            val arr = JSONArray(text)
            val out = ArrayList<Expense>(arr.length())
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val amount = o.optLong("amount", 0L)
                if (amount <= 0L) continue
                out.add(
                    Expense(
                        id = o.optLong("id", 0L),
                        amount = amount,
                        category = Category.fromId(o.optString("category")),
                        note = o.optString("note", ""),
                        epochDay = o.optLong("date", 0L)
                    )
                )
            }
            return out
        }
    }
}
