package ru.finansy.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.view.View
import android.widget.RemoteViews
import ru.finansy.app.MainActivity
import ru.finansy.app.QuickEntryActivity
import ru.finansy.app.R
import ru.finansy.app.data.AppThemeMode
import ru.finansy.app.data.FinanceRepository
import ru.finansy.app.data.MoneyFormat
import ru.finansy.app.data.TransactionType
import java.util.Locale

object WidgetUpdater {

    fun updateAll(context: Context) {
        val manager = AppWidgetManager.getInstance(context)
        val ids2x2 = manager.getAppWidgetIds(ComponentName(context, FinanceWidget2x2::class.java))
        val ids2x4 = manager.getAppWidgetIds(ComponentName(context, FinanceWidget2x4::class.java))
        ids2x2.forEach { update2x2(context, manager, it) }
        ids2x4.forEach { update2x4(context, manager, it) }
    }

    fun update2x2(context: Context, manager: AppWidgetManager, widgetId: Int) {
        val repo = FinanceRepository(context)
        val snap = repo.snapshot()
        val theme = repo.widgetTheme.value
        val rv = RemoteViews(context.packageName, R.layout.widget_2x2)

        val bgRes = when (theme) {
            AppThemeMode.LIGHT -> R.drawable.widget_bg_light
            AppThemeMode.DARK -> R.drawable.widget_bg_dark
            AppThemeMode.NOTHING -> R.drawable.widget_bg_nothing
        }
        rv.setInt(R.id.widget_root, "setBackgroundResource", bgRes)

        val primaryColor = when (theme) {
            AppThemeMode.LIGHT -> Color.parseColor("#1A1C19")
            AppThemeMode.DARK -> Color.parseColor("#F1F3F5")
            AppThemeMode.NOTHING -> Color.parseColor("#FFFFFF")
        }
        val secondaryColor = when (theme) {
            AppThemeMode.LIGHT -> Color.parseColor("#6B6F68")
            AppThemeMode.DARK -> Color.parseColor("#9AA1A9")
            AppThemeMode.NOTHING -> Color.parseColor("#9A9A9A")
        }

        rv.setTextViewText(R.id.widget_title, if (theme == AppThemeMode.NOTHING) "БАЛАНС" else "Баланс")
        rv.setTextColor(R.id.widget_title, secondaryColor)
        rv.setTextViewText(R.id.widget_balance, MoneyFormat.rub(snap.balance))
        rv.setTextColor(R.id.widget_balance, primaryColor)

        if (theme == AppThemeMode.NOTHING) {
            rv.setViewVisibility(R.id.widget_delta, View.GONE)
            rv.setViewVisibility(R.id.widget_red_dot, View.VISIBLE)
        } else {
            rv.setViewVisibility(R.id.widget_delta, View.VISIBLE)
            rv.setViewVisibility(R.id.widget_red_dot, View.GONE)
            val sign = if (snap.monthDeltaPercent >= 0) "+" else ""
            rv.setTextViewText(
                R.id.widget_delta,
                String.format(Locale.US, "%s%.1f%% за месяц", sign, snap.monthDeltaPercent)
            )
            rv.setInt(
                R.id.widget_delta,
                "setBackgroundResource",
                if (theme == AppThemeMode.LIGHT) R.drawable.pill_delta_light else R.drawable.pill_delta_dark
            )
            rv.setTextColor(
                R.id.widget_delta,
                if (theme == AppThemeMode.LIGHT) Color.parseColor("#1D5E24") else Color.parseColor("#93DC99")
            )
        }

        when (theme) {
            AppThemeMode.LIGHT -> {
                rv.setInt(R.id.btn_income, "setBackgroundResource", R.drawable.circle_income_light)
                rv.setInt(R.id.btn_expense, "setBackgroundResource", R.drawable.circle_expense_light)
                rv.setInt(R.id.btn_savings, "setBackgroundResource", R.drawable.circle_savings_light)
                rv.setTextColor(R.id.btn_income, Color.parseColor("#1D5E24"))
                rv.setTextColor(R.id.btn_expense, Color.parseColor("#8C2D23"))
                rv.setInt(R.id.btn_savings_icon, "setColorFilter", Color.parseColor("#184F82"))
            }
            AppThemeMode.DARK -> {
                rv.setInt(R.id.btn_income, "setBackgroundResource", R.drawable.circle_income_dark)
                rv.setInt(R.id.btn_expense, "setBackgroundResource", R.drawable.circle_expense_dark)
                rv.setInt(R.id.btn_savings, "setBackgroundResource", R.drawable.circle_savings_dark)
                rv.setTextColor(R.id.btn_income, Color.parseColor("#93DC99"))
                rv.setTextColor(R.id.btn_expense, Color.parseColor("#F2A59E"))
                rv.setInt(R.id.btn_savings_icon, "setColorFilter", Color.parseColor("#93C7FA"))
            }
            AppThemeMode.NOTHING -> {
                rv.setInt(R.id.btn_income, "setBackgroundResource", R.drawable.circle_nothing)
                rv.setInt(R.id.btn_expense, "setBackgroundResource", R.drawable.circle_nothing)
                rv.setInt(R.id.btn_savings, "setBackgroundResource", R.drawable.circle_nothing)
                rv.setTextColor(R.id.btn_income, Color.parseColor("#FFFFFF"))
                rv.setTextColor(R.id.btn_expense, Color.parseColor("#FFFFFF"))
                rv.setInt(R.id.btn_savings_icon, "setColorFilter", Color.parseColor("#FFFFFF"))
            }
        }

        rv.setOnClickPendingIntent(R.id.widget_header, openAppIntent(context, 100 + widgetId))
        rv.setOnClickPendingIntent(R.id.btn_income, quickEntryIntent(context, TransactionType.INCOME, 200 + widgetId))
        rv.setOnClickPendingIntent(R.id.btn_expense, quickEntryIntent(context, TransactionType.EXPENSE, 300 + widgetId))
        rv.setOnClickPendingIntent(R.id.btn_savings, quickEntryIntent(context, TransactionType.SAVINGS, 400 + widgetId))

        manager.updateAppWidget(widgetId, rv)
    }

    fun update2x4(context: Context, manager: AppWidgetManager, widgetId: Int) {
        val repo = FinanceRepository(context)
        val snap = repo.snapshot()
        val theme = repo.widgetTheme.value
        val rv = RemoteViews(context.packageName, R.layout.widget_2x4)

        val bgRes = when (theme) {
            AppThemeMode.LIGHT -> R.drawable.widget_bg_light
            AppThemeMode.DARK -> R.drawable.widget_bg_dark
            AppThemeMode.NOTHING -> R.drawable.widget_bg_nothing
        }
        rv.setInt(R.id.widget_root, "setBackgroundResource", bgRes)

        val primaryColor = when (theme) {
            AppThemeMode.LIGHT -> Color.parseColor("#1A1C19")
            AppThemeMode.DARK -> Color.parseColor("#F1F3F5")
            AppThemeMode.NOTHING -> Color.parseColor("#FFFFFF")
        }
        val secondaryColor = when (theme) {
            AppThemeMode.LIGHT -> Color.parseColor("#6B6F68")
            AppThemeMode.DARK -> Color.parseColor("#9AA1A9")
            AppThemeMode.NOTHING -> Color.parseColor("#9A9A9A")
        }

        rv.setTextViewText(R.id.widget_title, if (theme == AppThemeMode.NOTHING) "БЫСТРЫЙ ВВОД" else "Быстрый ввод")
        rv.setTextColor(R.id.widget_title, secondaryColor)
        rv.setInt(R.id.widget_top_icon, "setColorFilter", secondaryColor)
        rv.setTextViewText(R.id.widget_balance, MoneyFormat.rub(snap.balance))
        rv.setTextColor(R.id.widget_balance, primaryColor)

        val stats = "Доход ${MoneyFormat.compact(snap.totalIncome)}  •  Расход ${MoneyFormat.compact(snap.totalExpense)}  •  Копилка ${MoneyFormat.compact(snap.totalSavings)}"
        rv.setTextViewText(R.id.widget_stats, stats)
        rv.setTextColor(R.id.widget_stats, secondaryColor)

        rv.setViewVisibility(R.id.widget_red_dot, if (theme == AppThemeMode.NOTHING) View.VISIBLE else View.GONE)

        when (theme) {
            AppThemeMode.LIGHT -> {
                rv.setInt(R.id.btn_income, "setBackgroundResource", R.drawable.pill_income_light)
                rv.setInt(R.id.btn_expense, "setBackgroundResource", R.drawable.pill_expense_light)
                rv.setInt(R.id.btn_savings, "setBackgroundResource", R.drawable.pill_savings_light)
                rv.setTextColor(R.id.btn_income, Color.parseColor("#1D5E24"))
                rv.setTextColor(R.id.btn_expense, Color.parseColor("#8C2D23"))
                rv.setTextColor(R.id.btn_savings, Color.parseColor("#184F82"))
            }
            AppThemeMode.DARK -> {
                rv.setInt(R.id.btn_income, "setBackgroundResource", R.drawable.pill_income_dark)
                rv.setInt(R.id.btn_expense, "setBackgroundResource", R.drawable.pill_expense_dark)
                rv.setInt(R.id.btn_savings, "setBackgroundResource", R.drawable.pill_savings_dark)
                rv.setTextColor(R.id.btn_income, Color.parseColor("#93DC99"))
                rv.setTextColor(R.id.btn_expense, Color.parseColor("#F2A59E"))
                rv.setTextColor(R.id.btn_savings, Color.parseColor("#93C7FA"))
            }
            AppThemeMode.NOTHING -> {
                rv.setInt(R.id.btn_income, "setBackgroundResource", R.drawable.pill_nothing)
                rv.setInt(R.id.btn_expense, "setBackgroundResource", R.drawable.pill_nothing)
                rv.setInt(R.id.btn_savings, "setBackgroundResource", R.drawable.pill_nothing)
                rv.setTextColor(R.id.btn_income, Color.parseColor("#FFFFFF"))
                rv.setTextColor(R.id.btn_expense, Color.parseColor("#FFFFFF"))
                rv.setTextColor(R.id.btn_savings, Color.parseColor("#FFFFFF"))
            }
        }

        rv.setOnClickPendingIntent(R.id.widget_header, openAppIntent(context, 1000 + widgetId))
        rv.setOnClickPendingIntent(R.id.btn_income, quickEntryIntent(context, TransactionType.INCOME, 2000 + widgetId))
        rv.setOnClickPendingIntent(R.id.btn_expense, quickEntryIntent(context, TransactionType.EXPENSE, 3000 + widgetId))
        rv.setOnClickPendingIntent(R.id.btn_savings, quickEntryIntent(context, TransactionType.SAVINGS, 4000 + widgetId))

        manager.updateAppWidget(widgetId, rv)
    }

    private fun openAppIntent(context: Context, reqCode: Int): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            context, reqCode, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun quickEntryIntent(context: Context, type: TransactionType, reqCode: Int): PendingIntent {
        val intent = Intent(context, QuickEntryActivity::class.java).apply {
            putExtra(QuickEntryActivity.EXTRA_TYPE, type.key)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            context, reqCode, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
