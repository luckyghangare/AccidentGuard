package com.accidentguard.ui.emergency

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.lifecycle.viewmodel.compose.viewModel
import com.accidentguard.ui.components.BottomNavigationBar
import com.accidentguard.ui.navigation.Screen
import com.accidentguard.ui.theme.*
import com.accidentguard.viewmodel.UserEmergencySyncViewModel

data class TimelineStep(
    val title: String,
    val subtitle: String,
    val status: StepStatus,
    val routeOnClick: String? = null
)

enum class StepStatus {
    COMPLETED,
    IN_PROGRESS,
    PENDING
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmergencyTimelineScreen(
    navController: NavController,
    accidentId: String = "ACC-2025-0342"
) {
    val syncViewModel: UserEmergencySyncViewModel = viewModel()
    val syncedList by syncViewModel.syncedEmergencies.collectAsState()
    val live = syncedList.find { it.emergencyId == accidentId }
        ?: syncedList.firstOrNull { it.hospitalStatus != "CANCELLED" }

    val status = live?.hospitalStatus?.uppercase() ?: "PENDING"
    val hospitalName = live?.hospitalName ?: "City Care Hospital"
    val ambText = live?.ambulanceNumber?.let { "$it (${live.driverName ?: "Team"})" } ?: "Assigning..."
    val etaText = live?.etaMinutes?.let { "ETA: $it min (${live.distanceKm} km)" } ?: "En route..."

    val isAcceptedOrLater = status in setOf("ACCEPTED", "DISPATCHED", "ON_THE_WAY", "ARRIVED_AT_SCENE", "ARRIVED_AT_HOSPITAL", "ADMITTED", "DISCHARGED", "COMPLETED")
    val isDispatchedOrLater = status in setOf("DISPATCHED", "ON_THE_WAY", "ARRIVED_AT_SCENE", "ARRIVED_AT_HOSPITAL", "ADMITTED", "DISCHARGED", "COMPLETED")
    val isEnRouteDone = status in setOf("ARRIVED_AT_SCENE", "ARRIVED_AT_HOSPITAL", "ADMITTED", "DISCHARGED", "COMPLETED")
    val isArrivedHospital = status in setOf("ARRIVED_AT_HOSPITAL", "ADMITTED", "DISCHARGED", "COMPLETED")
    val isAdmitted = status in setOf("ADMITTED", "DISCHARGED", "COMPLETED")

    val steps = listOf(
        TimelineStep("Accident Detected", live?.dateTime?.ifBlank { "Just now" } ?: "10:24 AM", StepStatus.COMPLETED),
        TimelineStep("Emergency Alert Sent", "Synced live", StepStatus.COMPLETED),
        TimelineStep(
            "Hospitals Notified",
            if (isAcceptedOrLater) "$hospitalName notified" else "Waiting for hospital...",
            if (isAcceptedOrLater) StepStatus.COMPLETED else StepStatus.IN_PROGRESS,
            Screen.HospitalResponse.createRoute(accidentId)
        ),
        TimelineStep(
            "Hospital Response",
            when {
                status == "REJECTED" -> "Rejected: ${live?.rejectionReason ?: "Unavailable"}"
                isAcceptedOrLater -> "Accepted by $hospitalName"
                else -> "Waiting for acceptance..."
            },
            when {
                isAcceptedOrLater -> StepStatus.COMPLETED
                status == "REJECTED" -> StepStatus.IN_PROGRESS
                else -> StepStatus.PENDING
            },
            Screen.HospitalResponse.createRoute(accidentId)
        ),
        TimelineStep(
            "Ambulance Dispatched",
            if (isDispatchedOrLater) ambText else "Pending...",
            when {
                isDispatchedOrLater -> StepStatus.COMPLETED
                status == "ACCEPTED" -> StepStatus.IN_PROGRESS
                else -> StepStatus.PENDING
            },
            Screen.AmbulanceTracking.createRoute(accidentId)
        ),
        TimelineStep(
            "En Route",
            when {
                isEnRouteDone -> "Arrived at scene"
                isDispatchedOrLater -> etaText
                else -> "Pending..."
            },
            when {
                isEnRouteDone -> StepStatus.COMPLETED
                isDispatchedOrLater -> StepStatus.IN_PROGRESS
                else -> StepStatus.PENDING
            },
            Screen.AmbulanceTracking.createRoute(accidentId)
        ),
        TimelineStep(
            "Arrived at Hospital",
            if (isArrivedHospital) hospitalName else "Pending...",
            when {
                isArrivedHospital -> StepStatus.COMPLETED
                status == "ARRIVED_AT_SCENE" -> StepStatus.IN_PROGRESS
                else -> StepStatus.PENDING
            },
            Screen.AdmissionStatus.createRoute(accidentId)
        ),
        TimelineStep(
            "Admission",
            if (isAdmitted) "${status.lowercase().replaceFirstChar { it.uppercase() }} at $hospitalName" else "Pending...",
            if (isAdmitted) StepStatus.COMPLETED else StepStatus.PENDING,
            Screen.AdmissionStatus.createRoute(accidentId)
        )
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Emergency In Progress",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        if (!navController.popBackStack()) {
                            navController.navigate(Screen.Dashboard.route)
                        }
                    }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BrandPurplePrimary)
            )
        },
        bottomBar = { BottomNavigationBar(navController = navController) },
        containerColor = CanvasBackground
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            // Incident Reference Banner
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderGrey),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = accidentId,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextPrimary
                    )

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = EmergencyRedLight
                    ) {
                        Text(
                            text = "High",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = EmergencyRed,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 8-Step Vertical Timeline
            steps.forEachIndexed { index, step ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = step.routeOnClick != null) {
                            step.routeOnClick?.let { navController.navigate(it) }
                        }
                ) {
                    // Left Timeline Column (Icon + Vertical Connector Line)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.width(36.dp)
                    ) {
                        when (step.status) {
                            StepStatus.COMPLETED -> {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(ActiveGreen),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                            StepStatus.IN_PROGRESS -> {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(BrandPurplePrimary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(Color.White)
                                    )
                                }
                            }
                            StepStatus.PENDING -> {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFE5E7EB)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(Color.White)
                                    )
                                }
                            }
                        }

                        if (index < steps.size - 1) {
                            Box(
                                modifier = Modifier
                                    .width(2.dp)
                                    .height(36.dp)
                                    .background(
                                        if (step.status == StepStatus.COMPLETED) ActiveGreen else Color(0xFFE5E7EB)
                                    )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    // Step Details
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(bottom = if (index < steps.size - 1) 24.dp else 0.dp)
                    ) {
                        Text(
                            text = step.title,
                            fontSize = 15.sp,
                            fontWeight = if (step.status == StepStatus.IN_PROGRESS) FontWeight.Bold else FontWeight.SemiBold,
                            color = if (step.status == StepStatus.PENDING) TextMuted else TextPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = step.subtitle,
                            fontSize = 12.sp,
                            color = when (step.status) {
                                StepStatus.COMPLETED -> TextSecondary
                                StepStatus.IN_PROGRESS -> BrandPurplePrimary
                                StepStatus.PENDING -> TextMuted
                            }
                        )
                    }

                    if (step.routeOnClick != null) {
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = "Inspect",
                            tint = TextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Bottom Action Button: "Emergency Call (Live)"
            Button(
                onClick = {
                    navController.navigate(Screen.ActiveCallTransition.createRoute(1, "Emergency Center"))
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BrandPurplePrimary)
            ) {
                Icon(
                    imageVector = Icons.Default.Call,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Emergency Call (Live)",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

