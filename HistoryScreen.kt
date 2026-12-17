package ru.finansy.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.finansy.app.data.FinanceTransaction
import ru.finansy.app.data.TransactionType
import ru.finansy.app.ui.theme.LocalFinansyPalette

@Composable
fun HistoryScreen(
    transactions: List<FinanceTransaction>,
    onDelete: (String) -> Unit
) {
    val p = LocalFinansyPalette.current
    var filter by remember { mutableStateOf<TransactionType?>(null) }

    val filtered = remember(transactions, filter) {
        if (filter == null) transactions else transactions.filter { it.type == filter }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChipPill(
                    label = "Все",
                    selected = filter == null,
                    onClick = { filter = null }
                )
            }
            items(TransactionType.entries) { type ->
                FilterChipPill(
                    label = type.label,
                    selected = filter == type,
                    onClick = { filter = type }
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filtered, key = { it.id }) { tx ->
                TransactionRow(tx = tx, onDelete = { onDelete(tx.id) })
            }
            item { Spacer(modifier = Modifier.height(72.dp)) }
        }
    }
}

@Composable
private fun FilterChipPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val p = LocalFinansyPalette.current
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) p.textPrimary else p.surfaceCard)
            .then(
                if (p.isNothing && !selected) Modifier.border(1.dp, p.border, RoundedCornerShape(50)) else Modifier
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = if (selected) p.background else p.textPrimary
        )
    }
}
