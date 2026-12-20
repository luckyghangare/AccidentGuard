package com.accidentguard.ui.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshContainer
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.accidentguard.ui.components.*
import com.accidentguard.ui.navigation.Screen
import com.accidentguard.ui.theme.*
import com.accidentguard.viewmodel.ContactViewModel
import com.accidentguard.viewmodel.DashboardViewModel
import com.accidentguard.viewmodel.LocationViewModel
import com.accidentguard.viewmodel.UserEmergencySyncViewModel
import com.accidentguard.viewmodel.VehicleViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    navController: NavController,
    viewModel: DashboardViewModel
) {
    val colors = LocalUserColors.current
    val state by viewModel.uiState.collectAsState()
    val syncViewModel: UserEmergencySyncViewModel = viewModel()
    val vehicleViewModel: VehicleViewModel = viewModel()
    val locationViewModel: LocationViewModel = viewModel()
    val contactViewModel: ContactViewModel = viewModel()

    val syncedEmergencies by syncViewModel.syncedEmergencies.collectAsState()
    val vehicleState by vehicleViewModel.uiState.collectAsState()
    val locationState by locationViewModel.uiState.collectAsState()
    val contactState by contactViewModel.uiState.collectAsState()

    val activeSynced = syncedEmergencies.firstOrNull {
        it.hospitalStatus !in setOf("CANCELLED", "DISCHARGED", "COMPLETED")
    }
    val unreadNotificationsCount = remember(syncedEmergencies, contactState.receivedInvitations) {
        val activeEvents = syncedEmergencies.count { it.hospitalStatus != "CANCELLED" }
        activeEvents + contactState.receivedInvitations.size
    }

    var showSosConfirmDialog by remember { mutableStateOf(false) }

    val pullToRefreshState = rememberPullToRefreshState()
    if (pullToRefreshState.isRefreshing) {
        LaunchedEffect(true) {
            viewModel.refresh()
            vehicleViewModel.refreshOnce()
            locationViewModel.fetchSafetyData(true)
            contactViewModel.refreshAll()
            delay(650)
            pullToRefreshState.endRefresh()
        }
    }

    LaunchedEffect(Unit) {
        viewModel.refresh()
    }

    val hasVehicle = state.vehicleName != "No vehicle" && state.vehicleName != "No vehicle added"
    val hasGpsReady = locationState.isGpsEnabled && locationState.hasPermission

    val (protectionLabel, protectionColor) = when {
        activeSynced != null -> "EMERGENCY" to UserDangerRed
        !hasVehicle -> "SETUP" to UserWarningOrange
        state.obstacleStatus == "CRITICAL" || state.obstacleStatus == "DANGER" -> "WARNING" to UserDangerRed
        state.obstacleStatus == "WARNING" -> "CAUTION" to UserWarningOrange
        else -> "PROTECTED" to UserSafeGreen
    }

    val obstacleColor = when (state.obstacleStatus) {
        "CRITICAL" -> UserCriticalRed
        "DANGER" -> UserDangerRed
        "WARNING" -> UserWarningOrange
        "SAFE" -> UserSafeGreen
        else -> UserElectricBlue
    }

    val displayFirstName = remember(state.userName) {
        state.userName.trim().split(" ").firstOrNull().orEmpty().ifBlank { "Driver" }
    }

    Scaffold(
        bottomBar = { UserBottomNavigation(navController = navController) },
        containerColor = colors.background
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .nestedScroll(pullToRefreshState.nestedScrollConnection)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                // A. Premium Driver Header
                UserDashboardHeader(
                    driverName = displayFirstName,
                    vehicleSummary = if (hasVehicle) {
                        "${state.vehicleName}${if (state.vehicleNumber.isNotBlank()) " · ${state.vehicleNumber}" else ""}"
                    } else {
                        "No vehicle linked · Tap to manage profile"
                    },
                    protectionStatus = protectionLabel,
                    protectionColor = protectionColor,
                    unreadCount = unreadNotificationsCount,
                    onProfileClick = { navController.navigate(Screen.UserProfile.route) },
                    onNotificationsClick = { navController.navigate(Screen.Notifications.route) }
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (state.isLoading && !hasVehicle) {
                        TelemetrySkeletonCard(heightDp = 92)
                    } else {
                        // B. Vehicle Monitoring Active Card (Image 1)
                        val bannerBg = when {
                            activeSynced != null -> colors.dangerSoftBg
                            !hasVehicle -> colors.warningSoftBg
                            else -> colors.safeSoftBg
                        }
                        val bannerTint = when {
                            activeSynced != null -> UserDangerRed
                            !hasVehicle -> UserWarningOrange
                            else -> UserSafeGreen
                        }
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (activeSynced != null) {
                                        navController.navigate(Screen.EmergencyTimeline.createRoute(activeSynced.emergencyId))
                                    } else if (hasVehicle) {
                                        navController.navigate(Screen.VehicleMonitoring.route)
                                    } else {
                                        navController.navigate(Screen.AddVehicle.route)
                                    }
                                },
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = bannerBg),
                            border = BorderStroke(1.dp, bannerTint.copy(alpha = 0.25f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(androidx.compose.foundation.shape.CircleShape)
                                        .background(bannerTint),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (activeSynced != null) Icons.Rounded.Warning else Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = when {
                                            activeSynced != null -> "Emergency In Progress"
                                            !hasVehicle -> "Add Vehicle to Monitor"
                                            else -> "Vehicle Monitoring Active"
                                        },
                                        color = colors.textPrimary,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = when {
                                            activeSynced != null -> "Tap to view live hospital & ambulance tracking."
                                            !hasVehicle -> "Link your vehicle to enable crash detection."
                                            else -> "Your device is ready to detect accidents."
                                        },
                                        color = colors.textSecondary,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }

                    // C. 2x2 Quick Action Grid (Image 1)
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            QuickActionCard(
                                title = "My Vehicles",
                                subtitle = "",
                                icon = Icons.Rounded.DirectionsCar,
                                accentColor = UserElectricBlue,
                                modifier = Modifier.weight(1f),
                                onClick = { navController.navigate(Screen.MyVehicles.route) }
                            )
                            QuickActionCard(
                                title = "Emergency Contacts",
                                subtitle = "",
                                icon = Icons.Rounded.Groups,
                                accentColor = UserElectricBlue,
                                modifier = Modifier.weight(1f),
                                onClick = { navController.navigate(Screen.EmergencyContacts.route) }
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            QuickActionCard(
                                title = "Live Location",
                                subtitle = "",
                                icon = Icons.Rounded.LocationOn,
                                accentColor = UserElectricBlue,
                                modifier = Modifier.weight(1f),
                                onClick = { navController.navigate(Screen.LiveLocation.route) }
                            )
                            QuickActionCard(
                                title = "History",
                                subtitle = "",
                                icon = Icons.Rounded.History,
                                accentColor = UserElectricBlue,
                                modifier = Modifier.weight(1f),
                                onClick = { navController.navigate(Screen.AccidentHistory.route) }
                            )
                        }
                    }

                    // D. Red Emergency / SOS CTA (Image 1)
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (activeSynced != null) {
                                    navController.navigate(Screen.EmergencyTimeline.createRoute(activeSynced.emergencyId))
                                } else {
                                    showSosConfirmDialog = true
                                }
                            },
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = UserDangerRed),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = if (activeSynced != null) "View Active Emergency" else "Emergency / SOS",
                                    color = Color.White,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (activeSynced != null) "Tap to track ambulance & hospital" else "Need immediate help?",
                                    color = Color.White.copy(alpha = 0.88f),
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }

                    // E. Current Vehicle Card (Image 1)
                    Text(
                        text = "Current Vehicle",
                        color = colors.textPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (hasVehicle) {
                                    navController.navigate(Screen.VehicleMonitoring.route)
                                } else {
                                    navController.navigate(Screen.AddVehicle.route)
                                }
                            },
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = colors.cardSurface),
                        border = BorderStroke(1.dp, colors.cardBorder),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(colors.iconSoftBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DirectionsCar,
                                    contentDescription = null,
                                    tint = UserElectricBlue,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (hasVehicle) state.vehicleName else "No Vehicle Added",
                                    color = colors.textPrimary,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                if (hasVehicle && state.vehicleNumber.isNotBlank()) {
                                    Text(
                                        text = state.vehicleNumber,
                                        color = colors.textSecondary,
                                        fontSize = 13.sp
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (hasVehicle) colors.safeSoftBg else colors.warningSoftBg
                                ) {
                                    Text(
                                        text = if (hasVehicle) "Monitoring Active" else "Tap to Add",
                                        color = if (hasVehicle) UserSafeGreen else UserWarningOrange,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = null,
                                tint = colors.textMuted
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                }
            }

            PullToRefreshContainer(
                state = pullToRefreshState,
                modifier = Modifier.align(Alignment.TopCenter),
                containerColor = colors.cardSurface,
                contentColor = UserElectricBlue
            )
        }
    }

    if (showSosConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showSosConfirmDialog = false },
            containerColor = colors.cardSurface,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.WarningAmber,
                        contentDescription = null,
                        tint = UserDangerRed
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Trigger Emergency SOS?",
                        color = colors.textPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            text = {
                Text(
                    text = if (hasGpsReady) {
                        "This opens the emergency alert countdown screen to notify nearby hospitals and your emergency contacts with your live GPS location."
                    } else {
                        "GPS appears disabled or without permission. You can still start the alert screen, or enable GPS first for exact coordinates."
                    },
                    color = colors.textSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSosConfirmDialog = false
                        navController.navigate(Screen.CrashAlert.route)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = UserDangerRed)
                ) {
                    Text("Proceed to SOS", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSosConfirmDialog = false }) {
                    Text("Cancel", color = colors.textSecondary)
                }
            }
        )
    }
}
