package ru.finansy.app.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import ru.finansy.app.widget.WidgetUpdater
import java.util.UUID

class FinanceRepository(context: Context) {

    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _transactions = MutableStateFlow<List<FinanceTransaction>>(emptyList())
    val transactions: StateFlow<List<FinanceTransaction>> = _transactions.asStateFlow()

    private val _goals = MutableStateFlow<List<SavingsGoal>>(emptyList())
    val goals: StateFlow<List<SavingsGoal>> = _goals.asStateFlow()

    private val _appTheme = MutableStateFlow(AppThemeMode.LIGHT)
    val appTheme: StateFlow<AppThemeMode> = _appTheme.asStateFlow()

    private val _widgetTheme = MutableStateFlow(AppThemeMode.LIGHT)
    val widgetTheme: StateFlow<AppThemeMode> = _widgetTheme.asStateFlow()

    init {
        loadAll()
    }

    private fun loadAll() {
        _appTheme.value = AppThemeMode.fromKey(prefs.getString(KEY_APP_THEME, AppThemeMode.LIGHT.key))
        _widgetTheme.value = AppThemeMode.fromKey(prefs.getString(KEY_WIDGET_THEME, AppThemeMode.LIGHT.key))

        val txJson = prefs.getString(KEY_TRANSACTIONS, null)
        if (txJson == null) {
            seedDefaults()
        } else {
            _transactions.value = parseTransactions(txJson).sortedByDescending { it.timestamp }
            val goalJson = prefs.getString(KEY_GOALS, "[]") ?: "[]"
            _goals.value = parseGoals(goalJson)
        }
    }

    private fun seedDefaults() {
        val now = System.currentTimeMillis()
        val hour = 3600_000L
        val sampleTx = listOf(
            FinanceTransaction(UUID.randomUUID().toString(), TransactionType.INCOME, "Стипендия", 12000.0, now - hour),
            FinanceTransaction(UUID.randomUUID().toString(), TransactionType.EXPENSE, "Продукты", 1850.0, now - 4 * hour),
            FinanceTransaction(UUID.randomUUID().toString(), TransactionType.SAVINGS, "В копилку", 3000.0, now - 22 * hour)
        )
        val sampleGoals = listOf(
            SavingsGoal(UUID.randomUUID().toString(), "Подушка безопасности", 11900.0, 50000.0),
            SavingsGoal(UUID.randomUUID().toString(), "Обновление техники", 4500.0, 30000.0)
        )
        _transactions.value = sampleTx
        _goals.value = sampleGoals
        saveTransactions(sampleTx)
        saveGoals(sampleGoals)
    }

    fun snapshot(): FinanceSnapshot {
        val list = _transactions.value
        val income = list.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
        val expense = list.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
        val savings = list.filter { it.type == TransactionType.SAVINGS }.sumOf { it.amount }
        val balance = income - expense - savings
        val delta = if (income > 0) ((income - expense) / income) * 100.0 else 0.0
        return FinanceSnapshot(
            balance = balance,
            totalIncome = income,
            totalExpense = expense,
            totalSavings = savings,
            monthDeltaPercent = delta.coerceIn(-99.9, 99.9)
        )
    }

    fun addTransaction(type: TransactionType, title: String, amount: Double) {
        if (amount <= 0) return
        val cleanTitle = title.trim().ifEmpty { type.label }
        val tx = FinanceTransaction(
            id = UUID.randomUUID().toString(),
            type = type,
            title = cleanTitle,
            amount = amount,
            timestamp = System.currentTimeMillis()
        )
        val updated = listOf(tx) + _transactions.value
        _transactions.value = updated
        saveTransactions(updated)
        WidgetUpdater.updateAll(appContext)
    }

    fun deleteTransaction(id: String) {
        val updated = _transactions.value.filterNot { it.id == id }
        _transactions.value = updated
        saveTransactions(updated)
        WidgetUpdater.updateAll(appContext)
    }

    fun addGoal(title: String, target: Double, initialSaved: Double = 0.0) {
        if (target <= 0) return
        val goal = SavingsGoal(
            id = UUID.randomUUID().toString(),
            title = title.trim().ifEmpty { "Новая цель" },
            saved = initialSaved.coerceAtLeast(0.0),
            target = target
        )
        val updated = _goals.value + goal
        _goals.value = updated
        saveGoals(updated)
    }

    fun topUpGoal(id: String, amount: Double) {
        if (amount <= 0) return
        var goalTitle = "Копилка"
        val updated = _goals.value.map {
            if (it.id == id) {
                goalTitle = it.title
                it.copy(saved = it.saved + amount)
            } else it
        }
        _goals.value = updated
        saveGoals(updated)
        addTransaction(TransactionType.SAVINGS, "Цель: $goalTitle", amount)
    }

    fun deleteGoal(id: String) {
        val updated = _goals.value.filterNot { it.id == id }
        _goals.value = updated
        saveGoals(updated)
    }

    fun setAppTheme(mode: AppThemeMode) {
        _appTheme.value = mode
        prefs.edit().putString(KEY_APP_THEME, mode.key).apply()
    }

    fun setWidgetTheme(mode: AppThemeMode) {
        _widgetTheme.value = mode
        prefs.edit().putString(KEY_WIDGET_THEME, mode.key).apply()
        WidgetUpdater.updateAll(appContext)
    }

    private fun saveTransactions(list: List<FinanceTransaction>) {
        val arr = JSONArray()
        list.forEach { tx ->
            arr.put(JSONObject().apply {
                put("id", tx.id)
                put("type", tx.type.key)
                put("title", tx.title)
                put("amount", tx.amount)
                put("timestamp", tx.timestamp)
            })
        }
        prefs.edit().putString(KEY_TRANSACTIONS, arr.toString()).apply()
    }

    private fun saveGoals(list: List<SavingsGoal>) {
        val arr = JSONArray()
        list.forEach { g ->
            arr.put(JSONObject().apply {
                put("id", g.id)
                put("title", g.title)
                put("saved", g.saved)
                put("target", g.target)
            })
        }
        prefs.edit().putString(KEY_GOALS, arr.toString()).apply()
    }

    private fun parseTransactions(raw: String): List<FinanceTransaction> = try {
        val arr = JSONArray(raw)
        (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            FinanceTransaction(
                id = o.getString("id"),
                type = TransactionType.fromKey(o.optString("type")),
                title = o.optString("title", "Операция"),
                amount = o.optDouble("amount", 0.0),
                timestamp = o.optLong("timestamp", System.currentTimeMillis())
            )
        }
    } catch (_: Exception) {
        emptyList()
    }

    private fun parseGoals(raw: String): List<SavingsGoal> = try {
        val arr = JSONArray(raw)
        (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            SavingsGoal(
                id = o.getString("id"),
                title = o.optString("title", "Цель"),
                saved = o.optDouble("saved", 0.0),
                target = o.optDouble("target", 1000.0)
            )
        }
    } catch (_: Exception) {
        emptyList()
    }

    companion object {
        private const val PREFS_NAME = "finansy_m3_prefs"
        private const val KEY_APP_THEME = "app_theme"
        private const val KEY_WIDGET_THEME = "widget_theme"
        private const val KEY_TRANSACTIONS = "transactions_json"
        private const val KEY_GOALS = "goals_json"
    }
}
