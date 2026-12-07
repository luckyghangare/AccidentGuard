package com.accidentguard.ui.emergency

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.lifecycle.viewmodel.compose.viewModel
import com.accidentguard.R
import com.accidentguard.ui.components.BottomNavigationBar
import com.accidentguard.ui.navigation.Screen
import com.accidentguard.ui.theme.*
import com.accidentguard.viewmodel.UserEmergencySyncViewModel

data class HospitalItem(
    val name: String,
    val distance: String,
    val role: String?,
    val statusText: String,
    val isAccepted: Boolean,
    val isPending: Boolean
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HospitalResponseScreen(
    navController: NavController,
    accidentId: String = "ACC-2025-0342"
) {
    val syncViewModel: UserEmergencySyncViewModel = viewModel()
    val syncedList by syncViewModel.syncedEmergencies.collectAsState()
    val live = syncedList.find { it.emergencyId == accidentId }
        ?: syncedList.firstOrNull { it.hospitalStatus != "CANCELLED" }

    var selectedTab by remember { mutableStateOf(0) } // 0: Responding, 1: Nearby

    val liveHospitalItem = live?.let {
        val statusLabel = when (it.hospitalStatus.uppercase()) {
            "ACCEPTED" -> "Accepted • Preparing Dispatch"
            "DISPATCHED", "ON_THE_WAY" -> "Dispatched • ${it.ambulanceNumber ?: "Ambulance En Route"}"
            "ARRIVED_AT_SCENE" -> "Ambulance At Scene"
            "ARRIVED_AT_HOSPITAL" -> "Arrived at Hospital"
            "ADMITTED" -> "Patient Admitted"
            "DISCHARGED" -> "Patient Discharged"
            "COMPLETED" -> "Response Completed"
            "REJECTED" -> "Rejected • ${it.rejectionReason ?: "Unavailable"}"
            else -> "Pending Response"
        }
        val accepted = it.hospitalStatus.uppercase() !in setOf("PENDING", "REJECTED", "CANCELLED")
        HospitalItem(
            name = it.hospitalName,
            distance = "${it.distanceKm} km",
            role = if (accepted) "Primary Responder (Live)" else "Notified",
            statusText = statusLabel,
            isAccepted = accepted,
            isPending = it.hospitalStatus.uppercase() == "PENDING"
        )
    }

    val respondingHospitals = listOfNotNull(liveHospitalItem?.takeIf { it.isAccepted }) + listOf(
        HospitalItem(
            name = "City Care Hospital",
            distance = "4.1 km",
            role = "Backup",
            statusText = "Accepted • On Standby",
            isAccepted = true,
            isPending = false
        )
    )

    val nearbyHospitals = listOfNotNull(liveHospitalItem?.takeIf { !it.isAccepted }) + listOf(
        HospitalItem(
            name = "LifeLine Hospital",
            distance = "5.6 km",
            role = null,
            statusText = "Pending Response",
            isAccepted = false,
            isPending = true
        ),
        HospitalItem(
            name = "Apollo Emergency Center",
            distance = "6.2 km",
            role = null,
            statusText = "Notified",
            isAccepted = false,
            isPending = false
        )
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Hospital Response",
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
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            // Segmented Filter Tabs: Responding (2) | Nearby (3)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .clickable { selectedTab = 0 },
                    shape = RoundedCornerShape(22.dp),
                    color = if (selectedTab == 0) BrandPurplePrimary else Color.White,
                    border = androidx.compose.foundation.BorderStroke(1.dp, if (selectedTab == 0) BrandPurplePrimary else BorderGrey)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "Responding (${respondingHospitals.size})",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selectedTab == 0) Color.White else TextSecondary
                        )
                    }
                }

                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .clickable { selectedTab = 1 },
                    shape = RoundedCornerShape(22.dp),
                    color = if (selectedTab == 1) BrandPurplePrimary else Color.White,
                    border = androidx.compose.foundation.BorderStroke(1.dp, if (selectedTab == 1) BrandPurplePrimary else BorderGrey)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "Nearby (${nearbyHospitals.size})",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selectedTab == 1) Color.White else TextSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Hospital Cards List
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val listToShow = if (selectedTab == 0) respondingHospitals else nearbyHospitals

                items(listToShow) { hospital ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = androidx.compose.foundation.BorderStroke(1.dp, BorderGrey),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                navController.navigate(Screen.AmbulanceTracking.createRoute(accidentId))
                            }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Hospital Building Icon
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(BrandPurpleLight),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_hospital_building),
                                    contentDescription = null,
                                    tint = BrandPurplePrimary,
                                    modifier = Modifier.size(28.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = hospital.name,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = if (hospital.role != null) "${hospital.distance} • ${hospital.role}" else hospital.distance,
                                    fontSize = 12.sp,
                                    color = TextSecondary
                                )
                                Spacer(modifier = Modifier.height(6.dp))

                                // Status Pill Badge
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = when {
                                        hospital.isAccepted -> ActiveGreenLight
                                        hospital.isPending -> WarningAmberLight
                                        else -> Color(0xFFF3F4F6)
                                    }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (hospital.isAccepted) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = null,
                                                tint = ActiveGreen,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                        }
                                        Text(
                                            text = hospital.statusText,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = when {
                                                hospital.isAccepted -> ActiveGreen
                                                hospital.isPending -> Color(0xFFB45309)
                                                else -> TextSecondary
                                            }
                                        )
                                    }
                                }
                            }

                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = "Track",
                                tint = TextMuted
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Informational Footer Banner
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = BrandPurpleLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Info",
                        tint = BrandPurplePrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "The first hospital to dispatch an ambulance is your primary responder.",
                        fontSize = 12.sp,
                        color = BrandPurpleDark,
                        lineHeight = 16.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

