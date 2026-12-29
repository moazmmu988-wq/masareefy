package com.moaz.masareefy.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.moaz.masareefy.Expense
import com.moaz.masareefy.ExpenseStore
import com.moaz.masareefy.monthSummary
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun AppRoot(store: ExpenseStore) {
    val items by store.items.collectAsStateWithLifecycle()
    val today = remember { LocalDate.now() }
    var tab by remember { mutableStateOf(0) }
    var editing by remember { mutableStateOf<Expense?>(null) }
    var sheetOpen by remember { mutableStateOf(false) }
    var month by remember { mutableStateOf(YearMonth.from(today)) }

    Column(Modifier.fillMaxSize().background(AppColors.Background)) {
        Box(Modifier.weight(1f)) {
            if (tab == 0) {
                HomeScreen(
                    items = items,
                    today = today,
                    onAdd = { editing = null; sheetOpen = true },
                    onEdit = { editing = it; sheetOpen = true }
                )
            } else {
                MonthScreen(
                    summary = items.monthSummary(month),
                    onPrev = { month = month.minusMonths(1) },
                    onNext = { month = month.plusMonths(1) },
                    canGoNext = month < YearMonth.from(today)
                )
            }
        }
        BottomBar(selected = tab, onSelect = { tab = it })
    }

    if (sheetOpen) {
        AddEditSheet(
            initial = editing,
            today = today,
            onDismiss = { sheetOpen = false; editing = null },
            onSave = { amount, category, note, date ->
                val current = editing
                if (current == null) {
                    store.add(
                        Expense(
                            id = System.currentTimeMillis(),
                            amount = amount,
                            category = category,
                            note = note,
                            epochDay = date.toEpochDay()
                        )
                    )
                } else {
                    store.replace(current.copy(amount = amount, category = category, note = note, epochDay = date.toEpochDay()))
                }
                sheetOpen = false
                editing = null
            },
            onDelete = { id ->
                store.delete(id)
                sheetOpen = false
                editing = null
            }
        )
    }
}

@Composable
private fun BottomBar(selected: Int, onSelect: (Int) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(AppColors.Surface)
            .padding(horizontal = 18.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        TabButton("الرئيسية", selected == 0, Modifier.weight(1f)) { onSelect(0) }
        TabButton("الشهر", selected == 1, Modifier.weight(1f)) { onSelect(1) }
    }
}

@Composable
private fun TabButton(label: String, active: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (active) AppColors.Gold.copy(alpha = 0.16f) else AppColors.Surface)
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            style = MaterialTheme.typography.titleMedium,
            color = if (active) AppColors.Gold else AppColors.Muted
        )
    }
}
