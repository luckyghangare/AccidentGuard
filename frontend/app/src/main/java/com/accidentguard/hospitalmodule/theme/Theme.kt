package com.accidentguard.hospitalmodule.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val HealthcareColorScheme = lightColorScheme(
    primary = MedicalBlue,
    onPrimary = White,
    primaryContainer = MedicalBlueLight,
    onPrimaryContainer = DeepNavy,
    secondary = TealAccent,
    onSecondary = White,
    secondaryContainer = TealLight,
    onSecondaryContainer = DeepNavy,
    tertiary = DeepNavy,
    onTertiary = White,
    background = HealthcareBackground,
    onBackground = TextPrimary,
    surface = White,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceMuted,
    onSurfaceVariant = TextSecondary,
    error = EmergencyRed,
    onError = White,
    outline = CardBorder
)

@Composable
fun HospitalModuleTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = HealthcareColorScheme,
        typography = HospitalTypography,
        content = content
    )
}
