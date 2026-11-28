package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val PramukaColorScheme = lightColorScheme(
    primary = ScoutGreenAccent,
    onPrimary = ScoutWhiteText,
    primaryContainer = ScoutDarkBrownSurface,
    onPrimaryContainer = ScoutWhiteText,
    secondary = ScoutYellowAccent,
    onSecondary = ScoutDarkBrownSurface,
    secondaryContainer = ScoutDarkBrownSurface,
    onSecondaryContainer = ScoutYellowAccent,
    tertiary = ScoutYellowAccent,
    onTertiary = ScoutDarkBrownSurface,
    background = ScoutLightBrownBg,
    onBackground = ScoutDarkBrownSurface,
    surface = ScoutDarkBrownSurface,
    onSurface = ScoutWhiteText,
    surfaceVariant = ScoutDarkBrownSurface,
    onSurfaceVariant = ScoutSoftWhiteText,
    outline = ScoutDarkBrownBorder,
    outlineVariant = ScoutDarkBrownBorder,
    error = ScoutErrorRed,
    onError = ScoutDarkBrownSurface,
    errorContainer = ScoutErrorContainer,
    onErrorContainer = ScoutWhiteText
)

private val PramukaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp)
)

@Composable
fun PramukaGarudaTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = PramukaColorScheme,
        typography = AppTypography,
        shapes = PramukaShapes,
        content = content
    )
}
