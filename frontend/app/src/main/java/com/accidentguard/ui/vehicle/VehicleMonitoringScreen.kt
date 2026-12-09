package com.accidentguard.ui.vehicle

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.accidentguard.ui.components.*
import com.accidentguard.ui.navigation.Screen
import com.accidentguard.ui.theme.*
import com.accidentguard.viewmodel.LocationViewModel
import com.accidentguard.viewmodel.VehicleViewModel
import java.util.Locale

@Composable
fun VehicleMonitoringScreen(
    navController: NavController,
    viewModel: VehicleViewModel
) {
    val colors = LocalUserColors.current
    val state by viewModel.uiState.collectAsState()
    val locationViewModel: LocationViewModel = viewModel()
    val locationState by locationViewModel.uiState.collectAsState()

    val (statusColor, statusDesc) = when (state.obstacleStatus) {
        "CRITICAL" -> UserCriticalRed to "Immediate obstacle within 10 cm — emergency braking advised"
        "DANGER" -> UserDangerRed to "High proximity obstacle (10–20 cm) — reduce speed"
        "WARNING" -> UserWarningOrange to "Moderate obstacle clearance (21–50 cm)"
        "SAFE" -> UserSafeGreen to "Clear forward path (>50 cm)"
        else -> UserElectricBlue to "Waiting for ESP32 ultrasonic & MPU6050 stream"
    }

    val liveLat = if (state.latitude != 0.0) state.latitude else if (locationState.isGpsEnabled) locationState.latitude else 0.0
    val liveLon = if (state.longitude != 0.0) state.longitude else if (locationState.isGpsEnabled) locationState.longitude else 0.0
    val hasCoords = liveLat != 0.0 || liveLon != 0.0

    Scaffold(
        topBar = {
            UserTopBar(
                title = "Live Vehicle Monitoring",
                subtitle = if (state.hasVehicle) "${state.vehicleName} ${if (state.vehicleNumber.isNotBlank()) "· ${state.vehicleNumber}" else ""}" else "ESP32 Telemetry & Sensors",
                onBackClick = {
                    if (!navController.popBackStack()) {
                        navController.navigate(Screen.Dashboard.route)
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.refreshOnce() }) {
                        if (state.isLoading) {
                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Refresh telemetry",
                                tint = Color.White
                            )
                        }
                    }
                }
            )
        },
        bottomBar = { UserBottomNavigation(navController = navController) },
        containerColor = colors.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (!state.hasVehicle) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = colors.warningSoftBg),
                    border = BorderStroke(1.dp, UserWarningOrange.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DirectionsCar,
                            contentDescription = null,
                            tint = UserWarningOrange,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "No Vehicle Linked",
                                color = colors.textPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Register your vehicle to receive live ESP32 and GPS telemetry.",
                                color = colors.textSecondary,
                                fontSize = 12.sp
                            )
                        }
                        TextButton(onClick = { navController.navigate(Screen.AddVehicle.route) }) {
                            Text("Add", fontWeight = FontWeight.Bold, color = UserElectricBlue)
                        }
                    }
                }
            }

            // Hero Obstacle & Speed HUD Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(UserDeepNavy, UserDarkBlue, Color(0xFF2356A0))
                            )
                        )
                        .padding(20.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MonitoringStatusIndicator(
                                label = state.obstacleStatus,
                                color = statusColor,
                                isLivePulse = state.hasTelemetry
                            )
                            Text(
                                text = "Updated: ${state.lastUpdatedText}",
                                color = Color.White.copy(alpha = 0.72f),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Column {
                                Text(
                                    text = "OBSTACLE CLEARANCE",
                                    color = UserTeal,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp
                                )
                                Row(verticalAlignment = Alignment.Bottom) {
                                    Text(
                                        text = if (state.hasTelemetry) "${state.obstacleDistanceCm.toInt()}" else "--",
                                        color = Color.White,
                                        fontSize = 44.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "cm",
                                        color = Color.White.copy(alpha = 0.78f),
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(bottom = 8.dp)
                                    )
                                }
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "SPEED",
                                    color = Color.White.copy(alpha = 0.7f),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp
                                )
                                Row(verticalAlignment = Alignment.Bottom) {
                                    Text(
                                        text = if (state.hasVehicle) "${state.vehicleSpeedKmh.toInt()}" else "--",
                                        color = Color.White,
                                        fontSize = 32.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "km/h",
                                        color = Color.White.copy(alpha = 0.75f),
                                        fontSize = 13.sp,
                                        modifier = Modifier.padding(bottom = 5.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        val progress = if (state.hasTelemetry) {
                            (state.obstacleDistanceCm / 150f).coerceIn(0.05f, 1f)
                        } else 0f

                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(999.dp)),
                            color = statusColor,
                            trackColor = Color.White.copy(alpha = 0.14f)
                        )

                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = statusDesc,
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 12.sp
                        )
                    }
                }
            }

            // Sensor Grid
            Text(
                text = "Sensor Telemetry",
                color = colors.textPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                VehicleMetricCard(
                    title = "MPU6050 Acceleration",
                    value = if (state.hasTelemetry) String.format(Locale.US, "%.2f", state.accelerationG) else "--",
                    unit = if (state.hasTelemetry) "g" else "",
                    statusLabel = state.mpuStatus.uppercase(),
                    statusColor = if (state.mpuStatus == "High Impact") UserDangerRed else UserTeal,
                    icon = Icons.Rounded.Vibration,
                    iconColor = UserTeal,
                    modifier = Modifier.weight(1f)
                )
                VehicleMetricCard(
                    title = "Gyroscope Tilt",
                    value = if (state.hasTelemetry) String.format(Locale.US, "%.2f", state.gyroscopeRadS) else "--",
                    unit = if (state.hasTelemetry) "rad/s" else "",
                    statusLabel = if (state.hasTelemetry) "ACTIVE" else "IDLE",
                    statusColor = UserElectricBlue,
                    icon = Icons.Rounded.ScreenRotation,
                    iconColor = UserElectricBlue,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                VehicleMetricCard(
                    title = "ESP32 Hardware",
                    value = state.esp32Status,
                    unit = "",
                    statusLabel = if (state.hasTelemetry) "ONLINE" else "OFFLINE",
                    statusColor = if (state.hasTelemetry) UserSafeGreen else UserWarningOrange,
                    icon = Icons.Rounded.Memory,
                    iconColor = UserElectricBlue,
                    modifier = Modifier.weight(1f)
                )
                VehicleMetricCard(
                    title = "Vehicle Battery",
                    value = if (state.hasVehicle && state.batteryPercent > 0) "${state.batteryPercent}" else "--",
                    unit = if (state.hasVehicle && state.batteryPercent > 0) "%" else "",
                    statusLabel = if (state.batteryPercent in 1..20) "LOW" else "OK",
                    statusColor = if (state.batteryPercent in 1..20) UserWarningOrange else UserSafeGreen,
                    icon = Icons.Rounded.BatteryChargingFull,
                    iconColor = UserSafeGreen,
                    modifier = Modifier.weight(1f)
                )
            }

            // GPS Coordinates Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = colors.cardSurface),
                border = BorderStroke(1.dp, colors.cardBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(UserTeal.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.GpsFixed,
                                    contentDescription = "GPS",
                                    tint = UserTeal
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Live GPS Coordinates",
                                    color = colors.textPrimary,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Module Status: ${state.gpsStatus}",
                                    color = colors.textSecondary,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        TextButton(onClick = { navController.navigate(Screen.LiveLocation.route) }) {
                            Text("Open Map", color = UserElectricBlue, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = colors.divider)
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("LATITUDE", color = colors.textMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Text(
                                text = if (hasCoords) String.format(Locale.US, "%.5f", liveLat) else "--",
                                color = colors.textPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("LONGITUDE", color = colors.textMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Text(
                                text = if (hasCoords) String.format(Locale.US, "%.5f", liveLon) else "--",
                                color = colors.textPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Button(
                onClick = { viewModel.refreshOnce() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = UserElectricBlue)
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Refresh Sensor Stream", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}
