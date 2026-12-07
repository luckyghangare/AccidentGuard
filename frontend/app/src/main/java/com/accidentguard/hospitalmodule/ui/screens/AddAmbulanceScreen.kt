package com.accidentguard.hospitalmodule.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.accidentguard.hospitalmodule.models.AmbulanceStatus
import com.accidentguard.hospitalmodule.theme.BackgroundColor
import com.accidentguard.hospitalmodule.theme.CardBorder
import com.accidentguard.hospitalmodule.theme.DangerRed
import com.accidentguard.hospitalmodule.theme.PrimaryPurple
import com.accidentguard.hospitalmodule.theme.SuccessGreen
import com.accidentguard.hospitalmodule.theme.TextPrimary
import com.accidentguard.hospitalmodule.theme.TextSecondary
import com.accidentguard.hospitalmodule.theme.White
import com.accidentguard.hospitalmodule.ui.components.HospitalCard
import com.accidentguard.hospitalmodule.ui.components.HospitalGradientTopBar
import com.accidentguard.hospitalmodule.ui.components.PurpleGradientButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddAmbulanceScreen(
    onBack: () -> Unit,
    onSaveAmbulance: (
        registrationNumber: String,
        vehicleType: String,
        driverName: String,
        driverPhone: String,
        initialStatus: AmbulanceStatus
    ) -> Unit
) {
    val vehicleTypes = listOf(
        "ALS (Advanced Life Support)",
        "BLS (Basic Life Support)",
        "ICU Mobile Unit",
        "First Responder Van"
    )
    val statuses = AmbulanceStatus.entries

    var registrationNumber by remember { mutableStateOf("") }
    var vehicleType by remember { mutableStateOf(vehicleTypes.first()) }
    var driverName by remember { mutableStateOf("") }
    var driverPhone by remember { mutableStateOf("") }
    var initialStatus by remember { mutableStateOf(AmbulanceStatus.AVAILABLE) }

    var vehicleTypeExpanded by remember { mutableStateOf(false) }
    var statusExpanded by remember { mutableStateOf(false) }

    var regError by remember { mutableStateOf<String?>(null) }
    var nameError by remember { mutableStateOf<String?>(null) }
    var phoneError by remember { mutableStateOf<String?>(null) }
    var showSuccessDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = BackgroundColor,
        topBar = {
            HospitalGradientTopBar(
                title = "Add Ambulance",
                onNavigationClick = onBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            HospitalCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    OutlinedTextField(
                        value = registrationNumber,
                        onValueChange = {
                            registrationNumber = it
                            regError = null
                        },
                        label = { Text("Registration Number *") },
                        placeholder = { Text("e.g. MP04 IJ 7890") },
                        singleLine = true,
                        isError = regError != null,
                        supportingText = regError?.let { err -> { Text(err, color = DangerRed) } },
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                        shape = RoundedCornerShape(12.dp),
                        colors = fieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )

                    ExposedDropdownMenuBox(
                        expanded = vehicleTypeExpanded,
                        onExpandedChange = { vehicleTypeExpanded = !vehicleTypeExpanded }
                    ) {
                        OutlinedTextField(
                            value = vehicleType,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Vehicle Type *") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = vehicleTypeExpanded) },
                            shape = RoundedCornerShape(12.dp),
                            colors = fieldColors(),
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = vehicleTypeExpanded,
                            onDismissRequest = { vehicleTypeExpanded = false }
                        ) {
                            vehicleTypes.forEach { type ->
                                DropdownMenuItem(
                                    text = { Text(type) },
                                    onClick = {
                                        vehicleType = type
                                        vehicleTypeExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = driverName,
                        onValueChange = {
                            driverName = it
                            nameError = null
                        },
                        label = { Text("Driver Name *") },
                        placeholder = { Text("e.g. Manoj Tiwari") },
                        singleLine = true,
                        isError = nameError != null,
                        supportingText = nameError?.let { err -> { Text(err, color = DangerRed) } },
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                        shape = RoundedCornerShape(12.dp),
                        colors = fieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = driverPhone,
                        onValueChange = { input ->
                            if (input.length <= 13) {
                                driverPhone = input
                                phoneError = null
                            }
                        },
                        label = { Text("Driver Phone *") },
                        placeholder = { Text("e.g. 9876543210") },
                        singleLine = true,
                        isError = phoneError != null,
                        supportingText = phoneError?.let { err -> { Text(err, color = DangerRed) } },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        shape = RoundedCornerShape(12.dp),
                        colors = fieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )

                    ExposedDropdownMenuBox(
                        expanded = statusExpanded,
                        onExpandedChange = { statusExpanded = !statusExpanded }
                    ) {
                        OutlinedTextField(
                            value = initialStatus.label,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Initial Status *") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = statusExpanded) },
                            shape = RoundedCornerShape(12.dp),
                            colors = fieldColors(),
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = statusExpanded,
                            onDismissRequest = { statusExpanded = false }
                        ) {
                            statuses.forEach { status ->
                                DropdownMenuItem(
                                    text = { Text(status.label) },
                                    onClick = {
                                        initialStatus = status
                                        statusExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            PurpleGradientButton(
                text = "Save Ambulance",
                onClick = {
                    var valid = true
                    if (registrationNumber.isBlank()) {
                        regError = "Registration number is required"
                        valid = false
                    }
                    if (driverName.isBlank()) {
                        nameError = "Driver name is required"
                        valid = false
                    }
                    val digitsOnly = driverPhone.filter { it.isDigit() }
                    if (digitsOnly.length < 10) {
                        phoneError = "Enter a valid 10-digit phone number"
                        valid = false
                    }
                    if (valid) {
                        onSaveAmbulance(
                            registrationNumber,
                            vehicleType,
                            driverName,
                            driverPhone,
                            initialStatus
                        )
                        showSuccessDialog = true
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    if (showSuccessDialog) {
        AlertDialog(
            onDismissRequest = {
                showSuccessDialog = false
                onBack()
            },
            containerColor = White,
            icon = {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = SuccessGreen,
                    modifier = Modifier.padding(top = 4.dp)
                )
            },
            title = {
                Text(
                    text = "Ambulance Added",
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            },
            text = {
                Text(
                    text = "${registrationNumber.trim().uppercase()} has been added to the hospital fleet as ${initialStatus.label}.",
                    fontSize = 14.sp,
                    color = TextSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showSuccessDialog = false
                    onBack()
                }) {
                    Text("Done", color = PrimaryPurple, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = PrimaryPurple,
    unfocusedBorderColor = CardBorder,
    focusedLabelColor = PrimaryPurple,
    focusedContainerColor = White,
    unfocusedContainerColor = White
)
