package com.accidentguard.ui.theme

import androidx.compose.ui.graphics.Color

// =========================================================================
// AccidentGuard Premium Automotive + Healthcare Emergency Color System
// =========================================================================

// Primary Royal Purple / Deep Violet Brand Palette
val UserDeepNavy = Color(0xFF4A1887)
val UserDarkBlue = Color(0xFF6C2DB9)
val UserElectricBlue = Color(0xFF5E17EB)
val UserElectricBlueSoft = Color(0xFFF4E8FF)
val UserTeal = Color(0xFF7B3FE4)
val UserTealSoft = Color(0xFFF4E8FF)
val UserCanvasLight = Color(0xFFF8F9FE)
val UserSurfaceWhite = Color(0xFFFFFFFF)

// Dark Mode Surfaces & Typography
val UserDarkBackground = Color(0xFF130B24)
val UserDarkSurface = Color(0xFF1D1338)
val UserDarkElevated = Color(0xFF281A4B)
val UserDarkBorder = Color(0xFF3D2A6B)
val UserDarkTextPrimary = Color(0xFFF8FAFC)
val UserDarkTextSecondary = Color(0xFFB4A9D6)

// Light Mode Typography & Borders
val UserLightTextPrimary = Color(0xFF1A1429)
val UserLightTextSecondary = Color(0xFF5D5475)
val UserLightTextMuted = Color(0xFF8E85A8)
val UserLightBorder = Color(0xFFE6E0F2)
val UserLightDivider = Color(0xFFEFEBF7)

// Semantic Status Colors
val UserSafeGreen = Color(0xFF16A34A)
val UserSafeGreenSoft = Color(0xFFDCFCE7)
val UserWarningOrange = Color(0xFFF59E0B)
val UserWarningOrangeSoft = Color(0xFFFEF3C7)
val UserDangerRed = Color(0xFFE53935)
val UserDangerRedSoft = Color(0xFFFEE2E2)
val UserCriticalRed = Color(0xFFB91C1C)
val UserCriticalRedDark = Color(0xFF7F1D1D)

// =========================================================================
// Unified App & Compatibility Aliases (Zero-breakage across existing flows)
// =========================================================================
val BrandPurple = UserElectricBlue
val BrandPurplePrimary = UserElectricBlue
val BrandPurpleDark = UserDarkBlue
val BrandPurpleLight = UserElectricBlueSoft
val BrandPurpleSurface = UserCanvasLight
val BrandPurpleBorder = Color(0xFFE0CCF8)
val BrandPurpleGradientStart = Color(0xFF6C2DB9)
val BrandPurpleGradientEnd = Color(0xFF5E17EB)

val EmergencyRed = UserDangerRed
val EmergencyRedDark = UserCriticalRed
val EmergencyRedLight = UserDangerRedSoft
val EmergencyRedGradientStart = UserDangerRed
val EmergencyRedGradientEnd = UserCriticalRedDark

val ActiveGreen = UserSafeGreen
val ActiveGreenLight = UserSafeGreenSoft
val ActiveGreenDark = Color(0xFF118052)

val WarningAmber = UserWarningOrange
val WarningAmberLight = UserWarningOrangeSoft

val CanvasBackground = UserCanvasLight
val SurfaceCard = UserSurfaceWhite
val TextPrimary = UserLightTextPrimary
val TextSecondary = UserLightTextSecondary
val TextMuted = UserLightTextMuted
val BorderGrey = UserLightBorder
val DividerGrey = UserLightDivider

val PrimaryBlue = UserElectricBlue
val PrimaryBlueVariant = UserDarkBlue
val PrimaryBlueDark = UserDeepNavy
val SecondaryTeal = UserTeal
val DarkNavyBlue = UserDeepNavy
val BackgroundLight = UserCanvasLight
val SafetyRed = UserDangerRed
val DangerRed = UserDangerRed
val DangerRedBg = UserDangerRedSoft
val ErrorRed = UserDangerRed
val SafeGreen = UserSafeGreen
val WarningOrange = UserWarningOrange
val SuccessGreen = UserSafeGreen
