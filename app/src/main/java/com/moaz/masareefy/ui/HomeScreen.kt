package com.moaz.masareefy.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.moaz.masareefy.Expense
import com.moaz.masareefy.Money
import com.moaz.masareefy.monthTotal
import com.moaz.masareefy.todayTotal
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun HomeScreen(
    items: List<Expense>,
    today: LocalDate,
    onAdd: () -> Unit,
    onEdit: (Expense) -> Unit,
    modifier: Modifier = Modifier
) {
    val month = YearMonth.from(today)
    val todaySum = items.todayTotal(today)
    val monthSum = items.monthTotal(month)

    Column(modifier.fillMaxSize().padding(horizontal = 18.dp)) {
        Spacer(Modifier.height(22.dp))
        Text("مصاريفي", style = MaterialTheme.typography.headlineMedium, color = AppColors.Gold)
        Text(monthLabel(month), style = MaterialTheme.typography.bodyMedium, color = AppColors.Muted)

        Spacer(Modifier.height(20.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard("النهاردة", Money.formatEgp(todaySum), Modifier.weight(1f))
            StatCard("الشهر ده", Money.formatEgp(monthSum), Modifier.weight(1f))
        }

        Spacer(Modifier.height(16.dp))
        Button(
            onClick = onAdd,
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AppColors.Gold,
                contentColor = AppColors.OnGold
            )
        ) {
            Text("أضف مصروف", style = MaterialTheme.typography.titleMedium)
        }

        Spacer(Modifier.height(22.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("آخر المصاريف", style = MaterialTheme.typography.titleLarge, color = AppColors.Text)
            Spacer(Modifier.weight(1f))
            if (items.isNotEmpty()) {
                Text(
                    items.size.toString() + " عملية",
                    style = MaterialTheme.typography.bodyMedium,
                    color = AppColors.Muted
                )
            }
        }

        Spacer(Modifier.height(10.dp))
        if (items.isEmpty()) {
            EmptyState("لسه مفيش مصاريف", "ابدأ بضغطة على أضف مصروف")
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 28.dp)
            ) {
                items(items, key = { it.id }) { expense ->
                    ExpenseRow(expense, today) { onEdit(expense) }
                }
            }
        }
    }
}
