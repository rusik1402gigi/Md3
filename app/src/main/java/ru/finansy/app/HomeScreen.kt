package ru.finansy.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.finansy.app.data.FinanceSnapshot
import ru.finansy.app.data.FinanceTransaction
import ru.finansy.app.data.MoneyFormat
import ru.finansy.app.data.TransactionType
import ru.finansy.app.ui.theme.LocalFinansyPalette
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    snapshot: FinanceSnapshot,
    transactions: List<FinanceTransaction>,
    onQuickAdd: (TransactionType) -> Unit,
    onDelete: (String) -> Unit
) {
    val p = LocalFinansyPalette.current
    val savingsProgress = if (snapshot.totalIncome > 0) {
        (snapshot.totalSavings / snapshot.totalIncome).toFloat().coerceIn(0f, 1f)
    } else 0f

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Balance card
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(p.surfaceCard)
                    .then(if (p.isNothing) Modifier.border(1.dp, p.border, RoundedCornerShape(24.dp)) else Modifier)
                    .padding(20.dp)
            ) {
                Text(
                    text = if (p.isNothing) "БАЛАНС" else "Баланс",
                    fontSize = 14.sp,
                    letterSpacing = if (p.isNothing) 1.5.sp else 0.sp,
                    fontFamily = if (p.isNothing) FontFamily.Monospace else FontFamily.Default,
                    color = p.textSecondary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = MoneyFormat.rub(snapshot.balance),
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = if (p.isNothing) FontFamily.Monospace else FontFamily.Default,
                    color = p.textPrimary
                )
                if (!p.isNothing) {
                    Spacer(modifier = Modifier.height(10.dp))
                    val sign = if (snapshot.monthDeltaPercent >= 0) "+" else ""
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(p.incomeContainer.copy(alpha = 0.55f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.TrendingUp,
                            contentDescription = null,
                            tint = p.incomeContent,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = String.format(Locale.US, "%s%.1f%% за месяц", sign, snapshot.monthDeltaPercent),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = p.incomeContent
                        )
                    }
                }
            }
        }

        // Three summary cards
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SummaryCard(
                    modifier = Modifier.weight(1f),
                    title = "Доходы",
                    value = "+${MoneyFormat.rub(snapshot.totalIncome)}",
                    container = p.incomeContainer,
                    content = p.incomeContent,
                    showRedDot = false,
                    icon = Icons.Rounded.TrendingUp,
                    onClick = { onQuickAdd(TransactionType.INCOME) }
                )
                SummaryCard(
                    modifier = Modifier.weight(1f),
                    title = "Расходы",
                    value = "−${MoneyFormat.rub(snapshot.totalExpense)}",
                    container = p.expenseContainer,
                    content = p.expenseContent,
                    showRedDot = p.isNothing,
                    icon = Icons.Rounded.TrendingDown,
                    onClick = { onQuickAdd(TransactionType.EXPENSE) }
                )
                SummaryCard(
                    modifier = Modifier.weight(1f),
                    title = "Накопления",
                    value = MoneyFormat.rub(snapshot.totalSavings),
                    container = p.savingsContainer,
                    content = p.savingsContent,
                    showRedDot = false,
                    progress = savingsProgress,
                    onClick = { onQuickAdd(TransactionType.SAVINGS) }
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Последние операции",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = p.textPrimary
            )
        }

        if (transactions.isEmpty()) {
            item {
                Text(
                    text = "Пока нет операций. Нажмите + чтобы добавить.",
                    fontSize = 14.sp,
                    color = p.textSecondary,
                    modifier = Modifier.padding(vertical = 20.dp)
                )
            }
        } else {
            items(transactions.take(15), key = { it.id }) { tx ->
                TransactionRow(tx = tx, onDelete = { onDelete(tx.id) })
            }
        }

        item { Spacer(modifier = Modifier.height(72.dp)) }
    }
}

@Composable
private fun SummaryCard(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    container: Color,
    content: Color,
    showRedDot: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    progress: Float? = null,
    onClick: () -> Unit
) {
    val p = LocalFinansyPalette.current
    Box(
        modifier = modifier
            .height(112.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(container)
            .then(if (p.isNothing) Modifier.border(1.dp, p.border, RoundedCornerShape(18.dp)) else Modifier)
            .clickable(onClick = onClick)
            .padding(12.dp)
    ) {
        if (showRedDot) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .align(Alignment.TopEnd)
                    .clip(CircleShape)
                    .background(p.nothingRedDot)
            )
        }
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = title,
                    fontSize = 11.sp,
                    color = if (p.isNothing) p.textSecondary else content.copy(alpha = 0.85f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = value,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = if (p.isNothing) FontFamily.Monospace else FontFamily.Default,
                    color = content,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (progress != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(50))
                        .background(p.savingsTrack)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(progress.coerceAtLeast(0.08f))
                            .clip(RoundedCornerShape(50))
                            .background(content)
                    )
                }
            } else if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (showRedDot) p.nothingRedDot else content,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun TransactionRow(
    tx: FinanceTransaction,
    onDelete: (() -> Unit)? = null
) {
    val p = LocalFinansyPalette.current
    val (bg, fg, icon) = when (tx.type) {
        TransactionType.INCOME -> Triple(p.incomeContainer, p.incomeContent, Icons.Rounded.AccountBalanceWallet)
        TransactionType.EXPENSE -> Triple(p.expenseContainer, p.expenseContent, Icons.Rounded.ShoppingCart)
        TransactionType.SAVINGS -> Triple(p.savingsContainer, p.savingsContent, Icons.Rounded.Savings)
    }
    val dateFmt = SimpleDateFormat("dd MMM, HH:mm", Locale("ru", "RU"))
    val amountText = when (tx.type) {
        TransactionType.INCOME -> "+${MoneyFormat.rub(tx.amount)}"
        TransactionType.EXPENSE -> "−${MoneyFormat.rub(tx.amount)}"
        TransactionType.SAVINGS -> "+${MoneyFormat.rub(tx.amount)}"
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(p.surfaceCard)
            .then(if (p.isNothing) Modifier.border(1.dp, p.border, RoundedCornerShape(18.dp)) else Modifier)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(if (p.isNothing) p.surfaceElevated else bg.copy(alpha = 0.7f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = tx.title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = p.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = dateFmt.format(Date(tx.timestamp)),
                fontSize = 12.sp,
                color = p.textSecondary
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (p.isNothing && tx.type == TransactionType.EXPENSE) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(p.nothingRedDot)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Text(
                    text = amountText,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = if (p.isNothing) FontFamily.Monospace else FontFamily.Default,
                    color = if (tx.type == TransactionType.EXPENSE && !p.isNothing) p.textPrimary else fg
                )
            }
            if (onDelete != null) {
                Text(
                    text = "удалить",
                    fontSize = 10.sp,
                    color = p.textSecondary.copy(alpha = 0.75f),
                    modifier = Modifier.clickable { onDelete() }
                )
            }
        }
    }
}
