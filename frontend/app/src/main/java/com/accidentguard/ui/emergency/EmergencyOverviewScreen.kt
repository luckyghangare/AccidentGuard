package com.accidentguard.ui.emergency

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.accidentguard.ui.components.*
import com.accidentguard.ui.navigation.Screen
import com.accidentguard.ui.theme.*
import com.accidentguard.viewmodel.LocationViewModel
import com.accidentguard.viewmodel.UserEmergencySyncViewModel
import java.util.Locale

@Composable
fun EmergencyOverviewScreen(
    navController: NavController,
    onInitiateLiveCall: () -> Unit = {}
) {
    val colors = LocalUserColors.current
    val syncViewModel: UserEmergencySyncViewModel = viewModel()
    val locationViewModel: LocationViewModel = viewModel()
    val syncedList by syncViewModel.syncedEmergencies.collectAsState()
    val locationState by locationViewModel.uiState.collectAsState()

    val activeEmergency = syncedList.firstOrNull {
        it.hospitalStatus !in setOf("CANCELLED", "DISCHARGED", "COMPLETED")
    }
    val hasGpsReady = locationState.isGpsEnabled && locationState.hasPermission

    var showSosConfirmDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            UserTopBar(
                title = "Emergency",
                subtitle = if (activeEmergency != null) "Active Incident: ${activeEmergency.emergencyId}" else null,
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
            // GPS Readiness Banner
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { navController.navigate(Screen.LiveLocation.route) },
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = colors.cardSurface),
                border = BorderStroke(
                    1.dp,
                    if (hasGpsReady) UserSafeGreen.copy(alpha = 0.4f) else UserWarningOrange.copy(alpha = 0.45f)
                )
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (hasGpsReady) colors.safeSoftBg else colors.warningSoftBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (hasGpsReady) Icons.Rounded.GpsFixed else Icons.Rounded.GpsOff,
                            contentDescription = "GPS",
                            tint = if (hasGpsReady) UserSafeGreen else UserWarningOrange
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (hasGpsReady) "GPS Dispatch Lock Ready" else "GPS Unavailable",
                            color = colors.textPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (hasGpsReady) {
                                String.format(Locale.US, "Lat %.4f, Lon %.4f", locationState.latitude, locationState.longitude)
                            } else {
                                "Enable device location & permission for accurate hospital dispatch"
                            },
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
            }

            // Large Interactive SOS Button Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = colors.cardSurface),
                border = BorderStroke(1.dp, colors.cardBorder),
                elevation = CardDefaults.cardElevation(defaultElevation = if (colors.isDark) 0.dp else 3.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(148.dp)
                            .clip(CircleShape)
                            .background(UserDangerRed.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(118.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        listOf(UserDangerRed, UserCriticalRed)
                                    )
                                )
                                .clickable { showSosConfirmDialog = true },
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Rounded.Sos,
                                    contentDescription = "Trigger SOS",
                                    tint = Color.White,
                                    modifier = Modifier.size(38.dp)
                                )
                                Text(
                                    text = "TAP FOR SOS",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.7.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = if (activeEmergency != null) "Incident Active: ${activeEmergency.emergencyId}" else "No Active Emergency",
                        color = if (activeEmergency != null) UserDangerRed else colors.textPrimary,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (activeEmergency != null) {
                            "Hospital status is ${activeEmergency.hospitalStatus.replace('_', ' ')} at ${activeEmergency.hospitalName}."
                        } else {
                            "Your ride is safe. In case of an accident, you can send an emergency alert."
                        },
                        color = colors.textSecondary,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 19.sp
                    )
                    if (activeEmergency == null) {
                        Spacer(modifier = Modifier.height(18.dp))
                        Button(
                            onClick = { showSosConfirmDialog = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = UserDangerRed)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Send,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Report Accident / SOS",
                                color = Color.White,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            if (activeEmergency != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = colors.cardSurface),
                    border = BorderStroke(1.dp, UserElectricBlue.copy(alpha = 0.35f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Live Response Tracking",
                                color = colors.textPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            MonitoringStatusIndicator(
                                label = activeEmergency.hospitalStatus.replace('_', ' '),
                                color = UserElectricBlue,
                                isLivePulse = true
                            )
                        }

                        Text(
                            text = "${activeEmergency.hospitalName} · ${activeEmergency.distanceKm} km away",
                            color = colors.textSecondary,
                            fontSize = 13.sp
                        )

                        if (!activeEmergency.ambulanceNumber.isNullOrBlank()) {
                            Text(
                                text = "Ambulance ${activeEmergency.ambulanceNumber} (${activeEmergency.driverName ?: "En Route"})",
                                color = UserSafeGreen,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Button(
                            onClick = {
                                navController.navigate(Screen.EmergencyTimeline.createRoute(activeEmergency.emergencyId))
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = UserElectricBlue)
                        ) {
                            Text("Open Live Emergency Timeline", color = Color.White, fontWeight = FontWeight.Bold)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    navController.navigate(Screen.HospitalResponse.createRoute(activeEmergency.emergencyId))
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Hospital", fontSize = 12.sp, color = UserElectricBlue)
                            }
                            OutlinedButton(
                                onClick = {
                                    navController.navigate(Screen.AmbulanceTracking.createRoute(activeEmergency.emergencyId))
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Ambulance", fontSize = 12.sp, color = UserTeal)
                            }
                            OutlinedButton(
                                onClick = {
                                    navController.navigate(Screen.AdmissionStatus.createRoute(activeEmergency.emergencyId))
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Admission", fontSize = 12.sp, color = colors.textPrimary)
                            }
                        }
                    }
                }
            }

            // Secondary Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickActionCard(
                    title = "Emergency Contacts",
                    subtitle = "Call trusted contacts",
                    icon = Icons.Rounded.ContactPhone,
                    accentColor = UserSafeGreen,
                    modifier = Modifier.weight(1f),
                    onClick = { navController.navigate(Screen.EmergencyContacts.route) }
                )
                QuickActionCard(
                    title = "Live Safety Map",
                    subtitle = "Hospitals near you",
                    icon = Icons.Rounded.LocalHospital,
                    accentColor = UserElectricBlue,
                    modifier = Modifier.weight(1f),
                    onClick = { navController.navigate(Screen.LiveLocation.route) }
                )
            }
        }
    }

    if (showSosConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showSosConfirmDialog = false },
            containerColor = colors.cardSurface,
            title = {
                Text(
                    text = "Confirm Emergency SOS",
                    color = colors.textPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Proceed to the SOS alert countdown screen? You will have 10 seconds to cancel before the emergency alert is sent.",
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
                    Text("Activate SOS", color = Color.White, fontWeight = FontWeight.Bold)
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
