package com.accidentguard.hospitalmodule.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val HospitalColorScheme = lightColorScheme(
    primary = PrimaryPurple,
    onPrimary = White,
    primaryContainer = LightPurple,
    onPrimaryContainer = DarkPurple,
    secondary = DarkPurple,
    onSecondary = White,
    secondaryContainer = SoftLavender,
    onSecondaryContainer = DarkPurple,
    background = BackgroundColor,
    onBackground = TextPrimary,
    surface = White,
    onSurface = TextPrimary,
    surfaceVariant = LightPurple,
    onSurfaceVariant = TextSecondary,
    error = DangerRed,
    onError = White,
    outline = CardBorder
)

@Composable
fun HospitalModuleTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = HospitalColorScheme,
        typography = HospitalTypography,
        content = content
    )
}
