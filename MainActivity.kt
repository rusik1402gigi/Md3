package ru.finansy.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.finansy.app.data.AppThemeMode
import ru.finansy.app.data.FinanceRepository
import ru.finansy.app.data.TransactionType
import ru.finansy.app.ui.AddTransactionDialog
import ru.finansy.app.ui.GoalsScreen
import ru.finansy.app.ui.HistoryScreen
import ru.finansy.app.ui.HomeScreen
import ru.finansy.app.ui.ThemeSettingsDialog
import ru.finansy.app.ui.theme.FinansyTheme
import ru.finansy.app.ui.theme.LocalFinansyPalette

enum class NavTab(val label: String, val icon: ImageVector) {
    HOME("Главная", Icons.Rounded.Home),
    HISTORY("История", Icons.Rounded.History),
    GOALS("Цели", Icons.Rounded.TrackChanges)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repo = FinanceRepository(this)
        setContent {
            val appTheme by repo.appTheme.collectAsState()
            val widgetTheme by repo.widgetTheme.collectAsState()
            FinansyTheme(mode = appTheme) {
                FinansyApp(
                    repo = repo,
                    appTheme = appTheme,
                    widgetTheme = widgetTheme
                )
            }
        }
    }
}

@Composable
private fun FinansyApp(
    repo: FinanceRepository,
    appTheme: AppThemeMode,
    widgetTheme: AppThemeMode
) {
    val p = LocalFinansyPalette.current
    val transactions by repo.transactions.collectAsState()
    val goals by repo.goals.collectAsState()
    val snapshot = remember(transactions) { repo.snapshot() }

    var selectedTab by remember { mutableStateOf(NavTab.HOME) }
    var showAddDialog by remember { mutableStateOf(false) }
    var addDialogType by remember { mutableStateOf(TransactionType.EXPENSE) }
    var showThemeDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = p.background,
        floatingActionButton = {
            if (selectedTab != NavTab.GOALS) {
                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .clip(if (p.isNothing) CircleShape else RoundedCornerShape(18.dp))
                        .background(p.fabContainer)
                        .then(
                            if (p.isNothing) Modifier.border(1.dp, p.border, CircleShape) else Modifier
                        )
                        .clickable {
                            addDialogType = TransactionType.EXPENSE
                            showAddDialog = true
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Добавить",
                        tint = p.fabContent,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        },
        bottomBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(p.navContainer)
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                NavTab.entries.forEach { tab ->
                    val active = tab == selectedTab
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { selectedTab = tab }
                            .padding(horizontal = 16.dp, vertical = 4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (active) p.navIndicator else Color.Transparent)
                                .padding(horizontal = 18.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.label,
                                tint = if (active) p.textPrimary else p.textSecondary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = tab.label,
                            fontSize = 11.sp,
                            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (active) p.textPrimary else p.textSecondary,
                            fontFamily = if (p.isNothing) FontFamily.Monospace else FontFamily.Default
                        )
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .statusBarsPadding()
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (p.isNothing) "ФИНАНСЫ" else "Финансы",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = if (p.isNothing) 2.sp else 0.sp,
                    fontFamily = if (p.isNothing) FontFamily.Monospace else FontFamily.Default,
                    color = p.textPrimary
                )
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(p.surfaceCard)
                        .then(if (p.isNothing) Modifier.border(1.dp, p.border, CircleShape) else Modifier)
                        .clickable { showThemeDialog = true },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Palette,
                        contentDescription = "Темы",
                        tint = p.textPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            when (selectedTab) {
                NavTab.HOME -> HomeScreen(
                    snapshot = snapshot,
                    transactions = transactions,
                    onQuickAdd = { type ->
                        addDialogType = type
                        showAddDialog = true
                    },
                    onDelete = { repo.deleteTransaction(it) }
                )
                NavTab.HISTORY -> HistoryScreen(
                    transactions = transactions,
                    onDelete = { repo.deleteTransaction(it) }
                )
                NavTab.GOALS -> GoalsScreen(
                    goals = goals,
                    totalSavings = snapshot.totalSavings,
                    onAddGoal = { title, target, init -> repo.addGoal(title, target, init) },
                    onTopUp = { id, amt -> repo.topUpGoal(id, amt) },
                    onDelete = { repo.deleteGoal(it) }
                )
            }
        }
    }

    if (showAddDialog) {
        AddTransactionDialog(
            initialType = addDialogType,
            onDismiss = { showAddDialog = false },
            onSave = { type, title, amount ->
                repo.addTransaction(type, title, amount)
                showAddDialog = false
            }
        )
    }

    if (showThemeDialog) {
        ThemeSettingsDialog(
            appTheme = appTheme,
            widgetTheme = widgetTheme,
            onAppThemeChange = { repo.setAppTheme(it) },
            onWidgetThemeChange = { repo.setWidgetTheme(it) },
            onDismiss = { showThemeDialog = false }
        )
    }
}
