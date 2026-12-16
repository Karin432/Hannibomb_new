package dev.hannibomb.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import dev.hannibomb.app.data.DarkThemeMode
import dev.hannibomb.app.data.ThemePrefs

@Composable
fun HannibombTheme(
    prefs: ThemePrefs? = null,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val currentPrefs = prefs ?: ThemePrefs()
    val isDark =
        when (currentPrefs.darkThemeMode) {
            DarkThemeMode.FOLLOW_SYSTEM -> darkTheme
            DarkThemeMode.LIGHT -> false
            DarkThemeMode.DARK -> true
        }

    // Fixed brand palette: no Android Monet/device wallpaper color override.
    val baseScheme: ColorScheme = remember(isDark) {
        if (isDark) defaultDarkColorScheme else defaultLightColorScheme
    }

    val colorScheme = remember(baseScheme, isDark, currentPrefs.isAmoled) {
        if (isDark && currentPrefs.isAmoled) {
            baseScheme.copy(
                background = Color.Black,
                surface = Color.Black,
                surfaceContainerLowest = Color.Black,
                surfaceContainerLow = Color(0xFF090611),
                surfaceContainer = Color(0xFF110C1A),
                surfaceContainerHigh = Color(0xFF191225),
                surfaceContainerHighest = Color(0xFF241B33),
                surfaceDim = Color.Black,
            )
        } else {
            baseScheme
        }
    }

    val semanticColors = if (isDark) DarkSemanticColors else LightSemanticColors
    val view = LocalView.current
    if (!view.isInEditMode) {
        androidx.compose.runtime.SideEffect {
            val window = (view.context as? android.app.Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !isDark
                isAppearanceLightNavigationBars = !isDark
            }
        }
    }

    CompositionLocalProvider(LocalHannibombSemanticColors provides semanticColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = HannibombTypography,
            shapes = Shapes,
            content = content,
        )
    }
}

private val defaultLightColorScheme = lightColorScheme(
    primary = HannibombPrimaryLight,
    onPrimary = HannibombOnPrimaryLight,
    primaryContainer = HannibombPrimaryContainerLight,
    onPrimaryContainer = HannibombOnPrimaryContainerLight,
    secondary = HannibombSecondaryLight,
    onSecondary = HannibombOnSecondaryLight,
    secondaryContainer = HannibombSecondaryContainerLight,
    onSecondaryContainer = HannibombOnSecondaryContainerLight,
    tertiary = HannibombTertiaryLight,
    onTertiary = HannibombOnTertiaryLight,
    tertiaryContainer = HannibombTertiaryContainerLight,
    onTertiaryContainer = HannibombOnTertiaryContainerLight,
    background = HannibombBackgroundLight,
    onBackground = HannibombOnBackgroundLight,
    surface = HannibombSurfaceLight,
    onSurface = HannibombOnSurfaceLight,
    surfaceVariant = HannibombSurfaceVariantLight,
    onSurfaceVariant = HannibombOnSurfaceVariantLight,
    surfaceTint = HannibombPrimaryLight,
    outline = Color(0xFF797580),
    outlineVariant = Color(0xFFCAC4D0),
    scrim = Color(0xFF000000),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF7F2FA),
    surfaceContainer = Color(0xFFF2ECF5),
    surfaceContainerHigh = Color(0xFFECE6F0),
    surfaceContainerHighest = Color(0xFFE6E0EA),
    surfaceBright = Color(0xFFFFFBFE),
    surfaceDim = Color(0xFFDED8E2),
    inverseSurface = Color(0xFF322F35),
    inverseOnSurface = Color(0xFFF5EFF7),
    inversePrimary = Color(0xFFD0BCFF),
    error = Color(0xFFB3261E),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF410E0B),
)

private val defaultDarkColorScheme = darkColorScheme(
    primary = HannibombPrimaryDark,
    onPrimary = HannibombOnPrimaryDark,
    primaryContainer = HannibombPrimaryContainerDark,
    onPrimaryContainer = HannibombOnPrimaryContainerDark,
    secondary = HannibombSecondaryDark,
    onSecondary = HannibombOnSecondaryDark,
    secondaryContainer = HannibombSecondaryContainerDark,
    onSecondaryContainer = HannibombOnSecondaryContainerDark,
    tertiary = HannibombTertiaryDark,
    onTertiary = HannibombOnTertiaryDark,
    tertiaryContainer = HannibombTertiaryContainerDark,
    onTertiaryContainer = HannibombOnTertiaryContainerDark,
    background = HannibombBackgroundDark,
    onBackground = HannibombOnBackgroundDark,
    surface = HannibombSurfaceDark,
    onSurface = HannibombOnSurfaceDark,
    surfaceVariant = HannibombSurfaceVariantDark,
    onSurfaceVariant = HannibombOnSurfaceVariantDark,
    surfaceTint = HannibombPrimaryDark,
    outline = Color(0xFF948FA0),
    outlineVariant = Color(0xFF494454),
    scrim = Color(0xFF000000),
    surfaceContainerLowest = Color(0xFF0F0D13),
    surfaceContainerLow = Color(0xFF1C1822),
    surfaceContainer = Color(0xFF211D27),
    surfaceContainerHigh = Color(0xFF2B2632),
    surfaceContainerHighest = Color(0xFF36313D),
    surfaceBright = Color(0xFF3A3441),
    surfaceDim = Color(0xFF141218),
    inverseSurface = Color(0xFFE6E0E9),
    inverseOnSurface = Color(0xFF322F35),
    inversePrimary = Color(0xFF6750A4),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410),
    errorContainer = Color(0xFF8C1D18),
    onErrorContainer = Color(0xFFF9DEDC),
)

object HannibombTheme {
    val semantic: HannibombSemanticColors
        @Composable
        @ReadOnlyComposable
        get() = LocalHannibombSemanticColors.current
}
