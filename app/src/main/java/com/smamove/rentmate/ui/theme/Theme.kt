package com.smamove.rentmate.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

val RentMateLightColorScheme = lightColorScheme(
    primary = RentMateLightPrimary,
    onPrimary = RentMateLightOnPrimary,
    primaryContainer = RentMateLightPrimaryContainer,
    onPrimaryContainer = RentMateLightOnPrimaryContainer,
    secondary = RentMateLightSecondary,
    onSecondary = RentMateLightOnSecondary,
    secondaryContainer = RentMateLightSecondaryContainer,
    onSecondaryContainer = RentMateLightOnSecondaryContainer,
    background = RentMateLightBackground,
    onBackground = RentMateLightOnBackground,
    surface = RentMateLightSurface,
    onSurface = RentMateLightOnSurface,
    surfaceVariant = RentMateLightSurfaceVariant,
    onSurfaceVariant = RentMateLightOnSurfaceVariant,
    outline = RentMateLightOutline,
    outlineVariant = RentMateLightOutlineVariant,
    error = RentMateLightError,
    onError = RentMateLightOnError,
    errorContainer = RentMateLightErrorContainer,
    onErrorContainer = RentMateLightOnErrorContainer
)

val RentMateDarkColorScheme = darkColorScheme(
    primary = RentMateDarkPrimary,
    onPrimary = RentMateDarkOnPrimary,
    primaryContainer = RentMateDarkPrimaryContainer,
    onPrimaryContainer = RentMateDarkOnPrimaryContainer,
    secondary = RentMateDarkSecondary,
    onSecondary = RentMateDarkOnSecondary,
    secondaryContainer = RentMateDarkSecondaryContainer,
    onSecondaryContainer = RentMateDarkOnSecondaryContainer,
    background = RentMateDarkBackground,
    onBackground = RentMateDarkOnBackground,
    surface = RentMateDarkSurface,
    onSurface = RentMateDarkOnSurface,
    surfaceVariant = RentMateDarkSurfaceVariant,
    onSurfaceVariant = RentMateDarkOnSurfaceVariant,
    outline = RentMateDarkOutline,
    outlineVariant = RentMateDarkOutlineVariant,
    error = RentMateDarkError,
    onError = RentMateDarkOnError,
    errorContainer = RentMateDarkErrorContainer,
    onErrorContainer = RentMateDarkOnErrorContainer
)

@Composable
fun RentMateTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) RentMateDarkColorScheme else RentMateLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = Shapes,
        content = content
    )
}
