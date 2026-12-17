package ru.finansy.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import ru.finansy.app.data.AppThemeMode

data class FinansyPalette(
    val mode: AppThemeMode,
    val background: Color,
    val surfaceCard: Color,
    val surfaceElevated: Color,
    val border: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val incomeContainer: Color,
    val incomeContent: Color,
    val expenseContainer: Color,
    val expenseContent: Color,
    val savingsContainer: Color,
    val savingsContent: Color,
    val savingsTrack: Color,
    val fabContainer: Color,
    val fabContent: Color,
    val navContainer: Color,
    val navIndicator: Color,
    val nothingRedDot: Color,
    val isNothing: Boolean
)

val LightPalette = FinansyPalette(
    mode = AppThemeMode.LIGHT,
    background = Color(0xFFF6F4EE),
    surfaceCard = Color(0xFFFFFFFF),
    surfaceElevated = Color(0xFFEEEBE3),
    border = Color(0x00000000),
    textPrimary = Color(0xFF1A1C19),
    textSecondary = Color(0xFF6B6F68),
    incomeContainer = Color(0xFFC5E5C3),
    incomeContent = Color(0xFF1D5E24),
    expenseContainer = Color(0xFFF8CFC8),
    expenseContent = Color(0xFF8C2D23),
    savingsContainer = Color(0xFFC2DDF8),
    savingsContent = Color(0xFF184F82),
    savingsTrack = Color(0xFF96BCE3),
    fabContainer = Color(0xFFE7E2D6),
    fabContent = Color(0xFF1A1C19),
    navContainer = Color(0xFFECE8DF),
    navIndicator = Color(0xFFDCD6C8),
    nothingRedDot = Color(0xFFD71921),
    isNothing = false
)

val DarkPalette = FinansyPalette(
    mode = AppThemeMode.DARK,
    background = Color(0xFF121417),
    surfaceCard = Color(0xFF1E2226),
    surfaceElevated = Color(0xFF282D33),
    border = Color(0x00000000),
    textPrimary = Color(0xFFF1F3F5),
    textSecondary = Color(0xFF9AA1A9),
    incomeContainer = Color(0xFF213C26),
    incomeContent = Color(0xFF93DC99),
    expenseContainer = Color(0xFF472424),
    expenseContent = Color(0xFFF2A59E),
    savingsContainer = Color(0xFF1B344B),
    savingsContent = Color(0xFF93C7FA),
    savingsTrack = Color(0xFF2D4F6E),
    fabContainer = Color(0xFF2A3036),
    fabContent = Color(0xFFF1F3F5),
    navContainer = Color(0xFF1A1E22),
    navIndicator = Color(0xFF2C333B),
    nothingRedDot = Color(0xFFD71921),
    isNothing = false
)

val NothingPalette = FinansyPalette(
    mode = AppThemeMode.NOTHING,
    background = Color(0xFF0A0A0A),
    surfaceCard = Color(0xFF161616),
    surfaceElevated = Color(0xFF1E1E1E),
    border = Color(0xFF2E2E2E),
    textPrimary = Color(0xFFFFFFFF),
    textSecondary = Color(0xFF9A9A9A),
    incomeContainer = Color(0xFF161616),
    incomeContent = Color(0xFFFFFFFF),
    expenseContainer = Color(0xFF161616),
    expenseContent = Color(0xFFFFFFFF),
    savingsContainer = Color(0xFF161616),
    savingsContent = Color(0xFFFFFFFF),
    savingsTrack = Color(0xFF333333),
    fabContainer = Color(0xFF161616),
    fabContent = Color(0xFFFFFFFF),
    navContainer = Color(0xFF0F0F0F),
    navIndicator = Color(0xFF242424),
    nothingRedDot = Color(0xFFD71921),
    isNothing = true
)

val LocalFinansyPalette = staticCompositionLocalOf { LightPalette }

@Composable
fun FinansyTheme(mode: AppThemeMode, content: @Composable () -> Unit) {
    val palette = when (mode) {
        AppThemeMode.LIGHT -> LightPalette
        AppThemeMode.DARK -> DarkPalette
        AppThemeMode.NOTHING -> NothingPalette
    }

    val colorScheme = if (mode == AppThemeMode.LIGHT) {
        lightColorScheme(
            primary = palette.savingsContent,
            background = palette.background,
            surface = palette.surfaceCard,
            onBackground = palette.textPrimary,
            onSurface = palette.textPrimary
        )
    } else {
        darkColorScheme(
            primary = palette.textPrimary,
            background = palette.background,
            surface = palette.surfaceCard,
            onBackground = palette.textPrimary,
            onSurface = palette.textPrimary
        )
    }

    CompositionLocalProvider(LocalFinansyPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            content = content
        )
    }
}
