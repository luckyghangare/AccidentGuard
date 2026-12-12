package com.accidentguard.ui.theme

import androidx.compose.ui.graphics.Color

// =========================================================================
// AccidentGuard Premium Automotive + Healthcare Emergency Color System
// =========================================================================

// Primary Automotive & Healthcare Palette
val UserDeepNavy = Color(0xFF142B4F)
val UserDarkBlue = Color(0xFF1C3E73)
val UserElectricBlue = Color(0xFF2878F0)
val UserElectricBlueSoft = Color(0xFFEAF2FF)
val UserTeal = Color(0xFF00BFA6)
val UserTealSoft = Color(0xFFE0F9F5)
val UserCanvasLight = Color(0xFFF3F6FB)
val UserSurfaceWhite = Color(0xFFFFFFFF)

// Dark Mode Surfaces & Typography
val UserDarkBackground = Color(0xFF0B1424)
val UserDarkSurface = Color(0xFF132238)
val UserDarkElevated = Color(0xFF1A2E4B)
val UserDarkBorder = Color(0xFF273F63)
val UserDarkTextPrimary = Color(0xFFF8FAFC)
val UserDarkTextSecondary = Color(0xFF94A3B8)

// Light Mode Typography & Borders
val UserLightTextPrimary = Color(0xFF101D32)
val UserLightTextSecondary = Color(0xFF5A6B82)
val UserLightTextMuted = Color(0xFF8C9BB0)
val UserLightBorder = Color(0xFFE2E8F0)
val UserLightDivider = Color(0xFFEEF2F7)

// Semantic Status Colors
val UserSafeGreen = Color(0xFF16A36A)
val UserSafeGreenSoft = Color(0xFFE6F7EF)
val UserWarningOrange = Color(0xFFF5A623)
val UserWarningOrangeSoft = Color(0xFFFFF5E0)
val UserDangerRed = Color(0xFFEF4444)
val UserDangerRedSoft = Color(0xFFFEE8E8)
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
val BrandPurpleBorder = Color(0xFFD2E3FC)
val BrandPurpleGradientStart = UserElectricBlue
val BrandPurpleGradientEnd = UserDarkBlue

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
