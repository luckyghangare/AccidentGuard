package com.accidentguard.hospital.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.accidentguard.hospital.models.EmergencyAlert
import com.accidentguard.hospital.models.HospitalProfile
import com.accidentguard.hospital.theme.BackgroundColor
import com.accidentguard.hospital.theme.DangerRed
import com.accidentguard.hospital.theme.DividerColor
import com.accidentguard.hospital.theme.LightPurple
import com.accidentguard.hospital.theme.PrimaryPurple
import com.accidentguard.hospital.theme.TextPrimary
import com.accidentguard.hospital.theme.TextSecondary
import com.accidentguard.hospital.theme.White
import com.accidentguard.hospital.ui.components.HospitalCard
import com.accidentguard.hospital.ui.components.HospitalGradientTopBar
import com.accidentguard.hospital.ui.components.HospitalOutlinedButton
import com.accidentguard.hospital.ui.components.InAppMapCanvas
import com.accidentguard.hospital.ui.components.SeverityBadge

@Composable
fun AccidentLocationScreen(
    emergency: EmergencyAlert?,
    hospitalProfile: HospitalProfile,
    onBack: () -> Unit
) {
    var zoomLevel by remember { mutableFloatStateOf(1.0f) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }
    var showLocationDetails by remember { mutableStateOf(false) }

    val emergencyId = emergency?.id ?: "ACC-2025-0342"
    val distanceText = "${emergency?.distanceKm ?: 6.4} km"
    val etaText = "${emergency?.etaMinutes ?: 12} min"

    Scaffold(
        containerColor = BackgroundColor,
        topBar = {
            HospitalGradientTopBar(
                title = "Accident Location",
                onNavigationClick = onBack
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Interactive In-App Map
            InAppMapCanvas(
                accidentLabel = "Accident Site",
                hospitalLabel = hospitalProfile.name,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 128.dp),
                zoomLevel = zoomLevel,
                panOffset = panOffset,
                interactive = true,
                showRoute = true,
                onPanChange = { delta ->
                    panOffset = Offset(
                        x = (panOffset.x + delta.x).coerceIn(-280f, 280f),
                        y = (panOffset.y + delta.y).coerceIn(-280f, 280f)
                    )
                }
            )

            // Zoom & Recenter Controls
            Column(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 16.dp, bottom = 186.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = White,
                    shadowElevation = 6.dp
                ) {
                    Column {
                        IconButton(onClick = { zoomLevel = (zoomLevel + 0.25f).coerceAtMost(2.2f) }) {
                            Icon(Icons.Filled.Add, contentDescription = "Zoom in", tint = TextPrimary)
                        }
                        HorizontalDivider(color = DividerColor, modifier = Modifier.width(42.dp))
                        IconButton(onClick = { zoomLevel = (zoomLevel - 0.25f).coerceAtLeast(0.75f) }) {
                            Icon(Icons.Filled.Remove, contentDescription = "Zoom out", tint = TextPrimary)
                        }
                    }
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = White,
                    shadowElevation = 6.dp
                ) {
                    IconButton(onClick = {
                        zoomLevel = 1.0f
                        panOffset = Offset.Zero
                    }) {
                        Icon(Icons.Filled.MyLocation, contentDescription = "Recenter", tint = PrimaryPurple)
                    }
                }
            }

            // Bottom Route Summary Card
            HospitalCard(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(14.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = emergencyId,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Distance: $distanceText  |  ETA: $etaText",
                                fontSize = 14.sp,
                                color = TextSecondary,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        if (emergency != null) {
                            SeverityBadge(severity = emergency.severity)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    HospitalOutlinedButton(
                        text = "View Location Details",
                        onClick = { showLocationDetails = true },
                        leadingIcon = Icons.Filled.Info,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }

    if (showLocationDetails) {
        AlertDialog(
            onDismissRequest = { showLocationDetails = false },
            containerColor = White,
            title = {
                Text(
                    text = "Route & Location Details",
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    LocationInfoRow(
                        icon = Icons.Filled.LocationOn,
                        iconTint = DangerRed,
                        title = "Accident Site",
                        detail = "${emergency?.location ?: "Hoshangabad Road, Bhopal"}\nLandmark: ${emergency?.landmark ?: "Near Habibganj Crossing"}\nGPS: ${emergency?.latitude ?: 23.2120}, ${emergency?.longitude ?: 77.4345}"
                    )
                    HorizontalDivider(color = DividerColor)
                    LocationInfoRow(
                        icon = Icons.Filled.LocalHospital,
                        iconTint = PrimaryPurple,
                        title = hospitalProfile.name,
                        detail = "${hospitalProfile.address}\nGPS: ${hospitalProfile.latitude}, ${hospitalProfile.longitude}"
                    )
                    HorizontalDivider(color = DividerColor)
                    LocationInfoRow(
                        icon = Icons.Filled.DirectionsCar,
                        iconTint = PrimaryPurple,
                        title = "Estimated Route",
                        detail = "Distance: $distanceText • Fastest ETA: $etaText"
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showLocationDetails = false }) {
                    Text("Close", color = PrimaryPurple, fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }
}

@Composable
private fun LocationInfoRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: androidx.compose.ui.graphics.Color,
    title: String,
    detail: String
) {
    Row(verticalAlignment = Alignment.Top) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .background(LightPurple, RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(18.dp))
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(text = title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextPrimary)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = detail, fontSize = 13.sp, color = TextSecondary)
        }
    }
}
