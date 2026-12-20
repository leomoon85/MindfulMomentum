package com.mindfulmomentum.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class CalmColors(
    val canvas: Color,
    val surface: Color,
    val surfaceMuted: Color,
    val border: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val sage: Color,
    val sageSoft: Color,
    val onSage: Color,
    val star: Color,
    val starSoft: Color,
    val slate: Color,
    val slateSoft: Color,
    val clay: Color,
    val claySoft: Color,
    val isDark: Boolean
)

val LocalCalmColors = staticCompositionLocalOf {
    CalmColors(
        canvas = LightBgCanvas,
        surface = LightBgSurface,
        surfaceMuted = LightBgSurfaceMuted,
        border = LightBorderSubtle,
        textPrimary = LightTextPrimary,
        textSecondary = LightTextSecondary,
        textTertiary = LightTextTertiary,
        sage = LightBrandSage,
        sageSoft = LightBrandSageSoft,
        onSage = Color.White,
        star = LightAccentStar,
        starSoft = LightAccentStarSoft,
        slate = LightInfoSlate,
        slateSoft = LightInfoSlateSoft,
        clay = LightRestClay,
        claySoft = LightRestClaySoft,
        isDark = false
    )
}

private val LightCalmColors = CalmColors(
    canvas = LightBgCanvas,
    surface = LightBgSurface,
    surfaceMuted = LightBgSurfaceMuted,
    border = LightBorderSubtle,
    textPrimary = LightTextPrimary,
    textSecondary = LightTextSecondary,
    textTertiary = LightTextTertiary,
    sage = LightBrandSage,
    sageSoft = LightBrandSageSoft,
    onSage = Color.White,
    star = LightAccentStar,
    starSoft = LightAccentStarSoft,
    slate = LightInfoSlate,
    slateSoft = LightInfoSlateSoft,
    clay = LightRestClay,
    claySoft = LightRestClaySoft,
    isDark = false
)

private val DarkCalmColors = CalmColors(
    canvas = DarkBgCanvas,
    surface = DarkBgSurface,
    surfaceMuted = DarkBgSurfaceMuted,
    border = DarkBorderSubtle,
    textPrimary = DarkTextPrimary,
    textSecondary = DarkTextSecondary,
    textTertiary = DarkTextTertiary,
    sage = DarkBrandSage,
    sageSoft = DarkBrandSageSoft,
    onSage = DarkOnBrandSage,
    star = DarkAccentStar,
    starSoft = DarkAccentStarSoft,
    slate = DarkInfoSlate,
    slateSoft = DarkInfoSlateSoft,
    clay = DarkRestClay,
    claySoft = DarkRestClaySoft,
    isDark = true
)

private val LightMaterialColors = lightColorScheme(
    primary = LightBrandSage,
    onPrimary = Color.White,
    primaryContainer = LightBrandSageSoft,
    onPrimaryContainer = LightTextPrimary,
    secondary = LightInfoSlate,
    onSecondary = Color.White,
    background = LightBgCanvas,
    onBackground = LightTextPrimary,
    surface = LightBgSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightBgSurfaceMuted,
    onSurfaceVariant = LightTextSecondary,
    outline = LightBorderSubtle
)

private val DarkMaterialColors = darkColorScheme(
    primary = DarkBrandSage,
    onPrimary = DarkOnBrandSage,
    primaryContainer = DarkBrandSageSoft,
    onPrimaryContainer = DarkTextPrimary,
    secondary = DarkInfoSlate,
    onSecondary = DarkBgCanvas,
    background = DarkBgCanvas,
    onBackground = DarkTextPrimary,
    surface = DarkBgSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkBgSurfaceMuted,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkBorderSubtle
)

object MindfulTheme {
    val colors: CalmColors
        @Composable get() = LocalCalmColors.current
}

@Composable
fun MindfulMomentumTheme(
    windDownDark: Boolean = false,
    content: @Composable () -> Unit
) {
    val calm = if (windDownDark) DarkCalmColors else LightCalmColors
    val m3 = if (windDownDark) DarkMaterialColors else LightMaterialColors

    CompositionLocalProvider(LocalCalmColors provides calm) {
        MaterialTheme(
            colorScheme = m3,
            typography = MindfulTypography,
            content = content
        )
    }
}
