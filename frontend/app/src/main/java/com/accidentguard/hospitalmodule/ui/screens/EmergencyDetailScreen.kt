package com.accidentguard.hospitalmodule.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.accidentguard.hospitalmodule.models.EmergencyAlert
import com.accidentguard.hospitalmodule.models.EmergencySeverity
import com.accidentguard.hospitalmodule.models.EmergencyStatus
import com.accidentguard.hospitalmodule.theme.BackgroundColor
import com.accidentguard.hospitalmodule.theme.DangerRed
import com.accidentguard.hospitalmodule.theme.DangerRedBg
import com.accidentguard.hospitalmodule.theme.DangerRedText
import com.accidentguard.hospitalmodule.theme.InfoBlue
import com.accidentguard.hospitalmodule.theme.LightPurple
import com.accidentguard.hospitalmodule.theme.PrimaryPurple
import com.accidentguard.hospitalmodule.theme.SuccessGreen
import com.accidentguard.hospitalmodule.theme.TextPrimary
import com.accidentguard.hospitalmodule.theme.TextSecondary
import com.accidentguard.hospitalmodule.theme.WarningOrange
import com.accidentguard.hospitalmodule.theme.White
import com.accidentguard.hospitalmodule.ui.components.EmergencyStatusBadge
import com.accidentguard.hospitalmodule.ui.components.EmptyStateCard
import com.accidentguard.hospitalmodule.ui.components.HospitalCard
import com.accidentguard.hospitalmodule.ui.components.HospitalGradientTopBar
import com.accidentguard.hospitalmodule.ui.components.HospitalOsmMapView
import com.accidentguard.hospitalmodule.ui.components.HospitalOutlinedButton
import com.accidentguard.hospitalmodule.ui.components.PurpleGradientButton
import com.accidentguard.hospitalmodule.ui.components.SeverityBadge
import kotlinx.coroutines.launch

@Composable
fun EmergencyDetailScreen(
    emergency: EmergencyAlert?,
    hospitalName: String,
    onBack: () -> Unit,
    onViewMap: (String) -> Unit,
    onAccept: (String) -> Unit,
    onReject: (String) -> Unit,
    onDispatchAmbulance: (String) -> Unit,
    onTrackDispatch: (String) -> Unit,
    onAdmitPatient: (String) -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        containerColor = BackgroundColor,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            HospitalGradientTopBar(
                title = "Emergency Detail",
                onNavigationClick = onBack
            )
        }
    ) { innerPadding ->
        if (emergency == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp)
            ) {
                EmptyStateCard(
                    icon = Icons.Filled.Warning,
                    title = "Emergency not found",
                    subtitle = "The requested emergency record could not be loaded."
                )
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header Card with ID, DateTime, Location
            HospitalCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = emergency.id,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            EmergencyStatusBadge(status = emergency.status)
                            SeverityBadge(severity = emergency.severity)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.AccessTime,
                            contentDescription = null,
                            tint = PrimaryPurple,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = emergency.dateTime,
                            fontSize = 13.sp,
                            color = TextSecondary
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.LocationOn,
                            contentDescription = null,
                            tint = DangerRed,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${emergency.location} (${emergency.landmark})",
                            fontSize = 13.sp,
                            color = TextPrimary,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            // Live OpenStreetMap Preview Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(175.dp)
            ) {
                HospitalOsmMapView(
                    accidentLat = emergency.latitude,
                    accidentLon = emergency.longitude,
                    accidentTitle = emergency.id,
                    accidentSnippet = emergency.location,
                    hospitalLat = 23.2599,
                    hospitalLon = 77.4126,
                    hospitalTitle = hospitalName,
                    modifier = Modifier.fillMaxSize(),
                    showRoute = false,
                    interactive = false
                )

                Button(
                    onClick = { onViewMap(emergency.id) },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryPurple,
                        contentColor = White
                    ),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(12.dp)
                        .height(38.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Map,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "View Map",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // Accident Details Description
            HospitalCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Accident Details",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = emergency.description,
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextSecondary
                    )
                }
            }

            // 3 Metric Stat Boxes: Victims, Vehicles, Severity
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DetailMetricTile(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Filled.Group,
                    iconColor = InfoBlue,
                    label = "Victims",
                    value = emergency.victimsCount.toString()
                )
                DetailMetricTile(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Filled.DirectionsCar,
                    iconColor = TextPrimary,
                    label = "Vehicles",
                    value = emergency.vehiclesCount.toString()
                )
                val sevColor = when (emergency.severity) {
                    EmergencySeverity.HIGH -> DangerRed
                    EmergencySeverity.MEDIUM -> WarningOrange
                    EmergencySeverity.LOW -> SuccessGreen
                }
                DetailMetricTile(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Filled.Warning,
                    iconColor = sevColor,
                    label = "Severity",
                    value = emergency.severity.label,
                    valueColor = sevColor
                )
            }

            // Rejection details card if rejected
            if (emergency.status == EmergencyStatus.REJECTED && emergency.rejectionReason != null) {
                HospitalCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = DangerRedBg,
                    borderColor = DangerRed.copy(alpha = 0.35f)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "Rejection Recorded",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = DangerRedText
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Reason: ${emergency.rejectionReason}",
                            fontSize = 13.sp,
                            color = TextPrimary
                        )
                        if (!emergency.rejectionRemarks.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Remarks: ${emergency.rejectionRemarks}",
                                fontSize = 13.sp,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            // Action Buttons based on Status
            when (emergency.status) {
                EmergencyStatus.PENDING -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        HospitalOutlinedButton(
                            text = "Reject",
                            onClick = { onReject(emergency.id) },
                            borderColor = DangerRed.copy(alpha = 0.7f),
                            textColor = DangerRed,
                            leadingIcon = Icons.Filled.Close,
                            modifier = Modifier.weight(1f)
                        )
                        PurpleGradientButton(
                            text = "Accept",
                            onClick = {
                                onAccept(emergency.id)
                                scope.launch {
                                    snackbarHostState.showSnackbar("Emergency ${emergency.id} accepted! You can now dispatch an ambulance.")
                                }
                            },
                            leadingIcon = Icons.Filled.Check,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                EmergencyStatus.ACCEPTED -> {
                    PurpleGradientButton(
                        text = "Dispatch Ambulance",
                        onClick = { onDispatchAmbulance(emergency.id) },
                        leadingIcon = Icons.Filled.LocalShipping,
                        modifier = Modifier.fillMaxWidth()
                    )
                    HospitalOutlinedButton(
                        text = "Admit Patient",
                        onClick = { onAdmitPatient(emergency.id) },
                        leadingIcon = Icons.Filled.Hotel,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                EmergencyStatus.DISPATCHED -> {
                    PurpleGradientButton(
                        text = "Track Dispatch",
                        onClick = { onTrackDispatch(emergency.id) },
                        leadingIcon = Icons.Filled.LocalShipping,
                        modifier = Modifier.fillMaxWidth()
                    )
                    HospitalOutlinedButton(
                        text = "Admit Patient",
                        onClick = { onAdmitPatient(emergency.id) },
                        leadingIcon = Icons.Filled.Hotel,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                EmergencyStatus.COMPLETED -> {
                    HospitalOutlinedButton(
                        text = "Admit Patient",
                        onClick = { onAdmitPatient(emergency.id) },
                        leadingIcon = Icons.Filled.Hotel,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                EmergencyStatus.REJECTED -> {
                    HospitalOutlinedButton(
                        text = "Back to Emergencies",
                        onClick = onBack,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun DetailMetricTile(
    icon: ImageVector,
    iconColor: Color,
    label: String,
    value: String,
    valueColor: Color = TextPrimary,
    modifier: Modifier = Modifier
) {
    HospitalCard(
        modifier = modifier,
        containerColor = White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .background(LightPurple, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = iconColor,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = label,
                fontSize = 12.sp,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = valueColor
            )
        }
    }
}
