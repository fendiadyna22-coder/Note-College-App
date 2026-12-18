package com.notecollege.app.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

// ─── Color Palette ────────────────────────────────────────────────────────────

private val LightColors = lightColorScheme(
    primary          = Primary,
    onPrimary        = White,
    primaryContainer = PrimaryLight,
    secondary        = Secondary,
    tertiary         = Accent,
    error            = Danger,
    background       = SurfaceDim,
    surface          = Surface,
    onBackground     = OnSurface,
    onSurface        = OnSurface,
    surfaceVariant   = SurfaceDim,
    outline          = Divider,
)

private val DarkColors = darkColorScheme(
    primary          = PrimaryLight,
    onPrimary        = White,
    primaryContainer = PrimaryDark,
    secondary        = Secondary,
    tertiary         = Accent,
    error            = Danger,
    background       = SurfaceDimDark,
    surface          = SurfaceDark,
    onBackground     = OnSurfaceDark,
    onSurface        = OnSurfaceDark,
    surfaceVariant   = SurfaceDimDark,
    outline          = DividerDark,
)

// ─── Theme Composable ─────────────────────────────────────────────────────────

@Composable
fun NoteCollegeTheme(
    darkTheme:        Boolean = isSystemInDarkTheme(),
    dynamicColor:     Boolean = false,          // Material You off by default
    content:          @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context)
            else           dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColors
        else      -> LightColors
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography  = NoteTypography,
        content     = content,
    )
}
