package com.luna.womenshealth.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = LunaPrimary,
    onPrimary = LunaOnPrimary,
    primaryContainer = LunaPrimaryContainer,
    onPrimaryContainer = LunaOnPrimaryContainer,

    secondary = LunaSecondary,
    onSecondary = LunaOnSecondary,
    secondaryContainer = LunaSecondaryContainer,
    onSecondaryContainer = LunaOnSecondaryContainer,

    tertiary = LunaTertiary,
    onTertiary = LunaOnTertiary,

    background = LunaBackground,
    onBackground = LunaOnBackground,

    surface = LunaSurface,
    onSurface = LunaOnSurface,
    surfaceVariant = LunaSurfaceVariant,
    onSurfaceVariant = LunaOnSurfaceVariant,

    outline = LunaOutline,
    outlineVariant = LunaOutlineVariant
)

private val DarkColorScheme = darkColorScheme(
    primary = LunaDarkPrimary,
    onPrimary = LunaDarkOnPrimary,
    primaryContainer = LunaDarkPrimaryContainer,
    onPrimaryContainer = LunaDarkOnPrimaryContainer,

    secondary = LunaDarkSecondary,
    onSecondary = LunaDarkOnSecondary,
    secondaryContainer = LunaDarkSecondaryContainer,
    onSecondaryContainer = LunaDarkOnSecondaryContainer,

    tertiary = LunaDarkTertiary,

    background = LunaDarkBackground,
    onBackground = LunaDarkOnBackground,

    surface = LunaDarkSurface,
    onSurface = LunaDarkOnSurface,
    surfaceVariant = LunaDarkSurfaceVariant,
    onSurfaceVariant = LunaDarkOnSurfaceVariant,

    outline = LunaDarkOutline,
    outlineVariant = LunaDarkOutlineVariant
)

@Composable
fun LunaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        DarkColorScheme
    } else {
        LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}