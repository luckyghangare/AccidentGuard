package com.accidentguard.ui.settings

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import androidx.navigation.NavController
import com.accidentguard.data.local.TokenManager
import com.accidentguard.ui.components.UserBottomNavigation
import com.accidentguard.ui.components.UserTopBar
import com.accidentguard.ui.navigation.Screen
import com.accidentguard.ui.security.BiometricHelper
import com.accidentguard.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SecuritySettingsScreen(
    navController: NavController,
    tokenManager: TokenManager
) {
    val colors = LocalUserColors.current
    val context = LocalContext.current
    val biometricHelper = remember { BiometricHelper(context) }

    var is2FAEnabled by remember { mutableStateOf(tokenManager.is2FAEnabled()) }
    var isBiometricEnabled by remember { mutableStateOf(tokenManager.isBiometricEnabled()) }

    val lastLogin = remember {
        val timestamp = tokenManager.getLastLoginTime()
        if (timestamp == 0L) "Active Session"
        else SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(Date(timestamp))
    }

    Scaffold(
        topBar = {
            UserTopBar(
                title = "Security & Privacy",
                subtitle = "Authentication & device lock",
                onBackClick = {
                    if (!navController.popBackStack()) {
                        navController.navigate(Screen.Dashboard.route)
                    }
                }
            )
        },
        bottomBar = { UserBottomNavigation(navController = navController) },
        containerColor = colors.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = colors.cardSurface),
                border = BorderStroke(1.dp, colors.cardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = UserSafeGreen)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Account Security: ", fontSize = 15.sp, color = colors.textPrimary)
                        Text(
                            if (is2FAEnabled && isBiometricEnabled) "Strong" else "Moderate",
                            fontWeight = FontWeight.Bold,
                            color = if (is2FAEnabled && isBiometricEnabled) UserSafeGreen else UserWarningOrange
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Last Login: $lastLogin", fontSize = 12.sp, color = colors.textSecondary)
                }
            }

            SettingsSectionHeader("AUTHENTICATION METHODS")
            SettingsCard {
                SecurityToggleRow(
                    icon = Icons.Rounded.PhonelinkLock,
                    title = "Two-Factor Authentication",
                    subtitle = "Verify your identity with an OTP code",
                    iconTint = UserElectricBlue,
                    checked = is2FAEnabled
                ) { enabled ->
                    is2FAEnabled = enabled
                    tokenManager.set2FAEnabled(enabled)
                    Toast.makeText(context, "2FA ${if (enabled) "Enabled" else "Disabled"}", Toast.LENGTH_SHORT).show()
                }

                HorizontalDivider(color = colors.divider, modifier = Modifier.padding(start = 66.dp))

                SecurityToggleRow(
                    icon = Icons.Rounded.Fingerprint,
                    title = "Fingerprint / Biometric Lock",
                    subtitle = "Use device biometrics for faster access",
                    iconTint = UserTeal,
                    checked = isBiometricEnabled,
                    enabled = biometricHelper.isBiometricAvailable()
                ) { enabled ->
                    if (enabled) {
                        biometricHelper.showBiometricPrompt(
                            activity = context as FragmentActivity,
                            title = "Confirm Biometric",
                            subtitle = "Verify your biometric to enable lock",
                            onSuccess = {
                                isBiometricEnabled = true
                                tokenManager.setBiometricEnabled(true)
                                Toast.makeText(context, "Biometric lock enabled", Toast.LENGTH_SHORT).show()
                            },
                            onError = { _, err -> Toast.makeText(context, err.toString(), Toast.LENGTH_SHORT).show() },
                            onFailed = { }
                        )
                    } else {
                        isBiometricEnabled = false
                        tokenManager.setBiometricEnabled(false)
                    }
                }
            }

            SettingsSectionHeader("ACCOUNT PROTECTION")
            SettingsCard {
                SettingsRow(
                    icon = Icons.Rounded.Password,
                    title = "Password & Account",
                    subtitle = "Protected by JWT authentication",
                    iconTint = UserElectricBlue
                ) {
                    Toast.makeText(context, "Account authenticated via JWT session", Toast.LENGTH_SHORT).show()
                }
                HorizontalDivider(color = colors.divider, modifier = Modifier.padding(start = 66.dp))
                SettingsRow(
                    icon = Icons.Rounded.Devices,
                    title = "Trusted Session",
                    subtitle = "Current device active",
                    iconTint = colors.textSecondary
                ) {
                    Toast.makeText(context, "Current device session is active", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}

@Composable
private fun SecurityToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    iconTint: Color,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit
) {
    val colors = LocalUserColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(iconTint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = if (enabled) iconTint else colors.textMuted, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = if (enabled) colors.textPrimary else colors.textMuted)
                Text(subtitle, fontSize = 12.sp, color = colors.textSecondary)
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
            colors = SwitchDefaults.colors(checkedTrackColor = UserElectricBlue)
        )
    }
}
