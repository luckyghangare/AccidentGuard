package com.accidentguard.ui.profile

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.accidentguard.data.local.TokenManager
import com.accidentguard.ui.components.UserBottomNavigation
import com.accidentguard.ui.components.UserProfileCard
import com.accidentguard.ui.components.UserTopBar
import com.accidentguard.ui.navigation.Screen
import com.accidentguard.ui.theme.*
import com.accidentguard.viewmodel.DashboardViewModel

data class ProfileMenuItem(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val iconColor: Color,
    val onClick: () -> Unit
)

@Composable
fun UserProfileScreen(
    navController: NavController,
    tokenManager: TokenManager
) {
    val colors = LocalUserColors.current
    val context = LocalContext.current
    val dashboardViewModel: DashboardViewModel = viewModel()
    val dashState by dashboardViewModel.uiState.collectAsState()

    var userName by remember { mutableStateOf(tokenManager.getUserName().ifBlank { "Driver" }) }
    val userEmail = remember { tokenManager.getUserEmail().ifBlank { "Not set" } }
    var userPhone by remember { mutableStateOf(tokenManager.getUserPhone()) }

    var showEditDialog by remember { mutableStateOf(false) }
    var editName by remember { mutableStateOf(userName) }
    var editPhone by remember { mutableStateOf(userPhone) }

    var showLogoutDialog by remember { mutableStateOf(false) }

    val vehicleLabel = if (dashState.vehicleName != "No vehicle" && dashState.vehicleName != "No vehicle added") {
        "${dashState.vehicleName}${if (dashState.vehicleNumber.isNotBlank()) " · ${dashState.vehicleNumber}" else ""}"
    } else {
        "No Vehicle Linked"
    }

    val menuItems = listOf(
        ProfileMenuItem(
            "My Vehicles",
            "Manage vehicles & ESP32 devices",
            Icons.Rounded.DirectionsCar,
            UserElectricBlue
        ) { navController.navigate(Screen.MyVehicles.route) },
        ProfileMenuItem(
            "Emergency Contacts",
            "Primary & trusted contacts",
            Icons.Rounded.ContactPhone,
            UserSafeGreen
        ) { navController.navigate(Screen.EmergencyContacts.route) },
        ProfileMenuItem(
            "Notifications Center",
            "Crash alerts & invitations",
            Icons.Rounded.Notifications,
            UserWarningOrange
        ) { navController.navigate(Screen.Notifications.route) },
        ProfileMenuItem(
            "Security & Password",
            "Biometric lock, 2FA & privacy",
            Icons.Rounded.Security,
            UserTeal
        ) { navController.navigate(Screen.SecuritySettings.route) },
        ProfileMenuItem(
            "App Settings",
            "Dark mode, alerts & server URL",
            Icons.Rounded.Tune,
            UserElectricBlue
        ) { navController.navigate(Screen.Settings.route) },
        ProfileMenuItem(
            "Help & Emergency Helpline",
            "National emergency: 112",
            Icons.Rounded.SupportAgent,
            colors.textSecondary
        ) {
            Toast.makeText(context, "Emergency Helpline: 112 · support@accidentguard.com", Toast.LENGTH_LONG).show()
        }
    )

    Scaffold(
        topBar = {
            UserTopBar(
                title = "Driver Profile",
                subtitle = "Account & safety configuration",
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
            UserProfileCard(
                name = userName,
                email = userEmail,
                phone = userPhone,
                vehicleSummary = vehicleLabel,
                accountStatus = if (tokenManager.isLoggedIn()) "Verified Driver" else "Guest",
                onEditClick = {
                    editName = userName
                    editPhone = userPhone
                    showEditDialog = true
                }
            )

            // Menu List Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = colors.cardSurface),
                border = BorderStroke(1.dp, colors.cardBorder)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    menuItems.forEachIndexed { idx, item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { item.onClick() }
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(item.iconColor.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.title,
                                    tint = item.iconColor,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.title,
                                    color = colors.textPrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = item.subtitle,
                                    color = colors.textSecondary,
                                    fontSize = 12.sp
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = null,
                                tint = colors.textMuted
                            )
                        }
                        if (idx < menuItems.lastIndex) {
                            HorizontalDivider(
                                color = colors.divider,
                                modifier = Modifier.padding(start = 70.dp)
                            )
                        }
                    }
                }
            }

            // App Info Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = colors.cardSurface),
                border = BorderStroke(1.dp, colors.cardBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("AccidentGuard Mobile", color = colors.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text("Driver & Hospital Emergency Network", color = colors.textSecondary, fontSize = 12.sp)
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = colors.iconSoftBg
                    ) {
                        Text(
                            text = "v2.0.0",
                            color = UserElectricBlue,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Logout Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showLogoutDialog = true },
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = colors.dangerSoftBg),
                border = BorderStroke(1.dp, UserDangerRed.copy(alpha = 0.35f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Logout,
                        contentDescription = "Logout",
                        tint = UserDangerRed
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Sign Out",
                        color = UserDangerRed,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    if (showEditDialog) {
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            containerColor = colors.cardSurface,
            title = { Text("Edit Profile", color = colors.textPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = { Text("Full Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editPhone,
                        onValueChange = { editPhone = it },
                        label = { Text("Phone Number") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (editName.trim().length >= 2) {
                            tokenManager.updateUserProfile(editName.trim(), editPhone.trim())
                            userName = editName.trim()
                            userPhone = editPhone.trim()
                            dashboardViewModel.refresh()
                            showEditDialog = false
                            Toast.makeText(context, "Profile updated", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(context, "Enter a valid name", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = UserElectricBlue)
                ) {
                    Text("Save", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text("Cancel", color = colors.textSecondary)
                }
            }
        )
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            containerColor = colors.cardSurface,
            title = { Text("Confirm Logout", color = colors.textPrimary, fontWeight = FontWeight.Bold) },
            text = { Text("Sign out of AccidentGuard on this device?", color = colors.textSecondary) },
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
                ) {
                    Text("Logout", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Cancel", color = colors.textSecondary)
                }
            }
        )
    }
}
