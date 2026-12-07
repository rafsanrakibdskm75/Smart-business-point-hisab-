package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.example.domain.model.AppLanguage
import com.example.domain.model.AppThemeSkin
import com.example.domain.model.ThemeMode

@Immutable
data class HisabExtendedColors(
    val income: Color,
    val incomeContainer: Color,
    val expense: Color,
    val expenseContainer: Color,
    val cardBorder: Color,
    val heroStart: Color,
    val heroEnd: Color,
    val subtleText: Color,
    val numericFont: FontFamily
)

val LocalHisabColors = staticCompositionLocalOf {
    HisabExtendedColors(
        income = IncomeGreenLight,
        incomeContainer = IncomeContainerLight,
        expense = ExpenseRedLight,
        expenseContainer = ExpenseContainerLight,
        cardBorder = OutlineVariantLight,
        heroStart = HeroEmeraldStartLight,
        heroEnd = HeroEmeraldEndLight,
        subtleText = OnSurfaceVariantLight,
        numericFont = JetBrainsMonoFamily
    )
}

private val HisabShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun HisabTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    themeSkin: AppThemeSkin = AppThemeSkin.EMERALD,
    language: AppLanguage = AppLanguage.EN,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val spec = HisabSkinRegistry.getSpec(themeSkin)
    val colorScheme = if (darkTheme) spec.darkScheme else spec.lightScheme
    val extended = HisabSkinRegistry.extendedColors(spec, darkTheme, language)

    CompositionLocalProvider(LocalHisabColors provides extended) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = hisabTypography(language),
            shapes = HisabShapes,
            content = content
        )
    }
}
