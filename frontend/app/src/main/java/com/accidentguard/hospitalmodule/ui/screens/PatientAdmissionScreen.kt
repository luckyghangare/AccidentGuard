package com.accidentguard.hospitalmodule.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.MedicalServices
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.accidentguard.hospitalmodule.models.AdmissionPriority
import com.accidentguard.hospitalmodule.models.EmergencyAlert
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PatientAdmissionScreen(
    initialEmergencyId: String?,
    emergencies: List<EmergencyAlert>,
    isActionLoading: Boolean,
    onBack: () -> Unit,
    onSaveAdmission: (
        emergencyId: String,
        patientName: String,
        contactPhone: String,
        contactEmail: String,
        vehicleInfo: String,
        injuryDescription: String,
        medicalCondition: String,
        admissionPriority: AdmissionPriority,
        admissionDateTime: String,
        notes: String,
        onDone: (Result<String>) -> Unit
    ) -> Unit,
    onNavigateToAdmissions: () -> Unit
) {
    val emergencyIds = remember(emergencies) {
        emergencies.map { it.id }
    }
    val defaultDateTime = remember {
        SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date())
    }

    var selectedEmergencyId by remember(initialEmergencyId, emergencyIds) {
        mutableStateOf(
            when {
                !initialEmergencyId.isNullOrBlank() -> initialEmergencyId
                emergencyIds.isNotEmpty() -> emergencyIds.first()
                else -> ""
            }
        )
    }

    val matchedEmergency = emergencies.find { it.id == selectedEmergencyId }

    var patientName by remember(matchedEmergency?.victimName) {
        mutableStateOf(matchedEmergency?.victimName?.takeIf { it != "Unknown Driver" } ?: "")
    }
    var contactPhone by remember(matchedEmergency?.victimPhone) {
        mutableStateOf(matchedEmergency?.victimPhone?.takeIf { it != "N/A" } ?: "")
    }
    var contactEmail by remember(matchedEmergency?.victimEmail) {
        mutableStateOf(matchedEmergency?.victimEmail?.takeIf { it != "N/A" } ?: "")
    }
    var injuryDescription by remember { mutableStateOf("") }
    var medicalCondition by remember(matchedEmergency?.severity) {
        mutableStateOf(matchedEmergency?.severity?.label?.let { "$it Trauma" } ?: "")
    }
    var admissionPriority by remember { mutableStateOf(AdmissionPriority.URGENT) }
    var admissionDateTime by remember { mutableStateOf(defaultDateTime) }
    var notes by remember { mutableStateOf("") }

    var emergencyExpanded by remember { mutableStateOf(false) }
    var priorityExpanded by remember { mutableStateOf(false) }

    var emergencyError by remember { mutableStateOf<String?>(null) }
    var nameError by remember { mutableStateOf<String?>(null) }
    var injuryError by remember { mutableStateOf<String?>(null) }
    var apiError by remember { mutableStateOf<String?>(null) }
    var showSuccessDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = HealthcareBackground,
        topBar = {
            HospitalGradientTopBar(
                title = "Patient Admission",
                subtitle = "Clinical Intake & Registration",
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
            // Section 1: Patient Information
            SectionCard(title = "1. Patient Information", icon = Icons.Rounded.Person) {
                OutlinedTextField(
                    value = patientName,
                    onValueChange = {
                        patientName = it
                        nameError = null
                    },
                    label = { Text("Patient Name *") },
                    placeholder = { Text("Full patient name") },
                    leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null, tint = MedicalBlue) },
                    singleLine = true,
                    isError = nameError != null,
                    supportingText = nameError?.let { err -> { Text(err, color = EmergencyRed) } },
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    shape = RoundedCornerShape(12.dp),
                    colors = admissionFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = contactPhone,
                    onValueChange = { contactPhone = it },
                    label = { Text("Contact Phone") },
                    placeholder = { Text("Phone number from emergency record") },
                    leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null, tint = MedicalBlue) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    shape = RoundedCornerShape(12.dp),
                    colors = admissionFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = contactEmail,
                    onValueChange = { contactEmail = it },
                    label = { Text("Contact Email") },
                    placeholder = { Text("Email from emergency record") },
                    leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null, tint = MedicalBlue) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    shape = RoundedCornerShape(12.dp),
                    colors = admissionFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Section 2: Emergency Information
            SectionCard(title = "2. Emergency Information", icon = Icons.Rounded.Assignment) {
                ExposedDropdownMenuBox(
                    expanded = emergencyExpanded,
                    onExpandedChange = {
                        if (emergencyIds.isNotEmpty()) emergencyExpanded = !emergencyExpanded
                    }
                ) {
                    OutlinedTextField(
                        value = selectedEmergencyId.ifBlank { "No active emergencies" },
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Emergency ID *") },
                        isError = emergencyError != null,
                        supportingText = emergencyError?.let { err -> { Text(err, color = EmergencyRed) } },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = emergencyExpanded) },
                        shape = RoundedCornerShape(12.dp),
                        colors = admissionFieldColors(),
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = emergencyExpanded,
                        onDismissRequest = { emergencyExpanded = false }
                    ) {
                        emergencyIds.forEach { id ->
                            DropdownMenuItem(
                                text = { Text(id) },
                                onClick = {
                                    selectedEmergencyId = id
                                    emergencyError = null
                                    emergencyExpanded = false
                                }
                            )
                        }
                    }
                }

                if (matchedEmergency != null) {
                    Text(
                        text = "Accident Details: ${matchedEmergency.location} • Impact ${matchedEmergency.impactG}G • Vehicle: ${matchedEmergency.vehicleName ?: "N/A"} (${matchedEmergency.vehicleNumber ?: "N/A"})",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }
            }

            // Section 3: Medical Details
            SectionCard(title = "3. Medical Details", icon = Icons.Rounded.MedicalServices) {
                OutlinedTextField(
                    value = injuryDescription,
                    onValueChange = {
                        injuryDescription = it
                        injuryError = null
                    },
                    label = { Text("Injury Description *") },
                    placeholder = { Text("Describe injuries observed at intake") },
                    isError = injuryError != null,
                    supportingText = injuryError?.let { err -> { Text(err, color = EmergencyRed) } },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(12.dp),
                    colors = admissionFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = medicalCondition,
                    onValueChange = { medicalCondition = it },
                    label = { Text("Medical Condition") },
                    placeholder = { Text("e.g. Stable, Trauma observation") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = admissionFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Section 4: Admission Details
            SectionCard(title = "4. Admission Details", icon = Icons.Rounded.LocalHospital) {
                ExposedDropdownMenuBox(
                    expanded = priorityExpanded,
                    onExpandedChange = { priorityExpanded = !priorityExpanded }
                ) {
                    OutlinedTextField(
                        value = admissionPriority.label,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Admission Priority *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = priorityExpanded) },
                        shape = RoundedCornerShape(12.dp),
                        colors = admissionFieldColors(),
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = priorityExpanded,
                        onDismissRequest = { priorityExpanded = false }
                    ) {
                        AdmissionPriority.entries.forEach { priority ->
                            DropdownMenuItem(
                                text = { Text(priority.label) },
                                onClick = {
                                    admissionPriority = priority
                                    priorityExpanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = admissionDateTime,
                    onValueChange = { admissionDateTime = it },
                    label = { Text("Admission Date & Time") },
                    leadingIcon = { Icon(Icons.Rounded.CalendarToday, contentDescription = null, tint = MedicalBlue) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = admissionFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Section 5: Hospital Notes
            SectionCard(title = "5. Hospital Notes", icon = Icons.Rounded.Description) {
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Clinical & Ward Notes") },
                    placeholder = { Text("Enter ward assignment, diagnostics, or physician notes...") },
                    minLines = 3,
                    maxLines = 5,
                    shape = RoundedCornerShape(12.dp),
                    colors = admissionFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (apiError != null) {
                Text(
                    text = apiError ?: "",
                    color = EmergencyRed,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }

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
                    text = if (isActionLoading) "Saving..." else "Save Patient",
                    enabled = !isActionLoading,
                    onClick = {
                        var valid = true
                        if (selectedEmergencyId.isBlank()) {
                            emergencyError = "Select a valid emergency ID"
                            valid = false
                        }
                        if (patientName.isBlank()) {
                            nameError = "Patient name is required"
                            valid = false
                        }
                        if (injuryDescription.isBlank()) {
                            injuryError = "Injury description is required"
                            valid = false
                        }
                        if (valid) {
                            apiError = null
                            val veh = matchedEmergency?.let {
                                "${it.vehicleName ?: "Vehicle"} (${it.vehicleNumber ?: "N/A"})"
                            } ?: "N/A"
                            onSaveAdmission(
                                selectedEmergencyId,
                                patientName,
                                contactPhone,
                                contactEmail,
                                veh,
                                injuryDescription,
                                medicalCondition,
                                admissionPriority,
                                admissionDateTime,
                                notes
                            ) { result ->
                                result.onSuccess {
                                    showSuccessDialog = true
                                }.onFailure { err ->
                                    apiError = err.message ?: "Admission API request failed"
                                }
                            }
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
        }
    }

    if (showSuccessDialog) {
        AlertDialog(
            onDismissRequest = {
                showSuccessDialog = false
                onNavigateToAdmissions()
            },
            containerColor = White,
            icon = {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = SuccessGreen
                )
            },
            title = { Text("Patient Admitted", fontWeight = FontWeight.Bold, color = DeepNavy) },
            text = {
                Text(
                    text = "${patientName.trim()} has been admitted for $selectedEmergencyId (${admissionPriority.label}).",
                    fontSize = 14.sp,
                    color = TextSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showSuccessDialog = false
                    onNavigateToAdmissions()
                }) {
                    Text("View Admissions", color = MedicalBlue, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun SectionCard(
    title: String,
    icon: ImageVector,
    content: @Composable () -> Unit
) {
    HospitalCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MedicalBlue,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = DeepNavy
                )
            }
            content()
        }
    }
}

@Composable
private fun admissionFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = MedicalBlue,
    unfocusedBorderColor = CardBorder,
    focusedLabelColor = MedicalBlue,
    focusedContainerColor = White,
    unfocusedContainerColor = White
)
