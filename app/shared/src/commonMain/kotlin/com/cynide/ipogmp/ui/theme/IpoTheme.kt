package com.cynide.ipogmp.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.shape.RoundedCornerShape
import com.cynide.ipogmp.model.ThemeConfig
import com.cynide.ipogmp.model.ThemeMode
import com.cynide.ipogmp.model.ThemePalette
import com.cynide.ipogmp.platform.PlatformSystemBarsEffect
import com.cynide.ipogmp.platform.platformDynamicColorScheme
import ipogmp.app.shared.generated.resources.Res
import ipogmp.app.shared.generated.resources.inter_bold
import ipogmp.app.shared.generated.resources.inter_medium
import ipogmp.app.shared.generated.resources.inter_regular
import ipogmp.app.shared.generated.resources.inter_semibold
import org.jetbrains.compose.resources.Font

@Immutable
data class IpoSemanticColors(
    val gainContainer: Color,
    val onGainContainer: Color,
    val lossContainer: Color,
    val onLossContainer: Color,
    val neutralContainer: Color,
    val onNeutralContainer: Color,
    val fireAccent: Color,
)

private val LightSemanticColors = IpoSemanticColors(
    gainContainer = Color(0xFFD8F5E3),
    onGainContainer = Color(0xFF0A5C30),
    lossContainer = Color(0xFFFFDAD6),
    onLossContainer = Color(0xFF93000A),
    neutralContainer = Color(0xFFE7EBF0),
    onNeutralContainer = Color(0xFF424A54),
    fireAccent = Color(0xFFE65100),
)

private val DarkSemanticColors = IpoSemanticColors(
    gainContainer = Color(0xFF103E26),
    onGainContainer = Color(0xFF7BE8A6),
    lossContainer = Color(0xFF5A161A),
    onLossContainer = Color(0xFFFFB4AB),
    neutralContainer = Color(0xFF2B3139),
    onNeutralContainer = Color(0xFFC2CBD6),
    fireAccent = Color(0xFFFF9800),
)

val LocalIpoColors = staticCompositionLocalOf { LightSemanticColors }

private val IndigoLightScheme = lightColorScheme(
    primary = Color(0xFF2855D6),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFDCE4FF),
    onPrimaryContainer = Color(0xFF001849),
    secondary = Color(0xFF0D7A5F),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFC8F2E2),
    onSecondaryContainer = Color(0xFF002117),
    tertiary = Color(0xFF6B4FA2),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFEADDFF),
    onTertiaryContainer = Color(0xFF250B56),
    background = Color(0xFFF7F9FC),
    onBackground = Color(0xFF161B22),
    surface = Color(0xFFF7F9FC),
    onSurface = Color(0xFF161B22),
    surfaceVariant = Color(0xFFE3E8F2),
    onSurfaceVariant = Color(0xFF434A57),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF1F4FA),
    surfaceContainer = Color(0xFFEBEEF6),
    surfaceContainerHigh = Color(0xFFE4E9F2),
    outline = Color(0xFF747C8C),
    outlineVariant = Color(0xFFC4CBD9),
)

private val IndigoDarkScheme = darkColorScheme(
    primary = Color(0xFFB3C5FF),
    onPrimary = Color(0xFF002B75),
    primaryContainer = Color(0xFF0A3EA8),
    onPrimaryContainer = Color(0xFFDCE4FF),
    secondary = Color(0xFF72D9B8),
    onSecondary = Color(0xFF00382A),
    secondaryContainer = Color(0xFF00513E),
    onSecondaryContainer = Color(0xFFC8F2E2),
    tertiary = Color(0xFFD3BCFD),
    onTertiary = Color(0xFF3B1E70),
    tertiaryContainer = Color(0xFF523688),
    onTertiaryContainer = Color(0xFFEADDFF),
    background = Color(0xFF0F131A),
    onBackground = Color(0xFFE4E8F0),
    surface = Color(0xFF0F131A),
    onSurface = Color(0xFFE4E8F0),
    surfaceVariant = Color(0xFF282F3D),
    onSurfaceVariant = Color(0xFFC2C9D8),
    surfaceContainerLowest = Color(0xFF0A0D12),
    surfaceContainerLow = Color(0xFF161B24),
    surfaceContainer = Color(0xFF1C222D),
    surfaceContainerHigh = Color(0xFF232A38),
    outline = Color(0xFF8C94A5),
    outlineVariant = Color(0xFF3E4656),
)

private val EmeraldLightScheme = lightColorScheme(
    primary = Color(0xFF0E6E47),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFA7F3CC),
    onPrimaryContainer = Color(0xFF002112),
    secondary = Color(0xFF3E6373),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFC2E8FA),
    onSecondaryContainer = Color(0xFF001F29),
    tertiary = Color(0xFF855300),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFDDB7),
    onTertiaryContainer = Color(0xFF2A1700),
    background = Color(0xFFF5FAF7),
    onBackground = Color(0xFF151D19),
    surface = Color(0xFFF5FAF7),
    onSurface = Color(0xFF151D19),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFEFF6F1),
    surfaceContainer = Color(0xFFE8F0EB),
    surfaceContainerHigh = Color(0xFFE1EAE4),
)

private val EmeraldDarkScheme = darkColorScheme(
    primary = Color(0xFF7BE0AE),
    onPrimary = Color(0xFF003822),
    primaryContainer = Color(0xFF005233),
    onPrimaryContainer = Color(0xFFA7F3CC),
    secondary = Color(0xFFA6CCDE),
    onSecondary = Color(0xFF083543),
    secondaryContainer = Color(0xFF254B5A),
    onSecondaryContainer = Color(0xFFC2E8FA),
    tertiary = Color(0xFFFFBA5C),
    onTertiary = Color(0xFF472A00),
    tertiaryContainer = Color(0xFF653E00),
    onTertiaryContainer = Color(0xFFFFDDB7),
    background = Color(0xFF0E1512),
    onBackground = Color(0xFFE0E8E3),
    surface = Color(0xFF0E1512),
    onSurface = Color(0xFFE0E8E3),
    surfaceContainerLowest = Color(0xFF090F0C),
    surfaceContainerLow = Color(0xFF151D19),
    surfaceContainer = Color(0xFF1B241F),
    surfaceContainerHigh = Color(0xFF222D27),
)

private val OceanLightScheme = lightColorScheme(
    primary = Color(0xFF006480),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFBFE9FF),
    onPrimaryContainer = Color(0xFF001F29),
    secondary = Color(0xFF4C616B),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFCFE6F2),
    onSecondaryContainer = Color(0xFF081E27),
    tertiary = Color(0xFF5B5B7E),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFE1E0FF),
    onTertiaryContainer = Color(0xFF181837),
    background = Color(0xFFF5F9FB),
    onBackground = Color(0xFF161C1F),
    surface = Color(0xFFF5F9FB),
    onSurface = Color(0xFF161C1F),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFEEF4F7),
    surfaceContainer = Color(0xFFE7EFF2),
    surfaceContainerHigh = Color(0xFFE0E9ED),
)

private val OceanDarkScheme = darkColorScheme(
    primary = Color(0xFF6FD3F7),
    onPrimary = Color(0xFF003545),
    primaryContainer = Color(0xFF004D63),
    onPrimaryContainer = Color(0xFFBFE9FF),
    secondary = Color(0xFFB3CAD5),
    onSecondary = Color(0xFF1E333C),
    secondaryContainer = Color(0xFF354A53),
    onSecondaryContainer = Color(0xFFCFE6F2),
    tertiary = Color(0xFFC4C3EB),
    onTertiary = Color(0xFF2D2D4D),
    tertiaryContainer = Color(0xFF434465),
    onTertiaryContainer = Color(0xFFE1E0FF),
    background = Color(0xFF0E1417),
    onBackground = Color(0xFFE0E6EA),
    surface = Color(0xFF0E1417),
    onSurface = Color(0xFFE0E6EA),
    surfaceContainerLowest = Color(0xFF090E10),
    surfaceContainerLow = Color(0xFF151C20),
    surfaceContainer = Color(0xFF1B2328),
    surfaceContainerHigh = Color(0xFF232C31),
)

private val AmoledLightScheme = lightColorScheme(
    primary = Color(0xFF18181B),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE4E4E7),
    onPrimaryContainer = Color(0xFF09090B),
    secondary = Color(0xFF52525B),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFF4F4F5),
    onSecondaryContainer = Color(0xFF18181B),
    tertiary = Color(0xFF0F766E),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFCCFBF1),
    onTertiaryContainer = Color(0xFF042F2E),
    background = Color(0xFFFFFFFF),
    onBackground = Color(0xFF09090B),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF09090B),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF7F7F8),
    surfaceContainer = Color(0xFFF0F0F2),
    surfaceContainerHigh = Color(0xFFE7E7EA),
)

private val AmoledDarkScheme = darkColorScheme(
    primary = Color(0xFFE4E4E7),
    onPrimary = Color(0xFF09090B),
    primaryContainer = Color(0xFF27272A),
    onPrimaryContainer = Color(0xFFFAFAFA),
    secondary = Color(0xFFA1A1AA),
    onSecondary = Color(0xFF18181B),
    secondaryContainer = Color(0xFF18181B),
    onSecondaryContainer = Color(0xFFE4E4E7),
    tertiary = Color(0xFF34D399),
    onTertiary = Color(0xFF022C22),
    tertiaryContainer = Color(0xFF064E3B),
    onTertiaryContainer = Color(0xFFD1FAE5),
    background = Color(0xFF000000),
    onBackground = Color(0xFFF4F4F5),
    surface = Color(0xFF000000),
    onSurface = Color(0xFFF4F4F5),
    surfaceContainerLowest = Color(0xFF000000),
    surfaceContainerLow = Color(0xFF0A0A0C),
    surfaceContainer = Color(0xFF111114),
    surfaceContainerHigh = Color(0xFF19191E),
)

private val AmberLightScheme = lightColorScheme(
    primary = Color(0xFFB45309),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFEF3C7),
    onPrimaryContainer = Color(0xFF451A03),
    secondary = Color(0xFF78716C),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFF5F5F4),
    onSecondaryContainer = Color(0xFF292524),
    tertiary = Color(0xFF15803D),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFDCFCE7),
    onTertiaryContainer = Color(0xFF052E16),
    background = Color(0xFFFCFBF8),
    onBackground = Color(0xFF1C1917),
    surface = Color(0xFFFCFBF8),
    onSurface = Color(0xFF1C1917),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF6F3EC),
    surfaceContainer = Color(0xFFEFECE3),
    surfaceContainerHigh = Color(0xFFE7E2D7),
)

private val AmberDarkScheme = darkColorScheme(
    primary = Color(0xFFFBBF24),
    onPrimary = Color(0xFF422006),
    primaryContainer = Color(0xFF6B3A08),
    onPrimaryContainer = Color(0xFFFEF3C7),
    secondary = Color(0xFFD6D3D1),
    onSecondary = Color(0xFF292524),
    secondaryContainer = Color(0xFF3E3A37),
    onSecondaryContainer = Color(0xFFF5F5F4),
    tertiary = Color(0xFF4ADE80),
    onTertiary = Color(0xFF052E16),
    tertiaryContainer = Color(0xFF14532D),
    onTertiaryContainer = Color(0xFFDCFCE7),
    background = Color(0xFF12100E),
    onBackground = Color(0xFFF5F3EF),
    surface = Color(0xFF12100E),
    onSurface = Color(0xFFF5F3EF),
    surfaceContainerLowest = Color(0xFF0B0A08),
    surfaceContainerLow = Color(0xFF1A1714),
    surfaceContainer = Color(0xFF221E1A),
    surfaceContainerHigh = Color(0xFF2B2621),
)

private val RoseLightScheme = lightColorScheme(
    primary = Color(0xFFBE185D),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFCE7F3),
    onPrimaryContainer = Color(0xFF500724),
    secondary = Color(0xFF715B66),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFF8E7EF),
    onSecondaryContainer = Color(0xFF291720),
    tertiary = Color(0xFF7C3AED),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFEDE9FE),
    onTertiaryContainer = Color(0xFF2E1065),
    background = Color(0xFFFDFAFC),
    onBackground = Color(0xFF1F161B),
    surface = Color(0xFFFDFAFC),
    onSurface = Color(0xFF1F161B),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF8F1F5),
    surfaceContainer = Color(0xFFF2E8EE),
    surfaceContainerHigh = Color(0xFFEBE0E7),
)

private val RoseDarkScheme = darkColorScheme(
    primary = Color(0xFFF472B6),
    onPrimary = Color(0xFF4C0524),
    primaryContainer = Color(0xFF7A1542),
    onPrimaryContainer = Color(0xFFFCE7F3),
    secondary = Color(0xFFDDC0CD),
    onSecondary = Color(0xFF3A2530),
    secondaryContainer = Color(0xFF4F3844),
    onSecondaryContainer = Color(0xFFF8E7EF),
    tertiary = Color(0xFFC4B5FD),
    onTertiary = Color(0xFF2E1065),
    tertiaryContainer = Color(0xFF4C1D95),
    onTertiaryContainer = Color(0xFFEDE9FE),
    background = Color(0xFF140F12),
    onBackground = Color(0xFFF4EBF0),
    surface = Color(0xFF140F12),
    onSurface = Color(0xFFF4EBF0),
    surfaceContainerLowest = Color(0xFF0D090B),
    surfaceContainerLow = Color(0xFF1C1519),
    surfaceContainer = Color(0xFF241C20),
    surfaceContainerHigh = Color(0xFF2E2429),
)

private val NordLightScheme = lightColorScheme(
    primary = Color(0xFF4C566A),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD8DEE9),
    onPrimaryContainer = Color(0xFF2E3440),
    secondary = Color(0xFF5E81AC),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE5ECF4),
    onSecondaryContainer = Color(0xFF243447),
    tertiary = Color(0xFF88C0D0),
    onTertiary = Color(0xFF1B2B32),
    tertiaryContainer = Color(0xFFE2F1F5),
    onTertiaryContainer = Color(0xFF1B2B32),
    background = Color(0xFFECEFF4),
    onBackground = Color(0xFF2E3440),
    surface = Color(0xFFECEFF4),
    onSurface = Color(0xFF2E3440),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFE5E9F0),
    surfaceContainer = Color(0xFFDDE3EC),
    surfaceContainerHigh = Color(0xFFD4DCE7),
)

private val NordDarkScheme = darkColorScheme(
    primary = Color(0xFF88C0D0),
    onPrimary = Color(0xFF1B2B32),
    primaryContainer = Color(0xFF3B4252),
    onPrimaryContainer = Color(0xFFECEFF4),
    secondary = Color(0xFF81A1C1),
    onSecondary = Color(0xFF1E2833),
    secondaryContainer = Color(0xFF434C5E),
    onSecondaryContainer = Color(0xFFE5E9F0),
    tertiary = Color(0xFFA3BE8C),
    onTertiary = Color(0xFF1E2B16),
    tertiaryContainer = Color(0xFF35452A),
    onTertiaryContainer = Color(0xFFE5F2DC),
    background = Color(0xFF2E3440),
    onBackground = Color(0xFFECEFF4),
    surface = Color(0xFF2E3440),
    onSurface = Color(0xFFECEFF4),
    surfaceContainerLowest = Color(0xFF242933),
    surfaceContainerLow = Color(0xFF343B48),
    surfaceContainer = Color(0xFF3B4252),
    surfaceContainerHigh = Color(0xFF434C5E),
)

private val IpoShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
)

@Composable
private fun interTypography(): Typography {
    val inter = FontFamily(
        Font(Res.font.inter_regular, weight = FontWeight.Normal),
        Font(Res.font.inter_medium, weight = FontWeight.Medium),
        Font(Res.font.inter_semibold, weight = FontWeight.SemiBold),
        Font(Res.font.inter_bold, weight = FontWeight.Bold),
    )
    val base = Typography()
    return Typography(
        displayLarge = base.displayLarge.copy(fontFamily = inter, fontWeight = FontWeight.Bold),
        displayMedium = base.displayMedium.copy(fontFamily = inter, fontWeight = FontWeight.Bold),
        displaySmall = base.displaySmall.copy(fontFamily = inter, fontWeight = FontWeight.Bold, letterSpacing = (-0.5).sp),
        headlineLarge = base.headlineLarge.copy(fontFamily = inter, fontWeight = FontWeight.Bold),
        headlineMedium = base.headlineMedium.copy(fontFamily = inter, fontWeight = FontWeight.Bold),
        headlineSmall = base.headlineSmall.copy(fontFamily = inter, fontWeight = FontWeight.Bold, fontSize = 22.sp, lineHeight = 28.sp),
        titleLarge = base.titleLarge.copy(fontFamily = inter, fontWeight = FontWeight.SemiBold, fontSize = 20.sp, lineHeight = 26.sp),
        titleMedium = base.titleMedium.copy(fontFamily = inter, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 22.sp),
        titleSmall = base.titleSmall.copy(fontFamily = inter, fontWeight = FontWeight.SemiBold),
        bodyLarge = base.bodyLarge.copy(fontFamily = inter),
        bodyMedium = base.bodyMedium.copy(fontFamily = inter, fontSize = 14.sp, lineHeight = 20.sp),
        bodySmall = base.bodySmall.copy(fontFamily = inter, fontSize = 12.sp, lineHeight = 16.sp),
        labelLarge = base.labelLarge.copy(fontFamily = inter, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp),
        labelMedium = base.labelMedium.copy(fontFamily = inter, fontWeight = FontWeight.Medium),
        labelSmall = base.labelSmall.copy(fontFamily = inter, fontWeight = FontWeight.Medium),
    )
}

data class ThemePreviewColors(
    val background: Color,
    val surface: Color,
    val accent: Color,
    val onAccent: Color,
)

fun previewThemeColors(palette: ThemePalette, darkTheme: Boolean): ThemePreviewColors {
    val scheme = when (palette) {
        ThemePalette.MATERIAL_YOU -> return if (darkTheme) {
            ThemePreviewColors(Color(0xFF141218), Color(0xFF211F26), Color(0xFFB3C5FF), Color(0xFF1B2B5C))
        } else {
            ThemePreviewColors(Color(0xFFFDF8FF), Color(0xFFF3EDF7), Color(0xFF6750A4), Color(0xFFFFFFFF))
        }
        ThemePalette.AMOLED -> if (darkTheme) AmoledDarkScheme else AmoledLightScheme
        ThemePalette.FINANCE_INDIGO -> if (darkTheme) IndigoDarkScheme else IndigoLightScheme
        ThemePalette.EMERALD -> if (darkTheme) EmeraldDarkScheme else EmeraldLightScheme
        ThemePalette.OCEAN -> if (darkTheme) OceanDarkScheme else OceanLightScheme
        ThemePalette.AMBER_GOLD -> if (darkTheme) AmberDarkScheme else AmberLightScheme
        ThemePalette.ROSE_QUARTZ -> if (darkTheme) RoseDarkScheme else RoseLightScheme
        ThemePalette.NORD_SLATE -> if (darkTheme) NordDarkScheme else NordLightScheme
    }
    return ThemePreviewColors(
        background = scheme.background,
        surface = scheme.surfaceContainerHigh,
        accent = scheme.primary,
        onAccent = scheme.onPrimary,
    )
}

@Composable
fun IpoGmpTheme(
    themeConfig: ThemeConfig,
    content: @Composable () -> Unit,
) {
    val darkTheme = when (themeConfig.mode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val colorScheme: ColorScheme = when (themeConfig.palette) {
        ThemePalette.MATERIAL_YOU -> platformDynamicColorScheme(darkTheme)
            ?: if (darkTheme) IndigoDarkScheme else IndigoLightScheme
        ThemePalette.AMOLED -> if (darkTheme) AmoledDarkScheme else AmoledLightScheme
        ThemePalette.FINANCE_INDIGO -> if (darkTheme) IndigoDarkScheme else IndigoLightScheme
        ThemePalette.EMERALD -> if (darkTheme) EmeraldDarkScheme else EmeraldLightScheme
        ThemePalette.OCEAN -> if (darkTheme) OceanDarkScheme else OceanLightScheme
        ThemePalette.AMBER_GOLD -> if (darkTheme) AmberDarkScheme else AmberLightScheme
        ThemePalette.ROSE_QUARTZ -> if (darkTheme) RoseDarkScheme else RoseLightScheme
        ThemePalette.NORD_SLATE -> if (darkTheme) NordDarkScheme else NordLightScheme
    }

    val semanticColors = if (darkTheme) DarkSemanticColors else LightSemanticColors
    val baseDensity = LocalDensity.current
    val scaledDensity = Density(
        density = baseDensity.density,
        fontScale = baseDensity.fontScale * themeConfig.fontScale.factor,
    )
    PlatformSystemBarsEffect(darkTheme = darkTheme)

    CompositionLocalProvider(
        LocalIpoColors provides semanticColors,
        LocalDensity provides scaledDensity,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            shapes = IpoShapes,
            typography = interTypography(),
            content = content,
        )
    }
}
