package com.accidentguard.ui.settings

import android.Manifest
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.Send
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
import androidx.navigation.NavController
import com.accidentguard.data.local.TokenManager
import com.accidentguard.ui.components.UserBottomNavigation
import com.accidentguard.ui.components.UserTopBar
import com.accidentguard.ui.navigation.Screen
import com.accidentguard.ui.notification.NotificationHelper
import com.accidentguard.ui.theme.*
import com.accidentguard.viewmodel.VehicleManagementViewModel

@Composable
fun SettingsScreen(
    navController: NavController,
    tokenManager: TokenManager,
    vehicleViewModel: VehicleManagementViewModel
) {
    val colors = LocalUserColors.current
    val context = LocalContext.current
    val notificationHelper = remember { NotificationHelper(context) }

    val userName = remember { tokenManager.getUserName().ifBlank { "Driver" } }
    val userEmail = remember { tokenManager.getUserEmail().ifBlank { "Not signed in" } }
    val currentThemeMode by ThemePreferenceManager.themeMode.collectAsState()
    var selectedLanguage by remember { mutableStateOf(tokenManager.getLanguage()) }

    var showServerDialog by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }
    var serverUrl by remember { mutableStateOf(tokenManager.getServerUrl()) }

    var pushEnabled by remember { mutableStateOf(true) }
    var crashAlerts by remember { mutableStateOf(true) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            notificationHelper.showNotification("Notifications Enabled", "Crash alerts and hospital updates are active.")
        }
    }

    Scaffold(
        topBar = {
            UserTopBar(
                title = "Settings",
                subtitle = "$userName · $userEmail",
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
            // ACCOUNT
            SettingsSectionHeader("ACCOUNT")
            SettingsCard {
                SettingsRow(
                    icon = Icons.Rounded.Person,
                    title = "Driver Profile",
                    subtitle = "$userName · Edit profile details",
                    iconTint = UserElectricBlue
                ) { navController.navigate(Screen.UserProfile.route) }
                HorizontalDivider(color = colors.divider, modifier = Modifier.padding(start = 66.dp))
                SettingsRow(
                    icon = Icons.Rounded.Security,
                    title = "Security & Password",
                    subtitle = "Biometric lock, 2FA & credentials",
                    iconTint = UserSafeGreen
                ) { navController.navigate(Screen.SecuritySettings.route) }
                HorizontalDivider(color = colors.divider, modifier = Modifier.padding(start = 66.dp))
                SettingsRow(
                    icon = Icons.Rounded.DirectionsCar,
                    title = "Registered Vehicles",
                    subtitle = "Manage vehicles & sensor pairing",
                    iconTint = UserTeal
                ) { navController.navigate(Screen.MyVehicles.route) }
            }

            // APP PREFERENCES
            SettingsSectionHeader("APP PREFERENCES")
            SettingsCard {
                // Dark Mode Live Toggle
                SettingsToggleRow(
                    icon = Icons.Rounded.DarkMode,
                    title = "Dark Mode",
                    subtitle = when (currentThemeMode) {
                        2 -> "Dark automotive theme enabled"
                        1 -> "Light healthcare theme enabled"
                        else -> "Following system appearance"
                    },
                    iconTint = UserElectricBlue,
                    checked = currentThemeMode == 2
                ) { enabled ->
                    ThemePreferenceManager.setThemeMode(context, if (enabled) 2 else 1)
                }

                HorizontalDivider(color = colors.divider, modifier = Modifier.padding(start = 66.dp))

                SettingsRow(
                    icon = Icons.Rounded.Language,
                    title = "Language",
                    subtitle = selectedLanguage,
                    iconTint = UserTeal
                ) { showLanguageDialog = true }

                HorizontalDivider(color = colors.divider, modifier = Modifier.padding(start = 66.dp))

                SettingsToggleRow(
                    icon = Icons.Rounded.NotificationsActive,
                    title = "Push Notifications",
                    subtitle = "Receive real-time safety updates",
                    iconTint = UserElectricBlue,
                    checked = pushEnabled
                ) { checked ->
                    pushEnabled = checked
                    if (checked && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                }
            }

            // SAFETY
            SettingsSectionHeader("SAFETY")
            SettingsCard {
                SettingsRow(
                    icon = Icons.Rounded.ContactPhone,
                    title = "Emergency Contacts",
                    subtitle = "Manage trusted SOS recipients",
                    iconTint = UserSafeGreen
                ) { navController.navigate(Screen.EmergencyContacts.route) }

                HorizontalDivider(color = colors.divider, modifier = Modifier.padding(start = 66.dp))

                SettingsRow(
                    icon = Icons.Rounded.GpsFixed,
                    title = "Location Permissions",
                    subtitle = "GPS tracking & nearby hospital map",
                    iconTint = UserTeal
                ) { navController.navigate(Screen.LiveLocation.route) }

                HorizontalDivider(color = colors.divider, modifier = Modifier.padding(start = 66.dp))

                SettingsRow(
                    icon = Icons.Rounded.Sensors,
                    title = "Sensor Information",
                    subtitle = "ESP32 ultrasonic & MPU6050 status",
                    iconTint = UserElectricBlue
                ) { navController.navigate(Screen.VehicleMonitoring.route) }

                HorizontalDivider(color = colors.divider, modifier = Modifier.padding(start = 66.dp))

                SettingsToggleRow(
                    icon = Icons.Rounded.WarningAmber,
                    title = "Critical Crash Alerts",
                    subtitle = "High-priority siren & hospital sync alerts",
                    iconTint = UserDangerRed,
                    checked = crashAlerts
                ) { crashAlerts = it }

                HorizontalDivider(color = colors.divider, modifier = Modifier.padding(start = 66.dp))

                SettingsRow(
                    icon = Icons.AutoMirrored.Rounded.Send,
                    title = "Test Alert Notification",
                    subtitle = "Preview device notification behavior",
                    iconTint = UserElectricBlue
                ) {
                    notificationHelper.showNotification(
                        "AccidentGuard Safety Check",
                        "Hello $userName! Safety notifications are working properly."
                    )
                }
            }

            // ABOUT
            SettingsSectionHeader("ABOUT")
            SettingsCard {
                SettingsRow(
                    icon = Icons.Rounded.Dns,
                    title = "Backend Server URL",
                    subtitle = tokenManager.getServerUrl(),
                    iconTint = colors.textSecondary
                ) {
                    serverUrl = tokenManager.getServerUrl()
                    showServerDialog = true
                }

                HorizontalDivider(color = colors.divider, modifier = Modifier.padding(start = 66.dp))

                SettingsRow(
                    icon = Icons.Rounded.PrivacyTip,
                    title = "Privacy Policy",
                    subtitle = "Data protection & location usage",
                    iconTint = colors.textSecondary
                ) {
                    Toast.makeText(
                        context,
                        "Location & sensor telemetry are only shared during active monitoring or emergency SOS.",
                        Toast.LENGTH_LONG
                    ).show()
                }

                HorizontalDivider(color = colors.divider, modifier = Modifier.padding(start = 66.dp))

                SettingsRow(
                    icon = Icons.Rounded.Info,
                    title = "About AccidentGuard",
                    subtitle = "App Version 2.0.0",
                    iconTint = colors.textSecondary
                ) {
                    Toast.makeText(context, "AccidentGuard v2.0.0 — Automotive + Healthcare Safety", Toast.LENGTH_SHORT).show()
                }
            }

            // LOGOUT
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = colors.dangerSoftBg),
                border = BorderStroke(1.dp, UserDangerRed.copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showLogoutDialog = true }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = UserDangerRed)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Logout from Device", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = UserDangerRed)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showServerDialog) {
        AlertDialog(
            onDismissRequest = { showServerDialog = false },
            containerColor = colors.cardSurface,
            title = { Text("Backend Server Configuration", color = colors.textPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("Enter your active backend or Cloudflare Tunnel URL.", color = colors.textSecondary, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = serverUrl,
                        onValueChange = { serverUrl = it },
                        label = { Text("Backend URL") },
                        placeholder = { Text("https://your-server.trycloudflare.com/") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val raw = serverUrl.trim()
                        if (raw.isBlank()) {
                            Toast.makeText(context, "Please enter a server URL", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        val withScheme = when {
                            raw.startsWith("https://", ignoreCase = true) ||
                                raw.startsWith("http://", ignoreCase = true) -> raw
                            else -> "https://$raw"
                        }
                        val normalized = if (withScheme.endsWith("/")) withScheme else "$withScheme/"
                        tokenManager.setServerUrl(normalized)
                        if (tokenManager.getServerUrl() == normalized) {
                            showServerDialog = false
                            Toast.makeText(context, "Backend URL saved", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(context, "Invalid server URL", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = UserElectricBlue)
                ) { Text("Save", color = Color.White, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showServerDialog = false }) { Text("Cancel", color = colors.textSecondary) }
            }
        )
    }

    if (showLanguageDialog) {
        val languages = listOf("English", "Hindi", "Marathi")
        AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            containerColor = colors.cardSurface,
            title = { Text("Select Language", color = colors.textPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    languages.forEach { lang ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedLanguage = lang
                                    tokenManager.setLanguage(lang)
                                    showLanguageDialog = false
                                    Toast.makeText(context, "Language preference saved: $lang", Toast.LENGTH_SHORT).show()
                                }
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = selectedLanguage == lang, onClick = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(lang, color = colors.textPrimary)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showLanguageDialog = false }) { Text("Close") }
            }
        )
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            containerColor = colors.cardSurface,
            title = { Text("Confirm Logout", color = colors.textPrimary, fontWeight = FontWeight.Bold) },
            text = { Text("Log out of AccidentGuard on this device?", color = colors.textSecondary) },
            confirmButton = {
                Button(
                    onClick = {
                        tokenManager.clear()
                        showLogoutDialog = false
                        navController.navigate(Screen.Login.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = UserDangerRed)
                ) { Text("Logout", color = Color.White, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) { Text("Cancel", color = colors.textSecondary) }
            }
        )
    }
}

@Composable
fun SettingsSectionHeader(title: String) {
    val colors = LocalUserColors.current
    Text(
        text = title,
        fontSize = 11.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = 0.8.sp,
        color = colors.textMuted,
        modifier = Modifier.padding(start = 4.dp)
    )
}

@Composable
fun SettingsCard(content: @Composable ColumnScope.() -> Unit) {
    val colors = LocalUserColors.current
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = colors.cardSurface),
        border = BorderStroke(1.dp, colors.cardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(content = content)
    }
}

@Composable
fun SettingsRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    iconTint: Color,
    onClick: () -> Unit
) {
    val colors = LocalUserColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(iconTint.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = colors.textPrimary)
            Text(subtitle, fontSize = 12.sp, color = colors.textSecondary, maxLines = 1)
        }
        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = colors.textMuted)
    }
}

@Composable
fun SettingsToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    iconTint: Color,
    checked: Boolean,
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
                Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = colors.textPrimary)
                Text(subtitle, fontSize = 12.sp, color = colors.textSecondary)
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedTrackColor = UserElectricBlue)
        )
    }
}
