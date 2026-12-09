package com.accidentguard.hospitalmodule.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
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
import com.accidentguard.hospitalmodule.theme.CardBorder
import com.accidentguard.hospitalmodule.theme.DeepNavy
import com.accidentguard.hospitalmodule.theme.EmergencyRed
import com.accidentguard.hospitalmodule.theme.HealthcareBackground
import com.accidentguard.hospitalmodule.theme.MedicalBlue
import com.accidentguard.hospitalmodule.theme.SuccessGreen
import com.accidentguard.hospitalmodule.theme.TextSecondary
import com.accidentguard.hospitalmodule.theme.White
import com.accidentguard.hospitalmodule.ui.components.HospitalCard
import com.accidentguard.hospitalmodule.ui.components.HospitalGradientTopBar
import com.accidentguard.hospitalmodule.ui.components.HospitalOutlinedButton
import com.accidentguard.hospitalmodule.ui.components.PurpleGradientButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddAmbulanceScreen(
    isActionLoading: Boolean,
    onBack: () -> Unit,
    onSaveAmbulance: (
        registrationNumber: String,
        vehicleType: String,
        driverName: String,
        driverPhone: String,
        initialStatus: AmbulanceStatus,
        onDone: (Result<String>) -> Unit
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
    var apiError by remember { mutableStateOf<String?>(null) }
    var showSuccessDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = HealthcareBackground,
        topBar = {
            HospitalGradientTopBar(
                title = "Add Ambulance",
                subtitle = "Register Fleet Unit",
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
                    Text(
                        text = "Vehicle & Driver Details",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = DeepNavy
                    )

                    OutlinedTextField(
                        value = registrationNumber,
                        onValueChange = {
                            registrationNumber = it
                            regError = null
                        },
                        label = { Text("Registration Number *") },
                        placeholder = { Text("e.g. MH31 AB 1234") },
                        leadingIcon = { Icon(Icons.Rounded.DirectionsCar, contentDescription = null, tint = MedicalBlue) },
                        singleLine = true,
                        isError = regError != null,
                        supportingText = regError?.let { err -> { Text(err, color = EmergencyRed) } },
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                        shape = RoundedCornerShape(12.dp),
                        colors = fleetFieldColors(),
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
                            colors = fleetFieldColors(),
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
                        placeholder = { Text("Enter assigned driver full name") },
                        leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null, tint = MedicalBlue) },
                        singleLine = true,
                        isError = nameError != null,
                        supportingText = nameError?.let { err -> { Text(err, color = EmergencyRed) } },
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                        shape = RoundedCornerShape(12.dp),
                        colors = fleetFieldColors(),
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
                        placeholder = { Text("10-digit mobile number") },
                        leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null, tint = MedicalBlue) },
                        singleLine = true,
                        isError = phoneError != null,
                        supportingText = phoneError?.let { err -> { Text(err, color = EmergencyRed) } },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        shape = RoundedCornerShape(12.dp),
                        colors = fleetFieldColors(),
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
                            colors = fleetFieldColors(),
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

            if (apiError != null) {
                Text(
                    text = apiError ?: "",
                    color = EmergencyRed,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HospitalOutlinedButton(
                    text = "Cancel",
                    onClick = onBack,
                    modifier = Modifier.weight(1f)
                )
                PurpleGradientButton(
                    text = if (isActionLoading) "Saving..." else "Save Unit",
                    enabled = !isActionLoading,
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
                            apiError = null
                            onSaveAmbulance(
                                registrationNumber,
                                vehicleType,
                                driverName,
                                driverPhone,
                                initialStatus
                            ) { result ->
                                result.onSuccess {
                                    showSuccessDialog = true
                                }.onFailure { err ->
                                    apiError = err.message ?: "Failed to update fleet"
                                }
                            }
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
            }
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
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = SuccessGreen
                )
            },
            title = { Text("Ambulance Saved", fontWeight = FontWeight.Bold, color = DeepNavy) },
            text = {
                Text(
                    text = "${registrationNumber.trim().uppercase()} added to hospital fleet (${initialStatus.label}).",
                    fontSize = 14.sp,
                    color = TextSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showSuccessDialog = false
                    onBack()
                }) {
                    Text("Done", color = MedicalBlue, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun fleetFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = MedicalBlue,
    unfocusedBorderColor = CardBorder,
    focusedLabelColor = MedicalBlue,
    focusedContainerColor = White,
    unfocusedContainerColor = White
)
