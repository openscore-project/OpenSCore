package com.openscoreproject.openscore.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.glance.GlanceTheme
import androidx.glance.material3.ColorProviders

private val lightColorScheme = lightColorScheme(
    primary = primaryLight,
    onPrimary = onPrimaryLight,
    primaryContainer = primaryContainerLight,
    onPrimaryContainer = onPrimaryContainerLight,
    secondary = secondaryLight,
    onSecondary = onSecondaryLight,
    secondaryContainer = secondaryContainerLight,
    onSecondaryContainer = onSecondaryContainerLight,
    tertiary = tertiaryLight,
    onTertiary = onTertiaryLight,
    tertiaryContainer = tertiaryContainerLight,
    onTertiaryContainer = onTertiaryContainerLight,
    error = errorLight,
    onError = onErrorLight,
    errorContainer = errorContainerLight,
    onErrorContainer = onErrorContainerLight,
    background = backgroundLight,
    onBackground = onBackgroundLight,
    surface = surfaceLight,
    onSurface = onSurfaceLight,
    surfaceVariant = surfaceVariantLight,
    onSurfaceVariant = onSurfaceVariantLight,
    outline = outlineLight,
    outlineVariant = outlineVariantLight,
    scrim = scrimLight,
    inverseSurface = inverseSurfaceLight,
    inverseOnSurface = inverseOnSurfaceLight,
    inversePrimary = inversePrimaryLight,
    surfaceDim = surfaceDimLight,
    surfaceBright = surfaceBrightLight,
    surfaceContainerLowest = surfaceContainerLowestLight,
    surfaceContainerLow = surfaceContainerLowLight,
    surfaceContainer = surfaceContainerLight,
    surfaceContainerHigh = surfaceContainerHighLight,
    surfaceContainerHighest = surfaceContainerHighestLight,
)

private val darkColorScheme = darkColorScheme(
    primary = primaryDark,
    onPrimary = onPrimaryDark,
    primaryContainer = primaryContainerDark,
    onPrimaryContainer = onPrimaryContainerDark,
    secondary = secondaryDark,
    onSecondary = onSecondaryDark,
    secondaryContainer = secondaryContainerDark,
    onSecondaryContainer = onSecondaryContainerDark,
    tertiary = tertiaryDark,
    onTertiary = onTertiaryDark,
    tertiaryContainer = tertiaryContainerDark,
    onTertiaryContainer = onTertiaryContainerDark,
    error = errorDark,
    onError = onErrorDark,
    errorContainer = errorContainerDark,
    onErrorContainer = onErrorContainerDark,
    background = backgroundDark,
    onBackground = onBackgroundDark,
    surface = surfaceDark,
    onSurface = onSurfaceDark,
    surfaceVariant = surfaceVariantDark,
    onSurfaceVariant = onSurfaceVariantDark,
    outline = outlineDark,
    outlineVariant = outlineVariantDark,
    scrim = scrimDark,
    inverseSurface = inverseSurfaceDark,
    inverseOnSurface = inverseOnSurfaceDark,
    inversePrimary = inversePrimaryDark,
    surfaceDim = surfaceDimDark,
    surfaceBright = surfaceBrightDark,
    surfaceContainerLowest = surfaceContainerLowestDark,
    surfaceContainerLow = surfaceContainerLowDark,
    surfaceContainer = surfaceContainerDark,
    surfaceContainerHigh = surfaceContainerHighDark,
    surfaceContainerHighest = surfaceContainerHighestDark,
)

enum class ThemeType {
    // The names of the themes must not be changed, since they are used by Preferences for (de)serialization
    Light,
    Dark,
}

@Composable
fun ThemeType?.prefersDarkTheme(): Boolean = when (this) {
    null -> isSystemInDarkTheme()
    ThemeType.Light -> false
    ThemeType.Dark -> true
}

private val soundcoreDarkColorScheme = darkColorScheme(
    primary = soundcoreCyan,
    onPrimary = soundcoreBlack,
    primaryContainer = soundcoreSurfaceHigh,
    onPrimaryContainer = soundcoreTextPrimary,
    secondary = soundcoreCyan,
    onSecondary = soundcoreBlack,
    secondaryContainer = soundcoreSurfaceElevated,
    onSecondaryContainer = soundcoreTextPrimary,
    tertiary = soundcoreTextSecondary,
    onTertiary = soundcoreBlack,
    error = errorDark,
    onError = onErrorDark,
    background = soundcoreBlack,
    onBackground = soundcoreTextPrimary,
    surface = soundcoreBlack,
    onSurface = soundcoreTextPrimary,
    surfaceVariant = soundcoreSurface,
    onSurfaceVariant = soundcoreTextSecondary,
    surfaceContainerLowest = soundcoreBlack,
    surfaceContainerLow = soundcoreSurface,
    surfaceContainer = soundcoreSurface,
    surfaceContainerHigh = soundcoreSurfaceElevated,
    surfaceContainerHighest = soundcoreSurfaceHigh,
    outline = soundcoreOutline,
    outlineVariant = soundcoreSurfaceElevated,
    scrim = soundcoreBlack,
    inverseSurface = soundcoreTextPrimary,
    inverseOnSurface = soundcoreBlack,
    inversePrimary = soundcoreTeal,
)

private val soundcoreLightColorScheme = lightColorScheme(
    primary = soundcoreTeal,
    onPrimary = soundcoreWhite,
    primaryContainer = soundcoreLightSurfaceHigh,
    onPrimaryContainer = soundcoreLightText,
    secondary = soundcoreTeal,
    onSecondary = soundcoreWhite,
    secondaryContainer = soundcoreLightSurfaceHighest,
    onSecondaryContainer = soundcoreLightText,
    tertiary = soundcoreLightTextSecondary,
    onTertiary = soundcoreWhite,
    error = errorLight,
    onError = onErrorLight,
    background = soundcoreLightBackground,
    onBackground = soundcoreLightText,
    surface = soundcoreLightBackground,
    onSurface = soundcoreLightText,
    surfaceVariant = soundcoreLightSurface,
    onSurfaceVariant = soundcoreLightTextSecondary,
    surfaceContainerLowest = soundcoreWhite,
    surfaceContainerLow = soundcoreLightSurface,
    surfaceContainer = soundcoreLightSurface,
    surfaceContainerHigh = soundcoreLightSurfaceHigh,
    surfaceContainerHighest = soundcoreLightSurfaceHighest,
    outline = soundcoreLightOutline,
    outlineVariant = soundcoreLightOutlineVariant,
    scrim = soundcoreBlack,
    inverseSurface = soundcoreLightText,
    inverseOnSurface = soundcoreLightBackground,
    inversePrimary = soundcoreCyan,
)

@Composable
fun OpenSCQ30Theme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> soundcoreDarkColorScheme

        else -> soundcoreLightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content,
    )
}

@Composable
fun OpenSCQ30GlanceTheme(dynamicColor: Boolean = false, content: @Composable () -> Unit) {
    GlanceTheme(
        colors = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && dynamicColor) {
            GlanceTheme.colors
        } else {
            ColorProviders(light = soundcoreLightColorScheme, dark = soundcoreDarkColorScheme)
        },
    ) {
        content()
    }
}
