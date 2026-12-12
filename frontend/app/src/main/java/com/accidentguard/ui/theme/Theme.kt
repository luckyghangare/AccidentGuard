package com.accidentguard.ui.theme

import android.app.Activity
import android.content.Context
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.accidentguard.data.local.TokenManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Shared reactive controller for User Module theme mode (0 = System, 1 = Light, 2 = Dark),
 * backed by TokenManager persistence so switching theme updates the UI immediately.
 */
object ThemePreferenceManager {
    private val _themeMode = MutableStateFlow(1) // Default Light unless explicitly switched or loaded
    val themeMode: StateFlow<Int> = _themeMode.asStateFlow()

    fun syncFromStorage(context: Context) {
        _themeMode.value = TokenManager(context.applicationContext).getThemeMode()
    }

    fun setThemeMode(context: Context, mode: Int) {
        TokenManager(context.applicationContext).setThemeMode(mode)
        _themeMode.value = mode
    }
}

data class UserExtendedColors(
    val isDark: Boolean,
    val background: Color,
    val cardSurface: Color,
    val cardElevated: Color,
    val cardBorder: Color,
    val divider: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val iconSoftBg: Color,
    val tealSoftBg: Color,
    val safeSoftBg: Color,
    val warningSoftBg: Color,
    val dangerSoftBg: Color
)

private val LightExtendedColors = UserExtendedColors(
    isDark = false,
    background = UserCanvasLight,
    cardSurface = UserSurfaceWhite,
    cardElevated = Color(0xFFF8FAFD),
    cardBorder = UserLightBorder,
    divider = UserLightDivider,
    textPrimary = UserLightTextPrimary,
    textSecondary = UserLightTextSecondary,
    textMuted = UserLightTextMuted,
    iconSoftBg = UserElectricBlueSoft,
    tealSoftBg = UserTealSoft,
    safeSoftBg = UserSafeGreenSoft,
    warningSoftBg = UserWarningOrangeSoft,
    dangerSoftBg = UserDangerRedSoft
)

private val DarkExtendedColors = UserExtendedColors(
    isDark = true,
    background = UserDarkBackground,
    cardSurface = UserDarkSurface,
    cardElevated = UserDarkElevated,
    cardBorder = UserDarkBorder,
    divider = Color(0xFF213757),
    textPrimary = UserDarkTextPrimary,
    textSecondary = UserDarkTextSecondary,
    textMuted = Color(0xFF64748B),
    iconSoftBg = Color(0xFF1E3A63),
    tealSoftBg = Color(0xFF0F383A),
    safeSoftBg = Color(0xFF10372A),
    warningSoftBg = Color(0xFF3A2A14),
    dangerSoftBg = Color(0xFF3E1920)
)

val LocalUserColors = staticCompositionLocalOf { LightExtendedColors }

private val LightColorScheme = lightColorScheme(
    primary = UserElectricBlue,
    onPrimary = Color.White,
    primaryContainer = UserElectricBlueSoft,
    onPrimaryContainer = UserDeepNavy,
    secondary = UserTeal,
    onSecondary = Color.White,
    secondaryContainer = UserTealSoft,
    onSecondaryContainer = UserDeepNavy,
    tertiary = UserDeepNavy,
    onTertiary = Color.White,
    background = UserCanvasLight,
    onBackground = UserLightTextPrimary,
    surface = UserSurfaceWhite,
    onSurface = UserLightTextPrimary,
    surfaceVariant = Color(0xFFEDF2FA),
    onSurfaceVariant = UserLightTextSecondary,
    outline = UserLightBorder,
    error = UserDangerRed,
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = UserElectricBlue,
    onPrimary = Color.White,
    primaryContainer = UserDarkElevated,
    onPrimaryContainer = UserDarkTextPrimary,
    secondary = UserTeal,
    onSecondary = UserDeepNavy,
    secondaryContainer = Color(0xFF0F383A),
    onSecondaryContainer = UserTealSoft,
    tertiary = Color(0xFF60A5FA),
    onTertiary = UserDeepNavy,
    background = UserDarkBackground,
    onBackground = UserDarkTextPrimary,
    surface = UserDarkSurface,
    onSurface = UserDarkTextPrimary,
    surfaceVariant = UserDarkElevated,
    onSurfaceVariant = UserDarkTextSecondary,
    outline = UserDarkBorder,
    error = UserDangerRed,
    onError = Color.White
)

@Composable
fun AccidentGuardTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                window.statusBarColor = (if (darkTheme) UserDarkBackground else UserDeepNavy).toArgb()
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
            }
        }
    }

    CompositionLocalProvider(LocalUserColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}

@Composable
fun shouldUseDarkTheme(themeMode: Int): Boolean {
    return when (themeMode) {
        2 -> true
        1 -> false
        else -> isSystemInDarkTheme()
    }
}
