package com.moaz.masareefy.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.moaz.masareefy.Category
import com.moaz.masareefy.Expense
import com.moaz.masareefy.Money
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddEditSheet(
    initial: Expense?,
    today: LocalDate,
    onDismiss: () -> Unit,
    onSave: (amount: Long, category: Category, note: String, date: LocalDate) -> Unit,
    onDelete: (Long) -> Unit
) {
    var amountText by remember { mutableStateOf(initial?.let { Money.format(it.amount, grouped = false) } ?: "") }
    var category by remember { mutableStateOf(initial?.category ?: Category.FOOD) }
    var note by remember { mutableStateOf(initial?.note ?: "") }
    var date by remember { mutableStateOf(initial?.date ?: today) }
    var showPicker by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    var showError by remember { mutableStateOf(false) }

    val parsed = Money.parseToPiastres(amountText)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = AppColors.Surface,
        contentColor = AppColors.Text,
        dragHandle = { BottomSheetDefaults.DragHandle(color = AppColors.Outline) }
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .imePadding()
                .padding(bottom = 16.dp)
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
            ) {
            Text(
                if (initial == null) "مصروف جديد" else "تعديل المصروف",
                style = MaterialTheme.typography.titleLarge,
                color = AppColors.Text
            )

            Spacer(Modifier.height(16.dp))
            // خانة المبلغ بتترسم LTR عشان الرقم والفاصلة العشرية يفضلوا مقروئين صح
            // مهما كان اتجاه التطبيق، و"ج.م" بتقعد في آخر الخانة مش فوق الرقم.
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it; showError = false },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    textStyle = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 34.sp,
                        textDirection = TextDirection.Ltr
                    ),
                    placeholder = {
                        Text(
                            "0",
                            style = MaterialTheme.typography.displayLarge.copy(fontSize = 34.sp),
                            color = AppColors.Outline
                        )
                    },
                    suffix = { Text("ج.م", color = AppColors.Muted, maxLines = 1) },
                    isError = showError,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AppColors.Gold,
                        unfocusedBorderColor = AppColors.Outline,
                        focusedTextColor = AppColors.Text,
                        unfocusedTextColor = AppColors.Text,
                        cursorColor = AppColors.Gold,
                        focusedContainerColor = AppColors.SurfaceHigh,
                        unfocusedContainerColor = AppColors.SurfaceHigh
                    )
                )
            }
            if (showError) {
                Spacer(Modifier.height(6.dp))
                Text("اكتب مبلغ صحيح أكبر من صفر", color = AppColors.Danger, style = MaterialTheme.typography.bodyMedium)
            }

            Spacer(Modifier.height(18.dp))
            Text("البند", style = MaterialTheme.typography.bodyMedium, color = AppColors.Muted)
            Spacer(Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Category.entries.forEach { option ->
                    FilterChip(
                        selected = category == option,
                        onClick = { category = option },
                        label = { Text(option.label, style = MaterialTheme.typography.bodyLarge) },
                        shape = RoundedCornerShape(12.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = AppColors.SurfaceHigh,
                            labelColor = AppColors.Muted,
                            selectedContainerColor = AppColors.Gold.copy(alpha = 0.20f),
                            selectedLabelColor = AppColors.Gold
                        )
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("ملاحظة (اختياري)") },
                textStyle = MaterialTheme.typography.bodyLarge,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AppColors.Gold,
                    unfocusedBorderColor = AppColors.Outline,
                    focusedTextColor = AppColors.Text,
                    unfocusedTextColor = AppColors.Text,
                    cursorColor = AppColors.Gold,
                    focusedLabelColor = AppColors.Gold,
                    unfocusedLabelColor = AppColors.Muted,
                    focusedContainerColor = AppColors.SurfaceHigh,
                    unfocusedContainerColor = AppColors.SurfaceHigh
                )
            )

            Spacer(Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(AppColors.SurfaceHigh)
                        .border(1.dp, AppColors.Outline, RoundedCornerShape(14.dp))
                        .clickable { showPicker = true }
                        .padding(horizontal = 14.dp, vertical = 14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("التاريخ", style = MaterialTheme.typography.bodyMedium, color = AppColors.Muted)
                        Spacer(Modifier.weight(1f))
                        Text(dayLabel(date, today), style = MaterialTheme.typography.bodyLarge, color = AppColors.Text)
                    }
                }
                Spacer(Modifier.width(8.dp))
                TextButton(onClick = { date = today }) {
                    Text("النهاردة", color = AppColors.Gold, style = MaterialTheme.typography.bodyMedium)
                }
            }

            Spacer(Modifier.height(8.dp))
            }

            // زرار الحفظ ثابت تحت الشيت، مش جوه منطقة التمرير،
            // عشان يفضل ظاهر حتى والكيبورد مفتوح.
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(top = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = {
                        val amount = Money.parseToPiastres(amountText)
                        if (amount == null || amount <= 0L) showError = true
                        else onSave(amount, category, note.trim(), date)
                    },
                    modifier = Modifier.weight(1f).height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AppColors.Gold,
                        contentColor = AppColors.OnGold
                    )
                ) {
                    Text("حفظ", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                if (initial != null) {
                    Spacer(Modifier.width(10.dp))
                    TextButton(onClick = { confirmDelete = true }) {
                        Text("حذف", color = AppColors.Danger, style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }
    }

    if (showPicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    val millis = pickerState.selectedDateMillis
                    if (millis != null) {
                        date = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
                    }
                    showPicker = false
                }) { Text("تم", color = AppColors.Gold) }
            },
            dismissButton = {
                TextButton(onClick = { showPicker = false }) { Text("إلغاء", color = AppColors.Muted) }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }

    if (confirmDelete && initial != null) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            containerColor = AppColors.Surface,
            titleContentColor = AppColors.Text,
            textContentColor = AppColors.Muted,
            title = { Text("تحذف المصروف ده؟") },
            text = { Text("هيتشال من القايمة ومن حساب الشهر.") },
            confirmButton = {
                TextButton(onClick = { confirmDelete = false; onDelete(initial.id) }) {
                    Text("احذف", color = AppColors.Danger)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text("رجوع", color = AppColors.Muted) }
            }
        )
    }
}
