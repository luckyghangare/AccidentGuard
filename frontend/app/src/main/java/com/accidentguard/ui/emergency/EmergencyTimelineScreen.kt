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
import com.accidentguard.ui.components.BottomNavigationBar
import com.accidentguard.ui.navigation.Screen
import com.accidentguard.ui.theme.*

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
    val steps = listOf(
        TimelineStep("Accident Detected", "10:24 AM", StepStatus.COMPLETED),
        TimelineStep("Emergency Alert Sent", "10:24 AM", StepStatus.COMPLETED),
        TimelineStep("Hospitals Notified", "10:25 AM", StepStatus.IN_PROGRESS, Screen.HospitalResponse.createRoute(accidentId)),
        TimelineStep("Hospital Response", "Waiting for acceptance...", StepStatus.PENDING, Screen.HospitalResponse.createRoute(accidentId)),
        TimelineStep("Ambulance Dispatched", "Pending...", StepStatus.PENDING, Screen.AmbulanceTracking.createRoute(accidentId)),
        TimelineStep("En Route", "Pending...", StepStatus.PENDING, Screen.AmbulanceTracking.createRoute(accidentId)),
        TimelineStep("Arrived at Hospital", "Pending...", StepStatus.PENDING, Screen.AdmissionStatus.createRoute(accidentId)),
        TimelineStep("Admission", "Pending...", StepStatus.PENDING, Screen.AdmissionStatus.createRoute(accidentId))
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

