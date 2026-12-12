package com.accidentguard.ui.emergency

import androidx.compose.foundation.background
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.lifecycle.viewmodel.compose.viewModel
import com.accidentguard.R
import com.accidentguard.ui.components.BottomNavigationBar
import com.accidentguard.ui.navigation.Screen
import com.accidentguard.ui.theme.*
import com.accidentguard.viewmodel.UserEmergencySyncViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdmissionStatusScreen(
    navController: NavController,
    accidentId: String = "ACC-2025-0342"
) {
    val syncViewModel: UserEmergencySyncViewModel = viewModel()
    val syncedList by syncViewModel.syncedEmergencies.collectAsState()
    val live = syncedList.find { it.emergencyId == accidentId }
        ?: syncedList.firstOrNull { it.hospitalStatus != "CANCELLED" }

    val statusLabel = when (live?.hospitalStatus?.uppercase()) {
        "ADMITTED" -> "Admitted"
        "DISCHARGED" -> "Discharged"
        "COMPLETED" -> "Care Completed"
        "DISPATCHED", "ON_THE_WAY", "ARRIVED_AT_SCENE", "ARRIVED_AT_HOSPITAL" -> "En Route to Hospital"
        "ACCEPTED" -> "Accepted by Hospital"
        "REJECTED" -> "Referred / Rejected"
        else -> "Pending Admission"
    }
    val hospitalName = live?.hospitalName ?: "City Care Hospital"
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Admission Status",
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
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Green Hero Card with Hospital Bed Icon
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderGrey),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .clip(CircleShape)
                            .background(ActiveGreenLight),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_hospital_bed),
                            contentDescription = "Admitted",
                            tint = ActiveGreen,
                            modifier = Modifier.size(44.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = statusLabel,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (statusLabel == "Admitted" || statusLabel == "Care Completed") ActiveGreen else BrandPurplePrimary
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Emergency ${live?.emergencyId ?: accidentId}\n$hospitalName",
                        fontSize = 14.sp,
                        color = TextSecondary,
                        textAlign = TextAlign.Center,
                        lineHeight = 20.sp
                    )

                    Spacer(modifier = Modifier.height(24.dp))
                    HorizontalDivider(color = BorderGrey)
                    Spacer(modifier = Modifier.height(20.dp))

                    // Detail rows with icons
                    DetailItem(
                        icon = Icons.Default.AccessTime,
                        label = "Updated At",
                        value = live?.dateTime?.ifBlank { "Just now" } ?: "10:52 AM, 12 Jan 2025"
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    DetailItem(
                        icon = Icons.Default.MeetingRoom,
                        label = "Ward / Notes",
                        value = live?.admissionNotes?.ifBlank { "Emergency Ward" } ?: "Emergency Ward"
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    DetailItem(
                        icon = Icons.Default.Group,
                        label = "Ambulance",
                        value = live?.ambulanceNumber ?: "Assigned"
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Solid Purple "View Hospital Details" Button
            Button(
                onClick = {
                    navController.navigate(Screen.HospitalResponse.createRoute(accidentId))
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BrandPurplePrimary)
            ) {
                Text(
                    text = "View Hospital Details",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Hospital Illustration Card at bottom
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = BrandPurpleLight.copy(alpha = 0.5f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_hospital_building),
                            contentDescription = "Hospital",
                            tint = BrandPurplePrimary,
                            modifier = Modifier.size(54.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Rameshwari Trauma Center",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = BrandPurpleDark
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun DetailItem(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(CanvasBackground),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = BrandPurplePrimary,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = label,
            fontSize = 14.sp,
            color = TextSecondary,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )
    }
}

