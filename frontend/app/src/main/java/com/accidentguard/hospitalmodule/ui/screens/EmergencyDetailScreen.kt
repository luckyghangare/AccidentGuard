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
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Hotel
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.LocationOff
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.accidentguard.hospitalmodule.models.EmergencyAlert
import com.accidentguard.hospitalmodule.models.EmergencySeverity
import com.accidentguard.hospitalmodule.models.EmergencyStatus
import com.accidentguard.hospitalmodule.models.HospitalProfile
import com.accidentguard.hospitalmodule.theme.DeepNavy
import com.accidentguard.hospitalmodule.theme.EmergencyRed
import com.accidentguard.hospitalmodule.theme.EmergencyRedBg
import com.accidentguard.hospitalmodule.theme.EmergencyRedText
import com.accidentguard.hospitalmodule.theme.HealthcareBackground
import com.accidentguard.hospitalmodule.theme.MedicalBlue
import com.accidentguard.hospitalmodule.theme.MedicalBlueLight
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
    hospitalProfile: HospitalProfile,
    onBack: () -> Unit,
    onViewMap: (String) -> Unit,
    onViewTimeline: (String) -> Unit,
    onAccept: (String) -> Unit,
    onReject: (String) -> Unit,
    onDispatchAmbulance: (String) -> Unit,
    onTrackDispatch: (String) -> Unit,
    onAdmitPatient: (String) -> Unit
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        containerColor = HealthcareBackground,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            HospitalGradientTopBar(
                title = "Emergency Details",
                subtitle = emergency?.id,
                onNavigationClick = onBack,
                actions = {
                    if (emergency != null) {
                        IconButton(onClick = { onViewTimeline(emergency.id) }) {
                            Icon(
                                imageVector = Icons.Rounded.Timeline,
                                contentDescription = "View Timeline",
                                tint = White
                            )
                        }
                    }
                }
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
                    icon = Icons.Rounded.Warning,
                    title = "Emergency Not Found",
                    subtitle = "The requested emergency record is no longer available."
                )
            }
            return@Scaffold
        }

        val hospLat = hospitalProfile.latitude.toDoubleOrNull() ?: 21.1458
        val hospLon = hospitalProfile.longitude.toDoubleOrNull() ?: 79.0882

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header Summary Card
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
                            color = DeepNavy
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            EmergencyStatusBadge(status = emergency.status)
                            SeverityBadge(severity = emergency.severity)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.AccessTime,
                            contentDescription = null,
                            tint = MedicalBlue,
                            modifier = Modifier.size(17.dp)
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
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = EmergencyRed,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${emergency.location} • ${emergency.landmark}",
                            fontSize = 13.sp,
                            color = TextPrimary,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            // Victim & Vehicle Information Card
            HospitalCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .background(MedicalBlueLight, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = null,
                            tint = MedicalBlue,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = emergency.victimName?.ifBlank { "Reported Victim" } ?: "Reported Victim",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = DeepNavy
                        )
                        Text(
                            text = "Phone: ${emergency.victimPhone?.ifBlank { "Unavailable" } ?: "Unavailable"}",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                        Text(
                            text = "Vehicle: ${emergency.vehicleName ?: "Vehicle"} (${emergency.vehicleNumber ?: "N/A"})",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }
                    if (!emergency.victimPhone.isNullOrBlank() && emergency.victimPhone != "N/A") {
                        IconButton(
                            onClick = {
                                try {
                                    context.startActivity(
                                        Intent(Intent.ACTION_DIAL, Uri.parse("tel:${emergency.victimPhone}"))
                                    )
                                } catch (_: Exception) {
                                    scope.launch { snackbarHostState.showSnackbar("Unable to open dialer") }
                                }
                            },
                            modifier = Modifier
                                .size(42.dp)
                                .background(MedicalBlueLight, CircleShape)
                        ) {
                            Icon(Icons.Rounded.Call, contentDescription = "Call Victim", tint = MedicalBlue)
                        }
                    }
                }
            }

            // Live Map Preview or Unavailable State
            if (emergency.hasValidCoordinates) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                ) {
                    HospitalOsmMapView(
                        accidentLat = emergency.latitude,
                        accidentLon = emergency.longitude,
                        accidentTitle = emergency.id,
                        accidentSnippet = emergency.location,
                        hospitalLat = hospLat,
                        hospitalLon = hospLon,
                        hospitalTitle = hospitalProfile.name,
                        modifier = Modifier.fillMaxSize(),
                        showRoute = false,
                        interactive = false
                    )

                    Button(
                        onClick = { onViewMap(emergency.id) },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DeepNavy,
                            contentColor = White
                        ),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(12.dp)
                            .height(38.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Map,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Open Full Map",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            } else {
                EmptyStateCard(
                    icon = Icons.Rounded.LocationOff,
                    title = "GPS Coordinates Unavailable",
                    subtitle = "Live map preview will load once valid accident coordinates are received."
                )
            }

            // Accident Details Card
            HospitalCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Incident Telemetry & Notes",
                        style = MaterialTheme.typography.titleMedium,
                        color = DeepNavy
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = emergency.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }

            // 3 Stat Tiles
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DetailMetricTile(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Rounded.Group,
                    iconColor = MedicalBlue,
                    label = "Impact Force",
                    value = "${emergency.impactG}G"
                )
                DetailMetricTile(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Rounded.DirectionsCar,
                    iconColor = DeepNavy,
                    label = "Distance",
                    value = if (emergency.distanceKm > 0) "${emergency.distanceKm} km" else "--"
                )
                val sevColor = when (emergency.severity) {
                    EmergencySeverity.CRITICAL, EmergencySeverity.HIGH -> EmergencyRed
                    EmergencySeverity.MEDIUM -> WarningOrange
                    EmergencySeverity.LOW -> SuccessGreen
                }
                DetailMetricTile(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Rounded.Warning,
                    iconColor = sevColor,
                    label = "Severity",
                    value = emergency.severity.label,
                    valueColor = sevColor
                )
            }

            // Rejection summary if rejected
            if (emergency.status == EmergencyStatus.REJECTED && emergency.rejectionReason != null) {
                HospitalCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = EmergencyRedBg,
                    borderColor = EmergencyRed.copy(alpha = 0.35f)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "Rejection Recorded",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = EmergencyRedText
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "Reason: ${emergency.rejectionReason}", fontSize = 13.sp, color = TextPrimary)
                        if (!emergency.rejectionRemarks.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(text = "Remarks: ${emergency.rejectionRemarks}", fontSize = 13.sp, color = TextSecondary)
                        }
                    }
                }
            }

            // Action Buttons
            when (emergency.status) {
                EmergencyStatus.PENDING -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        HospitalOutlinedButton(
                            text = "Reject",
                            onClick = { onReject(emergency.id) },
                            borderColor = EmergencyRed,
                            textColor = EmergencyRed,
                            leadingIcon = Icons.Rounded.Close,
                            modifier = Modifier.weight(1f)
                        )
                        PurpleGradientButton(
                            text = "Accept Case",
                            onClick = {
                                onAccept(emergency.id)
                                scope.launch {
                                    snackbarHostState.showSnackbar("Emergency ${emergency.id} accepted.")
                                }
                            },
                            leadingIcon = Icons.Rounded.Check,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                EmergencyStatus.ACCEPTED -> {
                    PurpleGradientButton(
                        text = "Dispatch Ambulance",
                        onClick = { onDispatchAmbulance(emergency.id) },
                        leadingIcon = Icons.Rounded.LocalShipping,
                        modifier = Modifier.fillMaxWidth()
                    )
                    HospitalOutlinedButton(
                        text = "Admit Patient",
                        onClick = { onAdmitPatient(emergency.id) },
                        leadingIcon = Icons.Rounded.Hotel,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                EmergencyStatus.DISPATCHED -> {
                    PurpleGradientButton(
                        text = "Track Live Ambulance",
                        onClick = { onTrackDispatch(emergency.id) },
                        leadingIcon = Icons.Rounded.MyLocation,
                        modifier = Modifier.fillMaxWidth()
                    )
                    HospitalOutlinedButton(
                        text = "Admit Patient",
                        onClick = { onAdmitPatient(emergency.id) },
                        leadingIcon = Icons.Rounded.Hotel,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                EmergencyStatus.ADMITTED, EmergencyStatus.COMPLETED -> {
                    PurpleGradientButton(
                        text = "View Case Timeline",
                        onClick = { onViewTimeline(emergency.id) },
                        leadingIcon = Icons.Rounded.Timeline,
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
    valueColor: Color = DeepNavy,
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
                    .background(MedicalBlueLight, RoundedCornerShape(10.dp)),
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
            Text(text = label, fontSize = 11.sp, color = TextSecondary)
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = valueColor
            )
        }
    }
}
