package ru.finansy.app.data

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

enum class TransactionType(val key: String, val label: String) {
    INCOME("income", "Доход"),
    EXPENSE("expense", "Расход"),
    SAVINGS("savings", "Копилка");

    companion object {
        fun fromKey(key: String?): TransactionType =
            entries.firstOrNull { it.key == key } ?: EXPENSE
    }
}

enum class AppThemeMode(val key: String, val title: String, val subtitle: String) {
    LIGHT("light", "Светлая", "Material 3"),
    DARK("dark", "Тёмная", "Material 3"),
    NOTHING("nothing", "Nothing", "Монохром");

    companion object {
        fun fromKey(key: String?): AppThemeMode =
            entries.firstOrNull { it.key == key } ?: LIGHT
    }
}

data class FinanceTransaction(
    val id: String,
    val type: TransactionType,
    val title: String,
    val amount: Double,
    val timestamp: Long
)

data class SavingsGoal(
    val id: String,
    val title: String,
    val saved: Double,
    val target: Double
)

data class FinanceSnapshot(
    val balance: Double,
    val totalIncome: Double,
    val totalExpense: Double,
    val totalSavings: Double,
    val monthDeltaPercent: Double
)

object MoneyFormat {
    private val symbols = DecimalFormatSymbols(Locale("ru", "RU")).apply {
        groupingSeparator = ' '
        decimalSeparator = ','
    }
    private val intFmt = DecimalFormat("#,###", symbols)

    fun rub(value: Double, showSign: Boolean = false): String {
        val absVal = kotlin.math.abs(value)
        val formatted = intFmt.format(absVal.toLong())
        val prefix = when {
            value < 0 -> "−"
            showSign && value > 0 -> "+"
            else -> ""
        }
        return "$prefix$formatted ₽"
    }

    fun compact(value: Double): String {
        val absVal = kotlin.math.abs(value)
        return if (absVal >= 1000.0) {
            val k = absVal / 1000.0
            if (k % 1.0 == 0.0 || k >= 10.0) {
                "${k.toInt()}k"
            } else {
                String.format(Locale.US, "%.1fk", k)
            }
        } else {
            absVal.toInt().toString()
        }
    }
}
