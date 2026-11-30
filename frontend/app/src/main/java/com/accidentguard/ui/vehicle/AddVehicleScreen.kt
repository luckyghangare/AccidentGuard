package com.accidentguard.ui.vehicle

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.accidentguard.R
import com.accidentguard.ui.components.BottomNavigationBar
import com.accidentguard.ui.navigation.Screen
import com.accidentguard.ui.theme.*
import com.accidentguard.viewmodel.VehicleManagementViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddVehicleScreen(
    navController: NavController,
    viewModel: VehicleManagementViewModel
) {
    val context = LocalContext.current
    var selectedType by remember { mutableStateOf("Car") }
    var registrationNumber by remember { mutableStateOf("") }
    var makeModel by remember { mutableStateOf("") }
    var selectedYear by remember { mutableStateOf("2022") }
    var selectedColor by remember { mutableStateOf("White") }
    var isMonitoringEnabled by remember { mutableStateOf(true) }

    var yearExpanded by remember { mutableStateOf(false) }
    var colorExpanded by remember { mutableStateOf(false) }

    val years = listOf("2025", "2024", "2023", "2022", "2021", "2020", "2019", "2018")
    val colors = listOf("White", "Black", "Silver", "Red", "Blue", "Grey")

    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(state.successMessage) {
        state.successMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.clearMessages()
            navController.popBackStack()
        }
    }

    LaunchedEffect(state.errorMessage) {
        state.errorMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.clearMessages()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Add Vehicle",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        if (!navController.popBackStack()) {
                            navController.navigate(Screen.MyVehicles.route)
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
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            // 1. Vehicle Type Segmented Selector
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                listOf(
                    Triple("Car", Icons.Default.DirectionsCar, null),
                    Triple("Bike", null, R.drawable.ic_bike),
                    Triple("Other", Icons.Default.MoreHoriz, null)
                ).forEach { (type, iconVec, iconDraw) ->
                    val isSelected = selectedType == type
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .clickable { selectedType = type },
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) BrandPurplePrimary else Color.White,
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (isSelected) BrandPurplePrimary else BorderGrey
                        )
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            if (iconVec != null) {
                                Icon(
                                    imageVector = iconVec,
                                    contentDescription = type,
                                    tint = if (isSelected) Color.White else TextSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                            } else if (iconDraw != null) {
                                Icon(
                                    painter = painterResource(id = iconDraw),
                                    contentDescription = type,
                                    tint = if (isSelected) Color.White else TextSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = type,
                                fontSize = 13.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) Color.White else TextSecondary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 2. Registration Number Field with Scan Icon
            OutlinedTextField(
                value = registrationNumber,
                onValueChange = { registrationNumber = it.uppercase() },
                label = { Text("Registration Number *") },
                trailingIcon = {
                    IconButton(onClick = { Toast.makeText(context, "Scanning vehicle number plate...", Toast.LENGTH_SHORT).show() }) {
                        Icon(Icons.Default.QrCodeScanner, contentDescription = "Scan", tint = BrandPurplePrimary)
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BrandPurplePrimary,
                    unfocusedBorderColor = BorderGrey,
                    focusedLabelColor = BrandPurplePrimary
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 3. Make / Model Field
            OutlinedTextField(
                value = makeModel,
                onValueChange = { makeModel = it },
                label = { Text("Make / Model *") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BrandPurplePrimary,
                    unfocusedBorderColor = BorderGrey,
                    focusedLabelColor = BrandPurplePrimary
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 4. Year Selector Dropdown
            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = selectedYear,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Year *") },
                    trailingIcon = {
                        IconButton(onClick = { yearExpanded = !yearExpanded }) {
                            Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Expand Year", tint = TextMuted)
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { yearExpanded = true },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BrandPurplePrimary,
                        unfocusedBorderColor = BorderGrey,
                        focusedLabelColor = BrandPurplePrimary
                    )
                )

                DropdownMenu(
                    expanded = yearExpanded,
                    onDismissRequest = { yearExpanded = false }
                ) {
                    years.forEach { year ->
                        DropdownMenuItem(
                            text = { Text(year) },
                            onClick = {
                                selectedYear = year
                                yearExpanded = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 5. Color Selector Dropdown
            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = selectedColor,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Color") },
                    leadingIcon = {
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(
                                    when (selectedColor) {
                                        "White" -> Color(0xFFE0E0E0)
                                        "Black" -> Color.Black
                                        "Red" -> EmergencyRed
                                        "Blue" -> BrandPurplePrimary
                                        else -> Color.Gray
                                    }
                                )
                        )
                    },
                    trailingIcon = {
                        IconButton(onClick = { colorExpanded = !colorExpanded }) {
                            Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Expand Color", tint = TextMuted)
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { colorExpanded = true },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BrandPurplePrimary,
                        unfocusedBorderColor = BorderGrey,
                        focusedLabelColor = BrandPurplePrimary
                    )
                )

                DropdownMenu(
                    expanded = colorExpanded,
                    onDismissRequest = { colorExpanded = false }
                ) {
                    colors.forEach { col ->
                        DropdownMenuItem(
                            text = { Text(col) },
                            onClick = {
                                selectedColor = col
                                colorExpanded = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 6. Enable Accident Monitoring Switch
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderGrey),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Enable Accident Monitoring",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Detect accidents for this vehicle",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }

                    Switch(
                        checked = isMonitoringEnabled,
                        onCheckedChange = { isMonitoringEnabled = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = BrandPurplePrimary
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // 7. Save Vehicle Button
            Button(
                onClick = {
                    if (registrationNumber.isBlank() || makeModel.isBlank()) {
                        Toast.makeText(context, "Please enter Registration Number & Model", Toast.LENGTH_SHORT).show()
                    } else {
                        viewModel.addVehicle(makeModel, registrationNumber, "DEV-${System.currentTimeMillis() % 10000}")
                    }
                },
                enabled = !state.isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BrandPurplePrimary)
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(22.dp))
                } else {
                    Text(
                        text = "Save Vehicle",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

