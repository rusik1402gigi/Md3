package ru.finansy.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import ru.finansy.app.data.AppThemeMode
import ru.finansy.app.data.TransactionType
import ru.finansy.app.ui.theme.LocalFinansyPalette

@Composable
fun AddTransactionDialog(
    initialType: TransactionType,
    onDismiss: () -> Unit,
    onSave: (TransactionType, String, Double) -> Unit
) {
    val p = LocalFinansyPalette.current
    var type by remember { mutableStateOf(initialType) }
    var amount by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(p.surfaceCard)
                .then(if (p.isNothing) Modifier.border(1.dp, p.border, RoundedCornerShape(24.dp)) else Modifier)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Новая операция",
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = p.textPrimary
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TransactionType.entries.forEach { item ->
                    val active = item == type
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(50))
                            .background(if (active) p.textPrimary else p.surfaceElevated)
                            .clickable { type = item }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = item.label,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (active) p.background else p.textPrimary
                        )
                    }
                }
            }

            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it.filter { ch -> ch.isDigit() || ch == '.' || ch == ',' } },
                label = { Text("Сумма, ₽") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Комментарий (например: Продукты)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onDismiss) {
                    Text("Отмена", color = p.textSecondary)
                }
                Spacer(modifier = Modifier.width(6.dp))
                Button(
                    onClick = {
                        val parsed = amount.replace(',', '.').toDoubleOrNull() ?: 0.0
                        if (parsed > 0) onSave(type, title, parsed)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = p.textPrimary,
                        contentColor = p.background
                    )
                ) {
                    Text("Сохранить")
                }
            }
        }
    }
}

@Composable
fun ThemeSettingsDialog(
    appTheme: AppThemeMode,
    widgetTheme: AppThemeMode,
    onAppThemeChange: (AppThemeMode) -> Unit,
    onWidgetThemeChange: (AppThemeMode) -> Unit,
    onDismiss: () -> Unit
) {
    val p = LocalFinansyPalette.current

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(p.surfaceCard)
                .then(if (p.isNothing) Modifier.border(1.dp, p.border, RoundedCornerShape(24.dp)) else Modifier)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("Оформление", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = p.textPrimary)

            ThemeSelectorSection(
                title = "Тема приложения",
                selected = appTheme,
                onSelect = onAppThemeChange
            )

            ThemeSelectorSection(
                title = "Тема виджетов (2×2 и 2×4)",
                selected = widgetTheme,
                onSelect = onWidgetThemeChange
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = p.textPrimary,
                        contentColor = p.background
                    )
                ) {
                    Text("Готово")
                }
            }
        }
    }
}

@Composable
private fun ThemeSelectorSection(
    title: String,
    selected: AppThemeMode,
    onSelect: (AppThemeMode) -> Unit
) {
    val p = LocalFinansyPalette.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(text = title, fontSize = 13.sp, color = p.textSecondary)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AppThemeMode.entries.forEach { mode ->
                val active = mode == selected
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (active) p.textPrimary else p.surfaceElevated)
                        .clickable { onSelect(mode) }
                        .padding(vertical = 10.dp, horizontal = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = mode.title,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (active) p.background else p.textPrimary
                    )
                    Text(
                        text = mode.subtitle,
                        fontSize = 10.sp,
                        color = if (active) p.background.copy(alpha = 0.75f) else p.textSecondary
                    )
                }
            }
        }
    }
}
