package ru.finansy.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import ru.finansy.app.data.MoneyFormat
import ru.finansy.app.data.SavingsGoal
import ru.finansy.app.ui.theme.LocalFinansyPalette

@Composable
fun GoalsScreen(
    goals: List<SavingsGoal>,
    totalSavings: Double,
    onAddGoal: (String, Double, Double) -> Unit,
    onTopUp: (String, Double) -> Unit,
    onDelete: (String) -> Unit
) {
    val p = LocalFinansyPalette.current
    var showCreate by remember { mutableStateOf(false) }
    var topUpGoal by remember { mutableStateOf<SavingsGoal?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(if (p.isNothing) p.surfaceCard else p.savingsContainer)
                    .then(if (p.isNothing) Modifier.border(1.dp, p.border, RoundedCornerShape(24.dp)) else Modifier)
                    .padding(20.dp)
            ) {
                Text(
                    text = "Всего в накоплениях",
                    fontSize = 13.sp,
                    color = if (p.isNothing) p.textSecondary else p.savingsContent.copy(alpha = 0.85f)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = MoneyFormat.rub(totalSavings),
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = if (p.isNothing) FontFamily.Monospace else FontFamily.Default,
                    color = if (p.isNothing) p.textPrimary else p.savingsContent
                )
                Spacer(modifier = Modifier.height(14.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (p.isNothing) p.textPrimary else p.savingsContent)
                        .clickable { showCreate = true }
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "+ Новая цель",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (p.isNothing) p.background else p.surfaceCard
                    )
                }
            }
        }

        items(goals, key = { it.id }) { goal ->
            val progress = (goal.saved / goal.target).toFloat().coerceIn(0f, 1f)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(p.surfaceCard)
                    .then(if (p.isNothing) Modifier.border(1.dp, p.border, RoundedCornerShape(20.dp)) else Modifier)
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = goal.title,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = p.textPrimary
                    )
                    Text(
                        text = "${(progress * 100).toInt()}%",
                        fontSize = 13.sp,
                        fontFamily = if (p.isNothing) FontFamily.Monospace else FontFamily.Default,
                        color = p.textSecondary
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "${MoneyFormat.rub(goal.saved)} из ${MoneyFormat.rub(goal.target)}",
                    fontSize = 13.sp,
                    color = p.textSecondary
                )
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(50))
                        .background(p.savingsTrack)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(progress.coerceAtLeast(0.03f))
                            .clip(RoundedCornerShape(50))
                            .background(p.savingsContent)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(p.surfaceElevated)
                            .clickable { topUpGoal = goal }
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "+ Пополнить",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = p.textPrimary
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { onDelete(goal.id) }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Удалить",
                            fontSize = 12.sp,
                            color = p.textSecondary
                        )
                    }
                }
            }
        }
    }

    if (showCreate) {
        var title by remember { mutableStateOf("") }
        var target by remember { mutableStateOf("") }
        Dialog(onDismissRequest = { showCreate = false }) {
            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(24.dp))
                    .background(p.surfaceCard)
                    .then(if (p.isNothing) Modifier.border(1.dp, p.border, RoundedCornerShape(24.dp)) else Modifier)
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Новая цель", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = p.textPrimary)
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Название") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = target,
                    onValueChange = { target = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text("Сумма цели, ₽") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = { showCreate = false }) { Text("Отмена", color = p.textSecondary) }
                    Button(onClick = {
                        val t = target.toDoubleOrNull() ?: 0.0
                        if (t > 0) {
                            onAddGoal(title, t, 0.0)
                            showCreate = false
                        }
                    }) { Text("Создать") }
                }
            }
        }
    }

    topUpGoal?.let { goal ->
        var amount by remember { mutableStateOf("") }
        Dialog(onDismissRequest = { topUpGoal = null }) {
            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(24.dp))
                    .background(p.surfaceCard)
                    .then(if (p.isNothing) Modifier.border(1.dp, p.border, RoundedCornerShape(24.dp)) else Modifier)
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Пополнить: ${goal.title}", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = p.textPrimary)
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text("Сумма, ₽") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = { topUpGoal = null }) { Text("Отмена", color = p.textSecondary) }
                    Button(onClick = {
                        val a = amount.toDoubleOrNull() ?: 0.0
                        if (a > 0) {
                            onTopUp(goal.id, a)
                            topUpGoal = null
                        }
                    }) { Text("Внести") }
                }
            }
        }
    }
}
