package com.example.vynil.core.designsystem.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// ==========================================
// DARK COLOR SCHEME
// ==========================================

private val VynilDarkColorScheme = darkColorScheme(

    primary = VynilPurple,
    onPrimary = DarkBackground,
    primaryContainer = VynilPurpleDark,
    onPrimaryContainer = Color.White,

    secondary = VynilPurpleLight,
    onSecondary = DarkBackground,
    secondaryContainer = DarkSurfaceElevated,
    onSecondaryContainer = DarkPrimaryText,

    tertiary = VynilInfo,
    onTertiary = DarkBackground,

    background = DarkBackground,
    onBackground = DarkPrimaryText,

    surface = DarkSurface,
    onSurface = DarkPrimaryText,

    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkSecondaryText,

    error = VynilErrorDarkTheme,
    onError = DarkBackground,

    outline = DarkBorder,
    outlineVariant = DarkDivider,

    surfaceTint = VynilPurple
)

// ==========================================
// LIGHT COLOR SCHEME
// ==========================================

private val VynilLightColorScheme = lightColorScheme(

    primary = VynilPurpleDark,
    onPrimary = Color.White,
    primaryContainer = VynilPurpleLight,
    onPrimaryContainer = Color(0xFF24134D),

    secondary = VynilPurple,
    onSecondary = LightPrimaryText,
    secondaryContainer = LightSurfaceVariant,
    onSecondaryContainer = LightPrimaryText,

    tertiary = VynilInfo,
    onTertiary = Color(0xFF0D2238),

    background = LightBackground,
    onBackground = LightPrimaryText,

    surface = LightSurface,
    onSurface = LightPrimaryText,

    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightSecondaryText,

    error = VynilError,
    onError = Color.White,

    outline = LightBorder,
    outlineVariant = LightDivider,

    surfaceTint = VynilPurpleDark
)

// ==========================================
// VYNIL THEME
// ==========================================

@Composable
fun VynilTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {

    val colorScheme = if (darkTheme) {
        VynilDarkColorScheme
    } else {
        VynilLightColorScheme
    }

    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {

            val window = (view.context as Activity).window

            WindowCompat.getInsetsController(
                window,
                view
            ).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = VynilTypography,
        content = content
    )
}
