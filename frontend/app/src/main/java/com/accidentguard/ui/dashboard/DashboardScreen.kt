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
                        TelemetrySkeletonCard(heightDp = 128)
                    } else {
                        // B. Live Safety Status Card
                        SafetyStatusCard(
                            title = when {
                                activeSynced != null -> "Active Emergency Incident"
                                !hasVehicle -> "Add Vehicle to Begin"
                                state.obstacleStatus in setOf("CRITICAL", "DANGER") -> "Obstacle Proximity Alert"
                                else -> "Driver Protection Active"
                            },
                            subtitle = state.safetyStatusText,
                            vehicleTitle = if (hasVehicle) state.vehicleName else "No Vehicle",
                            gpsLabel = if (hasGpsReady) "GPS Active" else "GPS Off",
                            sensorLabel = if (state.hasSensorTelemetry || vehicleState.hasTelemetry) "ESP32 Live" else "ESP32 Idle",
                            statusLabel = protectionLabel,
                            statusColor = protectionColor,
                            isPulseActive = hasVehicle && (state.hasSensorTelemetry || activeSynced != null),
                            onClick = {
                                if (hasVehicle) {
                                    navController.navigate(Screen.VehicleMonitoring.route)
                                } else {
                                    navController.navigate(Screen.AddVehicle.route)
                                }
                            }
                        )
                    }

                    // C. Live Vehicle Monitoring (6 telemetry cards)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Live Vehicle Monitoring",
                            color = colors.textPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Full Telemetry →",
                            color = UserElectricBlue,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.clickable {
                                navController.navigate(Screen.VehicleMonitoring.route)
                            }
                        )
                    }

                    val currentSpeed = if (vehicleState.hasTelemetry && vehicleState.vehicleSpeedKmh > 0f) {
                        vehicleState.vehicleSpeedKmh
                    } else {
                        state.speedKmh
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            VehicleMetricCard(
                                title = "Current Speed",
                                value = if (hasVehicle && (state.hasGpsFix || currentSpeed > 0f)) {
                                    "${currentSpeed.toInt()}"
                                } else "--",
                                unit = if (hasVehicle && (state.hasGpsFix || currentSpeed > 0f)) "km/h" else "",
                                statusLabel = if (currentSpeed > 80f) "HIGH" else if (hasVehicle) "LIVE" else "OFF",
                                statusColor = if (currentSpeed > 80f) UserWarningOrange else UserElectricBlue,
                                icon = Icons.Rounded.Speed,
                                iconColor = UserElectricBlue,
                                modifier = Modifier.weight(1f),
                                onClick = { navController.navigate(Screen.VehicleMonitoring.route) }
                            )
                            VehicleMetricCard(
                                title = "Obstacle Distance",
                                value = if (state.hasSensorTelemetry) {
                                    "${state.obstacleDistanceCm.toInt()}"
                                } else "--",
                                unit = if (state.hasSensorTelemetry) "cm" else "",
                                statusLabel = state.obstacleStatus,
                                statusColor = obstacleColor,
                                icon = Icons.Rounded.Radar,
                                iconColor = obstacleColor,
                                modifier = Modifier.weight(1f),
                                onClick = { navController.navigate(Screen.VehicleMonitoring.route) }
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            VehicleMetricCard(
                                title = "MPU6050 Impact",
                                value = if (vehicleState.hasTelemetry) {
                                    String.format(java.util.Locale.US, "%.2f", vehicleState.accelerationG)
                                } else "--",
                                unit = if (vehicleState.hasTelemetry) "g" else "",
                                statusLabel = vehicleState.mpuStatus.uppercase(),
                                statusColor = if (vehicleState.mpuStatus == "High Impact") UserDangerRed else UserTeal,
                                icon = Icons.Rounded.Vibration,
                                iconColor = UserTeal,
                                modifier = Modifier.weight(1f),
                                onClick = { navController.navigate(Screen.VehicleMonitoring.route) }
                            )
                            VehicleMetricCard(
                                title = "GPS Signal",
                                value = if (hasGpsReady) "Locked" else "Disabled",
                                unit = "",
                                statusLabel = if (hasGpsReady) "READY" else "ENABLE",
                                statusColor = if (hasGpsReady) UserSafeGreen else UserWarningOrange,
                                icon = Icons.Rounded.GpsFixed,
                                iconColor = if (hasGpsReady) UserSafeGreen else UserWarningOrange,
                                modifier = Modifier.weight(1f),
                                onClick = { navController.navigate(Screen.LiveLocation.route) }
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            VehicleMetricCard(
                                title = "Vehicle Battery",
                                value = if (hasVehicle && state.batteryPercent > 0) "${state.batteryPercent}" else "--",
                                unit = if (hasVehicle && state.batteryPercent > 0) "%" else "",
                                statusLabel = if (state.batteryPercent in 1..20) "LOW" else if (hasVehicle) "OK" else "NONE",
                                statusColor = if (state.batteryPercent in 1..20) UserWarningOrange else UserSafeGreen,
                                icon = Icons.Rounded.BatteryChargingFull,
                                iconColor = UserSafeGreen,
                                modifier = Modifier.weight(1f),
                                onClick = { navController.navigate(Screen.MyVehicles.route) }
                            )
                            VehicleMetricCard(
                                title = "ESP32 Telemetry",
                                value = vehicleState.esp32Status,
                                unit = "",
                                statusLabel = if (vehicleState.hasTelemetry) "SYNCED" else "IDLE",
                                statusColor = if (vehicleState.hasTelemetry) UserTeal else colors.textMuted,
                                icon = Icons.Rounded.Memory,
                                iconColor = UserElectricBlue,
                                modifier = Modifier.weight(1f),
                                onClick = { navController.navigate(Screen.VehicleMonitoring.route) }
                            )
                        }
                    }

                    // D. Emergency Action Card
                    EmergencySOSCard(
                        hasGpsLock = hasGpsReady,
                        activeEmergencyId = activeSynced?.emergencyId,
                        activeEmergencyStatus = activeSynced?.hospitalStatus,
                        onTriggerSosClick = { showSosConfirmDialog = true },
                        onViewActiveClick = {
                            val id = activeSynced?.emergencyId ?: return@EmergencySOSCard
                            navController.navigate(Screen.EmergencyTimeline.createRoute(id))
                        }
                    )

                    // E. Quick Actions (6 cards)
                    Text(
                        text = "Quick Actions",
                        color = colors.textPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            QuickActionCard(
                                title = "My Profile",
                                subtitle = displayFirstName,
                                icon = Icons.Rounded.Person,
                                accentColor = UserElectricBlue,
                                modifier = Modifier.weight(1f),
                                onClick = { navController.navigate(Screen.UserProfile.route) }
                            )
                            QuickActionCard(
                                title = "Emergency Contacts",
                                subtitle = "${contactState.contacts.size} trusted contacts",
                                icon = Icons.Rounded.ContactPhone,
                                accentColor = UserSafeGreen,
                                modifier = Modifier.weight(1f),
                                onClick = { navController.navigate(Screen.EmergencyContacts.route) }
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            QuickActionCard(
                                title = "Accident History",
                                subtitle = "${syncedEmergencies.size} recorded events",
                                icon = Icons.Rounded.History,
                                accentColor = UserWarningOrange,
                                modifier = Modifier.weight(1f),
                                onClick = { navController.navigate(Screen.AccidentHistory.route) }
                            )
                            QuickActionCard(
                                title = "Live Location",
                                subtitle = "Map & nearby hospitals",
                                icon = Icons.Rounded.Map,
                                accentColor = UserTeal,
                                modifier = Modifier.weight(1f),
                                onClick = { navController.navigate(Screen.LiveLocation.route) }
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            QuickActionCard(
                                title = "Safety & Sensors",
                                subtitle = if (hasVehicle) state.vehicleName else "Add vehicle & sensors",
                                icon = Icons.Rounded.HealthAndSafety,
                                accentColor = UserElectricBlue,
                                modifier = Modifier.weight(1f),
                                onClick = { navController.navigate(Screen.VehicleMonitoring.route) }
                            )
                            QuickActionCard(
                                title = "Settings",
                                subtitle = "Dark mode, alerts & server",
                                icon = Icons.Rounded.Tune,
                                accentColor = colors.textSecondary,
                                modifier = Modifier.weight(1f),
                                onClick = { navController.navigate(Screen.Settings.route) }
                            )
                        }
                    }

                    // F. Recent Activity Section
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Recent Activity",
                            color = colors.textPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "View All →",
                            color = UserElectricBlue,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.clickable {
                                navController.navigate(Screen.AccidentHistory.route)
                            }
                        )
                    }

                    if (syncedEmergencies.isEmpty()) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = colors.cardSurface),
                            border = BorderStroke(1.dp, colors.cardBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(colors.safeSoftBg),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = UserSafeGreen,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "No Recent Emergency Events",
                                        color = colors.textPrimary,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "All recent trips completed without crash alerts.",
                                        color = colors.textSecondary,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    } else {
                        syncedEmergencies.take(3).forEach { item ->
                            val statusColor = when (item.hospitalStatus.uppercase()) {
                                "CANCELLED" -> UserWarningOrange
                                "REJECTED" -> UserCriticalRed
                                "ADMITTED", "DISCHARGED", "COMPLETED" -> UserSafeGreen
                                else -> UserElectricBlue
                            }
                            EmergencyHistoryCard(
                                incidentId = item.emergencyId,
                                statusLabel = item.hospitalStatus.replace('_', ' '),
                                statusColor = statusColor,
                                dateTime = item.dateTime.ifBlank { "Synced just now" },
                                locationSummary = item.locationText,
                                impactSummary = "${item.impactG}G",
                                onClick = {
                                    navController.navigate(Screen.EmergencyTimeline.createRoute(item.emergencyId))
                                }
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
