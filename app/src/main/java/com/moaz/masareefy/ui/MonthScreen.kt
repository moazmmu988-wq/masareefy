package com.moaz.masareefy.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.moaz.masareefy.CategoryTotal
import com.moaz.masareefy.MonthSummary
import com.moaz.masareefy.Money
import kotlin.math.roundToInt

@Composable
fun MonthScreen(
    summary: MonthSummary,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    canGoNext: Boolean,
    modifier: Modifier = Modifier
) {
    Column(modifier.fillMaxSize().padding(horizontal = 18.dp)) {
        Spacer(Modifier.height(22.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            ArrowButton("<", onPrev)
            Text(
                monthLabel(summary.month),
                style = MaterialTheme.typography.titleLarge,
                color = AppColors.Text,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )
            ArrowButton(">") { if (canGoNext) onNext() }
        }

        Spacer(Modifier.height(16.dp))
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(AppColors.Surface)
                .border(1.dp, AppColors.Outline, RoundedCornerShape(22.dp))
                .padding(18.dp)
        ) {
            Text("إجمالي الشهر", style = MaterialTheme.typography.bodyMedium, color = AppColors.Muted)
            Spacer(Modifier.height(6.dp))
            Text(
                Money.formatEgp(summary.total),
                style = MaterialTheme.typography.displayLarge,
                color = AppColors.Gold
            )
            Spacer(Modifier.height(4.dp))
            Text(
                if (summary.count == 0) "مفيش عمليات" else summary.count.toString() + " عملية",
                style = MaterialTheme.typography.bodyMedium,
                color = AppColors.Muted
            )
        }

        Spacer(Modifier.height(20.dp))
        Text("التقسيم على البنود", style = MaterialTheme.typography.titleLarge, color = AppColors.Text)
        Spacer(Modifier.height(10.dp))

        if (summary.categories.isEmpty()) {
            EmptyState("مفيش مصاريف في الشهر ده", "اختار شهر تاني أو أضف مصروف جديد")
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 28.dp)
            ) {
                items(summary.categories, key = { it.category.id }) { row ->
                    CategoryRow(row)
                }
            }
        }
    }
}

@Composable
private fun ArrowButton(label: String, onClick: () -> Unit) {
    Box(
        Modifier
            .size(42.dp)
            .clip(CircleShape)
            .background(AppColors.Surface)
            .border(1.dp, AppColors.Outline, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = AppColors.Text, fontSize = 18.sp)
    }
}

@Composable
private fun CategoryRow(row: CategoryTotal) {
    val color = Color(row.category.color)
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(AppColors.Surface)
            .padding(horizontal = 14.dp, vertical = 14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(10.dp).clip(CircleShape).background(color)
            )
            Spacer(Modifier.width(8.dp))
            Text(row.category.label, style = MaterialTheme.typography.titleMedium, color = AppColors.Text)
            Spacer(Modifier.weight(1f))
            Text(
                Money.formatEgp(row.amount),
                style = MaterialTheme.typography.titleMedium,
                color = AppColors.Gold
            )
        }
        Spacer(Modifier.height(10.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(AppColors.SurfaceHigh)
        ) {
            Box(
                Modifier
                    .fillMaxWidth(row.share.coerceIn(0f, 1f))
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(4.dp))
                    .background(color)
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            (row.share * 100f).roundToInt().toString() + "% من الشهر",
            style = MaterialTheme.typography.bodyMedium,
            color = AppColors.Muted
        )
    }
}
