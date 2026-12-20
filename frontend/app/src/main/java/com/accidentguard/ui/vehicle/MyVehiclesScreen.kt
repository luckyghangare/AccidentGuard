package com.accidentguard.ui.vehicle

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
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
import com.accidentguard.R
import com.accidentguard.ui.components.MonitoringStatusIndicator
import com.accidentguard.ui.components.TelemetrySkeletonCard
import com.accidentguard.ui.components.UserBottomNavigation
import com.accidentguard.ui.components.UserTopBar
import com.accidentguard.ui.navigation.Screen
import com.accidentguard.ui.theme.*
import com.accidentguard.viewmodel.VehicleManagementViewModel

data class VehicleDisplayItem(
    val id: Long,
    val name: String,
    val vehicleNumber: String,
    val year: String,
    val fuelType: String,
    val isCar: Boolean,
    val isActive: Boolean
)

@Composable
fun MyVehiclesScreen(
    navController: NavController,
    viewModel: VehicleManagementViewModel
) {
    val colors = LocalUserColors.current
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.fetchVehicles()
    }

    val vehicles = remember(state.vehicles) {
        state.vehicles.mapIndexed { index, v ->
            VehicleDisplayItem(
                id = v.id,
                name = v.name,
                vehicleNumber = v.vehicleNumber,
                year = "—",
                fuelType = "—",
                isCar = !v.name.contains("shine", ignoreCase = true) && !v.name.contains("bike", ignoreCase = true),
                isActive = v.isActive || index == 0
            )
        }
    }

    Scaffold(
        topBar = {
            UserTopBar(
                title = "My Vehicles",
                subtitle = "${vehicles.size} registered vehicles",
                onBackClick = {
                    if (!navController.popBackStack()) {
                        navController.navigate(Screen.Dashboard.route)
                    }
                },
                actions = {
                    IconButton(onClick = { navController.navigate(Screen.AddVehicle.route) }) {
                        Icon(Icons.Rounded.Add, contentDescription = "Add Vehicle", tint = Color.White)
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate(Screen.AddVehicle.route) },
                containerColor = UserElectricBlue,
                contentColor = Color.White
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Add Vehicle")
            }
        },
        bottomBar = { UserBottomNavigation(navController = navController) },
        containerColor = colors.background
    ) { padding ->
        if (state.isLoading && vehicles.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                repeat(3) { TelemetrySkeletonCard(heightDp = 128) }
            }
        } else if (vehicles.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(CircleShape)
                        .background(colors.iconSoftBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DirectionsCar,
                        contentDescription = null,
                        tint = UserElectricBlue,
                        modifier = Modifier.size(38.dp)
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "No Vehicles Added",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Add your vehicle to pair ESP32 telemetry and crash monitoring.",
                    fontSize = 14.sp,
                    color = colors.textSecondary
                )
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = { navController.navigate(Screen.AddVehicle.route) },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = UserElectricBlue)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Add Vehicle", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 76.dp)
            ) {
                items(vehicles, key = { it.id }) { vehicle ->
                    VehicleCard(
                        vehicle = vehicle,
                        onManageSensors = { navController.navigate(Screen.VehicleMonitoring.route) }
                    )
                }
            }
        }
    }
}

@Composable
fun VehicleCard(
    vehicle: VehicleDisplayItem,
    onManageSensors: () -> Unit
) {
    val colors = LocalUserColors.current
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = colors.cardSurface),
        border = BorderStroke(1.dp, colors.cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onManageSensors() }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.iconSoftBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = if (vehicle.isCar) R.drawable.ic_shield_car else R.drawable.ic_bike),
                        contentDescription = vehicle.name,
                        tint = UserElectricBlue,
                        modifier = Modifier.size(34.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = vehicle.name,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = vehicle.vehicleNumber,
                        fontSize = 13.sp,
                        color = colors.textSecondary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (vehicle.year != "—") {
                            Text(
                                text = vehicle.year,
                                fontSize = 12.sp,
                                color = colors.textMuted
                            )
                        }
                        if (vehicle.fuelType != "—") {
                            Text(
                                text = vehicle.fuelType,
                                fontSize = 12.sp,
                                color = colors.textMuted
                            )
                        }
                    }
                }

                Icon(
                    imageVector = Icons.Rounded.MoreVert,
                    contentDescription = "Options",
                    tint = colors.textMuted,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = colors.divider)
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                MonitoringStatusIndicator(
                    label = if (vehicle.isActive) "Monitoring Active" else "Inactive",
                    color = if (vehicle.isActive) UserSafeGreen else colors.textMuted,
                    isLivePulse = vehicle.isActive
                )
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = "Manage Sensors",
                    tint = colors.textMuted
                )
            }
        }
    }
}
