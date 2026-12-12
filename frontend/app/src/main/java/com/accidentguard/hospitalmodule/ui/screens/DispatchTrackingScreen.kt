package com.accidentguard.hospitalmodule.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Hotel
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.LocationOff
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.accidentguard.hospitalmodule.models.DispatchRecord
import com.accidentguard.hospitalmodule.models.DispatchStep
import com.accidentguard.hospitalmodule.models.HospitalProfile
import com.accidentguard.hospitalmodule.theme.DeepNavy
import com.accidentguard.hospitalmodule.theme.HealthcareBackground
import com.accidentguard.hospitalmodule.theme.MedicalBlue
import com.accidentguard.hospitalmodule.theme.MedicalBlueLight
import com.accidentguard.hospitalmodule.theme.SuccessGreenBg
import com.accidentguard.hospitalmodule.theme.SuccessGreenText
import com.accidentguard.hospitalmodule.theme.TealAccent
import com.accidentguard.hospitalmodule.theme.TealLight
import com.accidentguard.hospitalmodule.theme.TextMuted
import com.accidentguard.hospitalmodule.theme.TextPrimary
import com.accidentguard.hospitalmodule.theme.TextSecondary
import com.accidentguard.hospitalmodule.theme.White
import com.accidentguard.hospitalmodule.ui.components.EmptyStateCard
import com.accidentguard.hospitalmodule.ui.components.HospitalBottomNavigation
import com.accidentguard.hospitalmodule.ui.components.HospitalCard
import com.accidentguard.hospitalmodule.ui.components.HospitalGradientTopBar
import com.accidentguard.hospitalmodule.ui.components.HospitalOsmMapView
import com.accidentguard.hospitalmodule.ui.components.HospitalOutlinedButton
import com.accidentguard.hospitalmodule.ui.components.PurpleGradientButton
import com.accidentguard.hospitalmodule.ui.components.StatusPillBadge
import kotlinx.coroutines.launch

@Composable
fun DispatchTrackingScreen(
    dispatchRecord: DispatchRecord?,
    hospitalProfile: HospitalProfile,
    currentRoute: String = "tracking",
    showBottomBar: Boolean = false,
    onBack: () -> Unit,
    onNavigateBottomTab: (String) -> Unit = {},
    onRefreshTracking: () -> Unit,
    onViewMap: (String) -> Unit,
    onViewTimeline: (String) -> Unit,
    onUpdateStep: (emergencyId: String, nextStep: DispatchStep) -> Unit,
    onAdmitPatient: (String) -> Unit
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var showStepDialog by remember { mutableStateOf(false) }

    val hospLat = hospitalProfile.latitude.toDoubleOrNull() ?: 21.1458
    val hospLon = hospitalProfile.longitude.toDoubleOrNull() ?: 79.0882

    Scaffold(
        containerColor = HealthcareBackground,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            HospitalGradientTopBar(
                title = "Live Ambulance Tracking",
                subtitle = dispatchRecord?.emergencyId ?: "Fleet Telemetry",
                onNavigationClick = if (showBottomBar) null else onBack,
                navigationIcon = if (showBottomBar) null else Icons.Rounded.LocalShipping,
                actions = {
                    IconButton(onClick = onRefreshTracking) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Refresh Tracking", tint = White)
                    }
                    if (dispatchRecord != null) {
                        IconButton(onClick = { onViewTimeline(dispatchRecord.emergencyId) }) {
                            Icon(Icons.Rounded.Timeline, contentDescription = "Timeline", tint = White)
                        }
                    }
                }
            )
        },
        bottomBar = {
            if (showBottomBar) {
                HospitalBottomNavigation(
                    currentRoute = currentRoute,
                    onNavigate = onNavigateBottomTab
                )
            }
        }
    ) { innerPadding ->
        if (dispatchRecord == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    EmptyStateCard(
                        icon = Icons.Rounded.LocalShipping,
                        title = "No Active Dispatch Tracking",
                        subtitle = "Dispatch an available ambulance to an emergency case to monitor live route and location updates."
                    )
                    HospitalOutlinedButton(
                        text = "Refresh Tracking",
                        onClick = onRefreshTracking,
                        leadingIcon = Icons.Rounded.Refresh,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            return@Scaffold
        }

        val hasLiveLocation = dispatchRecord.accidentLat != 0.0 || dispatchRecord.accidentLon != 0.0

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Large Live Map Section
            if (hasLiveLocation) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp)
                ) {
                    HospitalOsmMapView(
                        accidentLat = dispatchRecord.accidentLat,
                        accidentLon = dispatchRecord.accidentLon,
                        accidentTitle = "Emergency ${dispatchRecord.emergencyId}",
                        accidentSnippet = "Ambulance: ${dispatchRecord.ambulanceReg}",
                        hospitalLat = hospLat,
                        hospitalLon = hospLon,
                        hospitalTitle = hospitalProfile.name,
                        modifier = Modifier.fillMaxSize(),
                        showRoute = true,
                        interactive = true
                    )
                }
            } else {
                EmptyStateCard(
                    icon = Icons.Rounded.LocationOff,
                    title = "Live GPS Coordinates Unavailable",
                    subtitle = "Waiting for valid accident location coordinates from the device."
                )
            }

            // Ambulance, Driver & Update Info Card
            HospitalCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = dispatchRecord.emergencyId,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = DeepNavy
                            )
                            Text(
                                text = "Last sync: ${dispatchRecord.lastUpdatedLabel}",
                                fontSize = 11.sp,
                                color = TextMuted
                            )
                        }
                        StatusPillBadge(
                            text = dispatchRecord.currentStep.label,
                            backgroundColor = TealLight,
                            textColor = TealAccent
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Ambulance: ${dispatchRecord.ambulanceReg}",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = DeepNavy
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = "Driver: ${dispatchRecord.driverName}",
                                fontSize = 13.sp,
                                color = TextSecondary
                            )
                            Text(
                                text = "Phone: ${dispatchRecord.driverPhone}",
                                fontSize = 12.sp,
                                color = TextMuted
                            )
                            if (dispatchRecord.distanceKm != null || dispatchRecord.etaMinutes != null) {
                                Spacer(modifier = Modifier.height(6.dp))
                                StatusPillBadge(
                                    text = "Distance: ${dispatchRecord.distanceKm ?: "--"} km • ETA: ${dispatchRecord.etaMinutes ?: "--"} min",
                                    backgroundColor = MedicalBlueLight,
                                    textColor = MedicalBlue
                                )
                            }
                        }

                        IconButton(
                            onClick = {
                                try {
                                    context.startActivity(
                                        Intent(Intent.ACTION_DIAL, Uri.parse("tel:${dispatchRecord.driverPhone}"))
                                    )
                                } catch (_: Exception) {
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Driver phone: ${dispatchRecord.driverPhone}")
                                    }
                                }
                            },
                            modifier = Modifier
                                .size(46.dp)
                                .background(MedicalBlueLight, CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Call,
                                contentDescription = "Call Driver",
                                tint = MedicalBlue
                            )
                        }
                    }
                }
            }

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HospitalOutlinedButton(
                    text = "Full Map",
                    onClick = { onViewMap(dispatchRecord.emergencyId) },
                    leadingIcon = Icons.Rounded.Map,
                    modifier = Modifier.weight(1f)
                )
                PurpleGradientButton(
                    text = "Update Status",
                    onClick = { showStepDialog = true },
                    leadingIcon = Icons.Rounded.Refresh,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HospitalOutlinedButton(
                    text = "View Timeline",
                    onClick = { onViewTimeline(dispatchRecord.emergencyId) },
                    leadingIcon = Icons.Rounded.Timeline,
                    modifier = Modifier.weight(1f)
                )
                HospitalOutlinedButton(
                    text = "Admit Patient",
                    onClick = { onAdmitPatient(dispatchRecord.emergencyId) },
                    leadingIcon = Icons.Rounded.Hotel,
                    borderColor = TealAccent,
                    textColor = TealAccent,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }

    if (showStepDialog && dispatchRecord != null) {
        var selectedStep by remember(dispatchRecord.currentStep) {
            mutableStateOf(
                DispatchStep.entries.getOrNull(dispatchRecord.currentStep.order + 1)
                    ?: dispatchRecord.currentStep
            )
        }
        AlertDialog(
            onDismissRequest = { showStepDialog = false },
            containerColor = White,
            title = {
                Text(
                    text = "Update Tracking Status",
                    fontWeight = FontWeight.Bold,
                    color = DeepNavy
                )
            },
            text = {
                Column {
                    DispatchStep.entries.forEach { step ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selectedStep == step,
                                onClick = { selectedStep = step },
                                colors = RadioButtonDefaults.colors(selectedColor = MedicalBlue)
                            )
                            Text(
                                text = step.label,
                                fontSize = 14.sp,
                                color = TextPrimary,
                                fontWeight = if (selectedStep == step) FontWeight.SemiBold else FontWeight.Normal
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onUpdateStep(dispatchRecord.emergencyId, selectedStep)
                    showStepDialog = false
                    scope.launch {
                        snackbarHostState.showSnackbar("Tracking updated to ${selectedStep.label}")
                    }
                }) {
                    Text("Update", color = MedicalBlue, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showStepDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }
}
