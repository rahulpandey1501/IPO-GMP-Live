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

fun previewSwatchColor(palette: ThemePalette, darkTheme: Boolean): Color = when (palette) {
    ThemePalette.MATERIAL_YOU -> if (darkTheme) Color(0xFFB3C5FF) else Color(0xFF6750A4)
    ThemePalette.FINANCE_INDIGO -> if (darkTheme) IndigoDarkScheme.primary else IndigoLightScheme.primary
    ThemePalette.EMERALD -> if (darkTheme) EmeraldDarkScheme.primary else EmeraldLightScheme.primary
    ThemePalette.OCEAN -> if (darkTheme) OceanDarkScheme.primary else OceanLightScheme.primary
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
        ThemePalette.FINANCE_INDIGO -> if (darkTheme) IndigoDarkScheme else IndigoLightScheme
        ThemePalette.EMERALD -> if (darkTheme) EmeraldDarkScheme else EmeraldLightScheme
        ThemePalette.OCEAN -> if (darkTheme) OceanDarkScheme else OceanLightScheme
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
