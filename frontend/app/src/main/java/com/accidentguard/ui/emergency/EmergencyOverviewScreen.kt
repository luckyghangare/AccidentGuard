package com.accidentguard.ui.emergency

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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
fun EmergencyOverviewScreen(
    navController: NavController,
    onInitiateLiveCall: () -> Unit = {}
) {
    val syncViewModel: UserEmergencySyncViewModel = viewModel()
    val syncedList by syncViewModel.syncedEmergencies.collectAsState()
    val activeEmergency = syncedList.firstOrNull { it.hospitalStatus != "CANCELLED" }
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Emergency",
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
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Dual Car Collision Artwork
            Surface(
                modifier = Modifier.size(160.dp),
                shape = CircleShape,
                color = Color.White,
                shadowElevation = 4.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_crash_cars),
                        contentDescription = "Collision Graphic",
                        tint = Color.Unspecified,
                        modifier = Modifier.size(120.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (activeEmergency != null) {
                Text(
                    text = "Active Emergency: ${activeEmergency.emergencyId}",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = EmergencyRed,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = BrandPurpleLight,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Status: ${activeEmergency.hospitalStatus.replace('_', ' ')}",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = BrandPurplePrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${activeEmergency.hospitalName} • ${activeEmergency.distanceKm} km",
                            fontSize = 13.sp,
                            color = TextSecondary
                        )
                        if (!activeEmergency.ambulanceNumber.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Ambulance: ${activeEmergency.ambulanceNumber} (${activeEmergency.driverName ?: "En Route"})",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = ActiveGreen
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = { navController.navigate(Screen.EmergencyTimeline.createRoute(activeEmergency.emergencyId)) },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandPurplePrimary)
                ) {
                    Text("View Live Timeline & Tracking", fontWeight = FontWeight.Bold, color = Color.White)
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { navController.navigate(Screen.AmbulanceTracking.createRoute(activeEmergency.emergencyId)) },
                        modifier = Modifier.weight(1f).height(46.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Ambulance", fontSize = 13.sp, color = BrandPurplePrimary, fontWeight = FontWeight.SemiBold)
                    }
                    OutlinedButton(
                        onClick = { navController.navigate(Screen.AdmissionStatus.createRoute(activeEmergency.emergencyId)) },
                        modifier = Modifier.weight(1f).height(46.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Admission", fontSize = 13.sp, color = BrandPurplePrimary, fontWeight = FontWeight.SemiBold)
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
            } else {
                Text(
                    text = "No Active Emergency",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Your ride is safe. In case of an accident, you can send an emergency alert.",
                    fontSize = 14.sp,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                    lineHeight = 22.sp
                )

                Spacer(modifier = Modifier.height(48.dp))
            }

            // Action Button 1: Solid Red "Report Accident / SOS"
            Button(
                onClick = { navController.navigate(Screen.CrashAlert.route) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EmergencyRed)
            ) {
                Icon(
                    imageVector = Icons.Default.Send,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Report Accident / SOS",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Action Button 2: Purple "Emergency Call (Live)"
            OutlinedButton(
                onClick = {
                    // Navigate to Call transition or active call with session 1
                    navController.navigate(Screen.ActiveCallTransition.createRoute(1, "Emergency Center"))
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = BrandPurplePrimary
                ),
                border = androidx.compose.foundation.BorderStroke(1.5.dp, BrandPurplePrimary)
            ) {
                Icon(
                    imageVector = Icons.Default.Call,
                    contentDescription = null,
                    tint = BrandPurplePrimary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Emergency Call (Live)",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = BrandPurplePrimary
                )
            }
        }
    }
}

