package com.example.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.example.domain.model.AppLanguage
import com.example.domain.model.AppThemeSkin

/**
 * Declarative Skin Specification for Hisab.
 *
 * Developers can ReSkin the entire app or add a new theme preset by creating a [HisabSkinSpec]
 * and registering it inside [HisabSkinRegistry.skins]. Semantic financial colors (income green /
 * expense red) remain clearly distinguishable in every skin for accounting clarity.
 */
@Immutable
data class HisabSkinSpec(
    val skin: AppThemeSkin,
    val previewPrimary: Color,
    val previewAccent: Color,
    val previewSurface: Color,
    val lightScheme: ColorScheme,
    val darkScheme: ColorScheme,
    val lightHeroStart: Color,
    val lightHeroEnd: Color,
    val darkHeroStart: Color,
    val darkHeroEnd: Color,
    val lightBackground: Color = BackgroundLight,
    val lightSurface: Color = SurfaceLight,
    val lightSurfaceVariant: Color = SurfaceVariantLight,
    val lightBorder: Color = OutlineVariantLight,
    val darkBackground: Color = BackgroundDark,
    val darkSurface: Color = SurfaceDark,
    val darkSurfaceVariant: Color = SurfaceVariantDark,
    val darkBorder: Color = OutlineVariantDark
)

object HisabSkinRegistry {

    private val emeraldSkin = HisabSkinSpec(
        skin = AppThemeSkin.EMERALD,
        previewPrimary = Color(0xFF059669),
        previewAccent = Color(0xFF0D9488),
        previewSurface = Color(0xFFECFDF5),
        lightScheme = lightColorScheme(
            primary = Color(0xFF059669),
            onPrimary = Color.White,
            primaryContainer = Color(0xFFD1FAE5),
            onPrimaryContainer = Color(0xFF064E3B),
            secondary = Color(0xFF0F172A),
            onSecondary = Color.White,
            secondaryContainer = Color(0xFFE2E8F0),
            onSecondaryContainer = Color(0xFF1E293B),
            tertiary = Color(0xFF0D9488),
            tertiaryContainer = Color(0xFFCCFBF1),
            background = BackgroundLight,
            onBackground = OnSurfaceLight,
            surface = SurfaceLight,
            onSurface = OnSurfaceLight,
            surfaceVariant = SurfaceVariantLight,
            onSurfaceVariant = OnSurfaceVariantLight,
            outline = OutlineLight,
            outlineVariant = OutlineVariantLight,
            error = ExpenseRedLight,
            errorContainer = ExpenseContainerLight
        ),
        darkScheme = darkColorScheme(
            primary = Color(0xFF34D399),
            onPrimary = Color(0xFF022C22),
            primaryContainer = Color(0xFF064E3B),
            onPrimaryContainer = Color(0xFFA7F3D0),
            secondary = Color(0xFF94A3B8),
            onSecondary = Color(0xFF0F172A),
            secondaryContainer = Color(0xFF1E293B),
            onSecondaryContainer = Color(0xFFE2E8F0),
            tertiary = Color(0xFF2DD4BF),
            tertiaryContainer = Color(0xFF134E4A),
            background = BackgroundDark,
            onBackground = OnSurfaceDark,
            surface = SurfaceDark,
            onSurface = OnSurfaceDark,
            surfaceVariant = SurfaceVariantDark,
            onSurfaceVariant = OnSurfaceVariantDark,
            outline = OutlineDark,
            outlineVariant = OutlineVariantDark,
            error = ExpenseRedDark,
            errorContainer = ExpenseContainerDark
        ),
        lightHeroStart = Color(0xFF065F46),
        lightHeroEnd = Color(0xFF059669),
        darkHeroStart = Color(0xFF064E3B),
        darkHeroEnd = Color(0xFF047857)
    )

    private val royalIndigoSkin = HisabSkinSpec(
        skin = AppThemeSkin.ROYAL_INDIGO,
        previewPrimary = Color(0xFF4F46E5),
        previewAccent = Color(0xFF2563EB),
        previewSurface = Color(0xFFEEF2FF),
        lightScheme = lightColorScheme(
            primary = Color(0xFF4F46E5),
            onPrimary = Color.White,
            primaryContainer = Color(0xFFE0E7FF),
            onPrimaryContainer = Color(0xFF312E81),
            secondary = Color(0xFF1E293B),
            onSecondary = Color.White,
            secondaryContainer = Color(0xFFE2E8F0),
            onSecondaryContainer = Color(0xFF1E293B),
            tertiary = Color(0xFF2563EB),
            tertiaryContainer = Color(0xFFDBEAFE),
            background = Color(0xFFF8FAFC),
            onBackground = Color(0xFF0F172A),
            surface = Color.White,
            onSurface = Color(0xFF0F172A),
            surfaceVariant = Color(0xFFF1F5F9),
            onSurfaceVariant = Color(0xFF64748B),
            outline = Color(0xFFCBD5E1),
            outlineVariant = Color(0xFFE2E8F0),
            error = ExpenseRedLight,
            errorContainer = ExpenseContainerLight
        ),
        darkScheme = darkColorScheme(
            primary = Color(0xFF818CF8),
            onPrimary = Color(0xFF1E1B4B),
            primaryContainer = Color(0xFF312E81),
            onPrimaryContainer = Color(0xFFE0E7FF),
            secondary = Color(0xFF94A3B8),
            onSecondary = Color(0xFF0F172A),
            secondaryContainer = Color(0xFF1E293B),
            onSecondaryContainer = Color(0xFFE2E8F0),
            tertiary = Color(0xFF60A5FA),
            tertiaryContainer = Color(0xFF1E3A8A),
            background = Color(0xFF090D1A),
            onBackground = Color(0xFFF8FAFC),
            surface = Color(0xFF111827),
            onSurface = Color(0xFFF8FAFC),
            surfaceVariant = Color(0xFF1E293B),
            onSurfaceVariant = Color(0xFF94A3B8),
            outline = Color(0xFF334155),
            outlineVariant = Color(0xFF1E293B),
            error = ExpenseRedDark,
            errorContainer = ExpenseContainerDark
        ),
        lightHeroStart = Color(0xFF312E81),
        lightHeroEnd = Color(0xFF4F46E5),
        darkHeroStart = Color(0xFF1E1B4B),
        darkHeroEnd = Color(0xFF3730A3)
    )

    private val warmTerracottaSkin = HisabSkinSpec(
        skin = AppThemeSkin.WARM_TERRACOTTA,
        previewPrimary = Color(0xFFB45309),
        previewAccent = Color(0xFFD97706),
        previewSurface = Color(0xFFFEF3C7),
        lightBackground = Color(0xFFFAF7F2),
        lightSurface = Color(0xFFFFFEFB),
        lightSurfaceVariant = Color(0xFFF3EDE2),
        lightBorder = Color(0xFFE6DEC8),
        darkBackground = Color(0xFF14110E),
        darkSurface = Color(0xFF1D1814),
        darkSurfaceVariant = Color(0xFF29221C),
        darkBorder = Color(0xFF3A3027),
        lightScheme = lightColorScheme(
            primary = Color(0xFFB45309),
            onPrimary = Color.White,
            primaryContainer = Color(0xFFFEF3C7),
            onPrimaryContainer = Color(0xFF78350F),
            secondary = Color(0xFF44403C),
            onSecondary = Color.White,
            secondaryContainer = Color(0xFFE7E5E4),
            onSecondaryContainer = Color(0xFF292524),
            tertiary = Color(0xFF0F766E),
            tertiaryContainer = Color(0xFFCCFBF1),
            background = Color(0xFFFAF7F2),
            onBackground = Color(0xFF1C1917),
            surface = Color(0xFFFFFEFB),
            onSurface = Color(0xFF1C1917),
            surfaceVariant = Color(0xFFF3EDE2),
            onSurfaceVariant = Color(0xFF78716C),
            outline = Color(0xFFD6D3D1),
            outlineVariant = Color(0xFFE6DEC8),
            error = ExpenseRedLight,
            errorContainer = ExpenseContainerLight
        ),
        darkScheme = darkColorScheme(
            primary = Color(0xFFFBBF24),
            onPrimary = Color(0xFF451A03),
            primaryContainer = Color(0xFF78350F),
            onPrimaryContainer = Color(0xFFFEF3C7),
            secondary = Color(0xFFA8A29E),
            onSecondary = Color(0xFF1C1917),
            secondaryContainer = Color(0xFF292524),
            onSecondaryContainer = Color(0xFFE7E5E4),
            tertiary = Color(0xFF2DD4BF),
            tertiaryContainer = Color(0xFF134E4A),
            background = Color(0xFF14110E),
            onBackground = Color(0xFFFAF8F5),
            surface = Color(0xFF1D1814),
            onSurface = Color(0xFFFAF8F5),
            surfaceVariant = Color(0xFF29221C),
            onSurfaceVariant = Color(0xFFA8A29E),
            outline = Color(0xFF44403C),
            outlineVariant = Color(0xFF3A3027),
            error = ExpenseRedDark,
            errorContainer = ExpenseContainerDark
        ),
        lightHeroStart = Color(0xFF78350F),
        lightHeroEnd = Color(0xFFD97706),
        darkHeroStart = Color(0xFF451A03),
        darkHeroEnd = Color(0xFF92400E)
    )

    private val oceanTealSkin = HisabSkinSpec(
        skin = AppThemeSkin.OCEAN_TEAL,
        previewPrimary = Color(0xFF0284C7),
        previewAccent = Color(0xFF0D9488),
        previewSurface = Color(0xFFE0F2FE),
        lightScheme = lightColorScheme(
            primary = Color(0xFF0284C7),
            onPrimary = Color.White,
            primaryContainer = Color(0xFFE0F2FE),
            onPrimaryContainer = Color(0xFF0C4A6E),
            secondary = Color(0xFF0F172A),
            onSecondary = Color.White,
            secondaryContainer = Color(0xFFE2E8F0),
            onSecondaryContainer = Color(0xFF1E293B),
            tertiary = Color(0xFF0D9488),
            tertiaryContainer = Color(0xFFCCFBF1),
            background = Color(0xFFF4F9FC),
            onBackground = Color(0xFF0F172A),
            surface = Color.White,
            onSurface = Color(0xFF0F172A),
            surfaceVariant = Color(0xFFE8F1F8),
            onSurfaceVariant = Color(0xFF475569),
            outline = Color(0xFFCBD5E1),
            outlineVariant = Color(0xFFDBEAFE),
            error = ExpenseRedLight,
            errorContainer = ExpenseContainerLight
        ),
        darkScheme = darkColorScheme(
            primary = Color(0xFF38BDF8),
            onPrimary = Color(0xFF082F49),
            primaryContainer = Color(0xFF0C4A6E),
            onPrimaryContainer = Color(0xFFE0F2FE),
            secondary = Color(0xFF94A3B8),
            onSecondary = Color(0xFF0F172A),
            secondaryContainer = Color(0xFF1E293B),
            onSecondaryContainer = Color(0xFFE2E8F0),
            tertiary = Color(0xFF2DD4BF),
            tertiaryContainer = Color(0xFF134E4A),
            background = Color(0xFF07131E),
            onBackground = Color(0xFFF0F9FF),
            surface = Color(0xFF0C1B2A),
            onSurface = Color(0xFFF0F9FF),
            surfaceVariant = Color(0xFF15293D),
            onSurfaceVariant = Color(0xFF94A3B8),
            outline = Color(0xFF334155),
            outlineVariant = Color(0xFF1E3A5F),
            error = ExpenseRedDark,
            errorContainer = ExpenseContainerDark
        ),
        lightHeroStart = Color(0xFF0C4A6E),
        lightHeroEnd = Color(0xFF0284C7),
        darkHeroStart = Color(0xFF082F49),
        darkHeroEnd = Color(0xFF0369A1)
    )

    private val crimsonRoseSkin = HisabSkinSpec(
        skin = AppThemeSkin.CRIMSON_ROSE,
        previewPrimary = Color(0xFFBE185D),
        previewAccent = Color(0xFFE11D48),
        previewSurface = Color(0xFFFCE7F3),
        lightScheme = lightColorScheme(
            primary = Color(0xFFBE185D),
            onPrimary = Color.White,
            primaryContainer = Color(0xFFFCE7F3),
            onPrimaryContainer = Color(0xFF831843),
            secondary = Color(0xFF1E293B),
            onSecondary = Color.White,
            secondaryContainer = Color(0xFFE2E8F0),
            onSecondaryContainer = Color(0xFF1E293B),
            tertiary = Color(0xFF7C3AED),
            tertiaryContainer = Color(0xFFEDE9FE),
            background = Color(0xFFFDF8FA),
            onBackground = Color(0xFF18181B),
            surface = Color.White,
            onSurface = Color(0xFF18181B),
            surfaceVariant = Color(0xFFF4ECF0),
            onSurfaceVariant = Color(0xFF64748B),
            outline = Color(0xFFD4D4D8),
            outlineVariant = Color(0xFFF3E4EC),
            error = ExpenseRedLight,
            errorContainer = ExpenseContainerLight
        ),
        darkScheme = darkColorScheme(
            primary = Color(0xFFF472B6),
            onPrimary = Color(0xFF500724),
            primaryContainer = Color(0xFF831843),
            onPrimaryContainer = Color(0xFFFCE7F3),
            secondary = Color(0xFFA1A1AA),
            onSecondary = Color(0xFF18181B),
            secondaryContainer = Color(0xFF27272A),
            onSecondaryContainer = Color(0xFFE4E4E7),
            tertiary = Color(0xFFA78BFA),
            tertiaryContainer = Color(0xFF4C1D95),
            background = Color(0xFF130B10),
            onBackground = Color(0xFFFAFAFA),
            surface = Color(0xFF1C1118),
            onSurface = Color(0xFFFAFAFA),
            surfaceVariant = Color(0xFF2B1A24),
            onSurfaceVariant = Color(0xFFA1A1AA),
            outline = Color(0xFF3F3F46),
            outlineVariant = Color(0xFF38202F),
            error = ExpenseRedDark,
            errorContainer = ExpenseContainerDark
        ),
        lightHeroStart = Color(0xFF831843),
        lightHeroEnd = Color(0xFFDB2777),
        darkHeroStart = Color(0xFF500724),
        darkHeroEnd = Color(0xFF9D174D)
    )

    private val midnightGoldSkin = HisabSkinSpec(
        skin = AppThemeSkin.MIDNIGHT_GOLD,
        previewPrimary = Color(0xFF0F172A),
        previewAccent = Color(0xFFEAB308),
        previewSurface = Color(0xFFFEF9C3),
        lightScheme = lightColorScheme(
            primary = Color(0xFF0F172A),
            onPrimary = Color(0xFFFEF08A),
            primaryContainer = Color(0xFFFEF08A),
            onPrimaryContainer = Color(0xFF422006),
            secondary = Color(0xFFCA8A04),
            onSecondary = Color.White,
            secondaryContainer = Color(0xFFFEF9C3),
            onSecondaryContainer = Color(0xFF422006),
            tertiary = Color(0xFF059669),
            tertiaryContainer = Color(0xFFD1FAE5),
            background = Color(0xFFF8FAFC),
            onBackground = Color(0xFF0F172A),
            surface = Color.White,
            onSurface = Color(0xFF0F172A),
            surfaceVariant = Color(0xFFF1F5F9),
            onSurfaceVariant = Color(0xFF475569),
            outline = Color(0xFFCBD5E1),
            outlineVariant = Color(0xFFE2E8F0),
            error = ExpenseRedLight,
            errorContainer = ExpenseContainerLight
        ),
        darkScheme = darkColorScheme(
            primary = Color(0xFFFACC15),
            onPrimary = Color(0xFF1C1917),
            primaryContainer = Color(0xFF422006),
            onPrimaryContainer = Color(0xFFFEF08A),
            secondary = Color(0xFFE2E8F0),
            onSecondary = Color(0xFF0F172A),
            secondaryContainer = Color(0xFF1E293B),
            onSecondaryContainer = Color(0xFFF8FAFC),
            tertiary = Color(0xFF34D399),
            tertiaryContainer = Color(0xFF064E3B),
            background = Color(0xFF09090B),
            onBackground = Color(0xFFFAFAFA),
            surface = Color(0xFF121216),
            onSurface = Color(0xFFFAFAFA),
            surfaceVariant = Color(0xFF1E1E24),
            onSurfaceVariant = Color(0xFFA1A1AA),
            outline = Color(0xFF3F3F46),
            outlineVariant = Color(0xFF27272A),
            error = ExpenseRedDark,
            errorContainer = ExpenseContainerDark
        ),
        lightHeroStart = Color(0xFF0F172A),
        lightHeroEnd = Color(0xFF334155),
        darkHeroStart = Color(0xFF18181B),
        darkHeroEnd = Color(0xFF27272A)
    )

    val skins: List<HisabSkinSpec> = listOf(
        emeraldSkin,
        royalIndigoSkin,
        warmTerracottaSkin,
        oceanTealSkin,
        crimsonRoseSkin,
        midnightGoldSkin
    )

    fun getSpec(skin: AppThemeSkin): HisabSkinSpec =
        skins.firstOrNull { it.skin == skin } ?: emeraldSkin

    fun extendedColors(
        spec: HisabSkinSpec,
        darkTheme: Boolean,
        language: AppLanguage
    ): HisabExtendedColors {
        return if (darkTheme) {
            HisabExtendedColors(
                income = IncomeGreenDark,
                incomeContainer = IncomeContainerDark,
                expense = ExpenseRedDark,
                expenseContainer = ExpenseContainerDark,
                cardBorder = spec.darkBorder,
                heroStart = spec.darkHeroStart,
                heroEnd = spec.darkHeroEnd,
                subtleText = OnSurfaceVariantDark,
                numericFont = numericFontFamily(language)
            )
        } else {
            HisabExtendedColors(
                income = IncomeGreenLight,
                incomeContainer = IncomeContainerLight,
                expense = ExpenseRedLight,
                expenseContainer = ExpenseContainerLight,
                cardBorder = spec.lightBorder,
                heroStart = spec.lightHeroStart,
                heroEnd = spec.lightHeroEnd,
                subtleText = OnSurfaceVariantLight,
                numericFont = numericFontFamily(language)
            )
        }
    }
}
