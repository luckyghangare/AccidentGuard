package com.accidentguard.hospitalmodule.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.FitScreen
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.LocationOff
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Remove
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.accidentguard.data.sync.LiveSyncHub
import com.accidentguard.hospitalmodule.models.EmergencyAlert
import com.accidentguard.hospitalmodule.models.HospitalProfile
import com.accidentguard.hospitalmodule.theme.DeepNavy
import com.accidentguard.hospitalmodule.theme.DividerColor
import com.accidentguard.hospitalmodule.theme.EmergencyRed
import com.accidentguard.hospitalmodule.theme.HealthcareBackground
import com.accidentguard.hospitalmodule.theme.MedicalBlue
import com.accidentguard.hospitalmodule.theme.MedicalBlueLight
import com.accidentguard.hospitalmodule.theme.TextPrimary
import com.accidentguard.hospitalmodule.theme.TextSecondary
import com.accidentguard.hospitalmodule.theme.White
import com.accidentguard.hospitalmodule.ui.components.EmptyStateCard
import com.accidentguard.hospitalmodule.ui.components.HospitalCard
import com.accidentguard.hospitalmodule.ui.components.HospitalGradientTopBar
import com.accidentguard.hospitalmodule.ui.components.HospitalOsmMapView
import com.accidentguard.hospitalmodule.ui.components.HospitalOutlinedButton
import com.accidentguard.hospitalmodule.ui.components.SeverityBadge
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import java.util.Locale

@Composable
fun AccidentLocationScreen(
    emergency: EmergencyAlert?,
    hospitalProfile: HospitalProfile,
    onBack: () -> Unit
) {
    var mapViewRef by remember { mutableStateOf<MapView?>(null) }
    var showLocationDetails by remember { mutableStateOf(false) }

    val hasValidCoords = emergency?.hasValidCoordinates == true
    val emergencyId = emergency?.id ?: "Incident Map"
    val accLat = emergency?.latitude ?: 0.0
    val accLon = emergency?.longitude ?: 0.0
    val hospLat = hospitalProfile.latitude.toDoubleOrNull() ?: 21.1458
    val hospLon = hospitalProfile.longitude.toDoubleOrNull() ?: 79.0882

    val liveDistanceKm = remember(accLat, accLon, hospLat, hospLon, hasValidCoords) {
        if (hasValidCoords) LiveSyncHub.calculateDistanceKm(accLat, accLon, hospLat, hospLon) else 0.0
    }
    val liveEtaMin = remember(liveDistanceKm, hasValidCoords) {
        if (hasValidCoords) LiveSyncHub.estimateEtaMinutes(liveDistanceKm) else 0
    }

    Scaffold(
        containerColor = HealthcareBackground,
        topBar = {
            HospitalGradientTopBar(
                title = "Accident Location",
                subtitle = "Live OpenStreetMap Route",
                onNavigationClick = onBack
            )
        }
    ) { innerPadding ->
        if (!hasValidCoords) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                EmptyStateCard(
                    icon = Icons.Rounded.LocationOff,
                    title = "Live Location Unavailable",
                    subtitle = "GPS coordinates for this emergency are not available yet. Please check back or refresh alerts."
                )
            }
            return@Scaffold
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            HospitalOsmMapView(
                accidentLat = accLat,
                accidentLon = accLon,
                accidentTitle = "Accident Site ($emergencyId)",
                accidentSnippet = emergency?.location ?: "Reported Impact Site",
                hospitalLat = hospLat,
                hospitalLon = hospLon,
                hospitalTitle = hospitalProfile.name,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 136.dp),
                showRoute = true,
                interactive = true,
                onMapReady = { map -> mapViewRef = map }
            )

            Column(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 16.dp, bottom = 188.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = White,
                    shadowElevation = 6.dp
                ) {
                    Column {
                        IconButton(onClick = { mapViewRef?.controller?.zoomIn() }) {
                            Icon(Icons.Rounded.Add, contentDescription = "Zoom in", tint = DeepNavy)
                        }
                        HorizontalDivider(color = DividerColor, modifier = Modifier.width(42.dp))
                        IconButton(onClick = { mapViewRef?.controller?.zoomOut() }) {
                            Icon(Icons.Rounded.Remove, contentDescription = "Zoom out", tint = DeepNavy)
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = White,
                    shadowElevation = 6.dp
                ) {
                    Column {
                        IconButton(onClick = {
                            val box = BoundingBox.fromGeoPoints(
                                listOf(GeoPoint(accLat, accLon), GeoPoint(hospLat, hospLon))
                            )
                            mapViewRef?.zoomToBoundingBox(box, true, 120)
                        }) {
                            Icon(Icons.Rounded.FitScreen, contentDescription = "Fit Route", tint = MedicalBlue)
                        }
                        HorizontalDivider(color = DividerColor, modifier = Modifier.width(42.dp))
                        IconButton(onClick = {
                            mapViewRef?.controller?.animateTo(GeoPoint(accLat, accLon))
                            mapViewRef?.controller?.setZoom(16.0)
                        }) {
                            Icon(Icons.Rounded.MyLocation, contentDescription = "Center on Accident", tint = EmergencyRed)
                        }
                    }
                }
            }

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
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = emergencyId,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = DeepNavy
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Distance: $liveDistanceKm km  •  Est. ETA: $liveEtaMin min",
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
                        leadingIcon = Icons.Rounded.Info,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }

    if (showLocationDetails && emergency != null) {
        AlertDialog(
            onDismissRequest = { showLocationDetails = false },
            containerColor = White,
            title = {
                Text(
                    text = "Live GPS & Route Details",
                    fontWeight = FontWeight.Bold,
                    color = DeepNavy
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    LocationInfoRow(
                        icon = Icons.Rounded.LocationOn,
                        iconTint = EmergencyRed,
                        title = "Accident Site",
                        detail = "${emergency.location}\nGPS: ${String.format(Locale.US, "%.5f, %.5f", accLat, accLon)}"
                    )
                    HorizontalDivider(color = DividerColor)
                    LocationInfoRow(
                        icon = Icons.Rounded.LocalHospital,
                        iconTint = MedicalBlue,
                        title = hospitalProfile.name,
                        detail = "${hospitalProfile.address.ifBlank { hospitalProfile.city }}\nGPS: ${String.format(Locale.US, "%.5f, %.5f", hospLat, hospLon)}"
                    )
                    HorizontalDivider(color = DividerColor)
                    LocationInfoRow(
                        icon = Icons.Rounded.DirectionsCar,
                        iconTint = MedicalBlue,
                        title = "Route Estimate",
                        detail = "Direct Distance: $liveDistanceKm km • Est. Arrival: $liveEtaMin min"
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showLocationDetails = false }) {
                    Text("Close", color = MedicalBlue, fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }
}

@Composable
private fun LocationInfoRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    detail: String
) {
    Row(verticalAlignment = Alignment.Top) {
        Surface(
            color = MedicalBlueLight,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.padding(top = 2.dp)
        ) {
            Box(modifier = Modifier.padding(7.dp), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.padding(0.dp))
            }
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(text = title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextPrimary)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = detail, fontSize = 13.sp, color = TextSecondary)
        }
    }
}
