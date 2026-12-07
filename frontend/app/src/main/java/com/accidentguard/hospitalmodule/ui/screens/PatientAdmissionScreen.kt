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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Person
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.accidentguard.hospitalmodule.models.AdmissionStatus
import com.accidentguard.hospitalmodule.models.AdmissionType
import com.accidentguard.hospitalmodule.models.EmergencyAlert
import com.accidentguard.hospitalmodule.theme.BackgroundColor
import com.accidentguard.hospitalmodule.theme.CardBorder
import com.accidentguard.hospitalmodule.theme.DangerRed
import com.accidentguard.hospitalmodule.theme.LightPurple
import com.accidentguard.hospitalmodule.theme.PrimaryPurple
import com.accidentguard.hospitalmodule.theme.SuccessGreen
import com.accidentguard.hospitalmodule.theme.TextPrimary
import com.accidentguard.hospitalmodule.theme.TextSecondary
import com.accidentguard.hospitalmodule.theme.White
import com.accidentguard.hospitalmodule.ui.components.HospitalCard
import com.accidentguard.hospitalmodule.ui.components.HospitalGradientTopBar
import com.accidentguard.hospitalmodule.ui.components.PurpleGradientButton
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PatientAdmissionScreen(
    initialEmergencyId: String?,
    initialVictimName: String? = null,
    emergencies: List<EmergencyAlert>,
    onBack: () -> Unit,
    onSaveAdmission: (
        emergencyId: String,
        patientName: String,
        age: Int,
        gender: String,
        injuryInfo: String,
        admissionDateTime: String,
        admissionType: AdmissionType,
        admissionStatus: AdmissionStatus,
        notes: String
    ) -> Unit,
    onNavigateToAdmissions: () -> Unit
) {
    val emergencyIds = remember(emergencies) {
        emergencies.map { it.id }.ifEmpty { listOf("ACC-2025-0342") }
    }
    val defaultDateTime = remember {
        SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date())
    }

    var selectedEmergencyId by remember(initialEmergencyId) {
        mutableStateOf(
            if (!initialEmergencyId.isNullOrBlank()) initialEmergencyId else emergencyIds.first()
        )
    }
    var patientName by remember(initialVictimName) { mutableStateOf(initialVictimName ?: "") }
    var ageText by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("Male") }
    var injuryInfo by remember { mutableStateOf("") }
    var admissionDateTime by remember { mutableStateOf(defaultDateTime) }
    var admissionType by remember { mutableStateOf(AdmissionType.EMERGENCY) }
    var admissionStatus by remember { mutableStateOf(AdmissionStatus.ADMITTED) }
    var notes by remember { mutableStateOf("") }

    var emergencyExpanded by remember { mutableStateOf(false) }
    var genderExpanded by remember { mutableStateOf(false) }
    var typeExpanded by remember { mutableStateOf(false) }
    var statusExpanded by remember { mutableStateOf(false) }

    var nameError by remember { mutableStateOf<String?>(null) }
    var ageError by remember { mutableStateOf<String?>(null) }
    var injuryError by remember { mutableStateOf<String?>(null) }
    var showSuccessDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = BackgroundColor,
        topBar = {
            HospitalGradientTopBar(
                title = "Patient Admission",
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
            // Emergency ID selector / display
            ExposedDropdownMenuBox(
                expanded = emergencyExpanded,
                onExpandedChange = { emergencyExpanded = !emergencyExpanded }
            ) {
                OutlinedTextField(
                    value = selectedEmergencyId,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Emergency ID") },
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
                                emergencyExpanded = false
                            }
                        )
                    }
                }
            }

            // Victim Details Live Preview Card
            HospitalCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = LightPurple.copy(alpha = 0.55f)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Victim Details",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .background(PrimaryPurple.copy(alpha = 0.16f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Person,
                                contentDescription = null,
                                tint = PrimaryPurple,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = patientName.ifBlank { "New Patient" },
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = "Age: ${ageText.ifBlank { "--" }}  |  Gender: $gender",
                                fontSize = 13.sp,
                                color = TextSecondary
                            )
                            Text(
                                text = "Injury: ${injuryInfo.ifBlank { "Pending assessment" }}",
                                fontSize = 13.sp,
                                color = PrimaryPurple,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            // Patient & Admission Information Form
            HospitalCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Admission Information",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )

                    OutlinedTextField(
                        value = patientName,
                        onValueChange = {
                            patientName = it
                            nameError = null
                        },
                        label = { Text("Patient Name *") },
                        placeholder = { Text("e.g. Rajesh Kumar") },
                        singleLine = true,
                        isError = nameError != null,
                        supportingText = nameError?.let { err -> { Text(err, color = DangerRed) } },
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                        shape = RoundedCornerShape(12.dp),
                        colors = admissionFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = ageText,
                            onValueChange = { input ->
                                if (input.all { it.isDigit() } && input.length <= 3) {
                                    ageText = input
                                    ageError = null
                                }
                            },
                            label = { Text("Age *") },
                            placeholder = { Text("28") },
                            singleLine = true,
                            isError = ageError != null,
                            supportingText = ageError?.let { err -> { Text(err, color = DangerRed) } },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(12.dp),
                            colors = admissionFieldColors(),
                            modifier = Modifier.weight(1f)
                        )

                        ExposedDropdownMenuBox(
                            expanded = genderExpanded,
                            onExpandedChange = { genderExpanded = !genderExpanded },
                            modifier = Modifier.weight(1.2f)
                        ) {
                            OutlinedTextField(
                                value = gender,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Gender *") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = genderExpanded) },
                                shape = RoundedCornerShape(12.dp),
                                colors = admissionFieldColors(),
                                modifier = Modifier
                                    .menuAnchor()
                                    .fillMaxWidth()
                            )
                            ExposedDropdownMenu(
                                expanded = genderExpanded,
                                onDismissRequest = { genderExpanded = false }
                            ) {
                                listOf("Male", "Female", "Other").forEach { option ->
                                    DropdownMenuItem(
                                        text = { Text(option) },
                                        onClick = {
                                            gender = option
                                            genderExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = injuryInfo,
                        onValueChange = {
                            injuryInfo = it
                            injuryError = null
                        },
                        label = { Text("Injury Information *") },
                        placeholder = { Text("e.g. Head injury, right leg fracture") },
                        isError = injuryError != null,
                        supportingText = injuryError?.let { err -> { Text(err, color = DangerRed) } },
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                        shape = RoundedCornerShape(12.dp),
                        colors = admissionFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = admissionDateTime,
                        onValueChange = { admissionDateTime = it },
                        label = { Text("Admission Date and Time *") },
                        leadingIcon = {
                            Icon(Icons.Filled.CalendarToday, contentDescription = null, tint = PrimaryPurple)
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = admissionFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )

                    ExposedDropdownMenuBox(
                        expanded = typeExpanded,
                        onExpandedChange = { typeExpanded = !typeExpanded }
                    ) {
                        OutlinedTextField(
                            value = admissionType.label,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Admission Type *") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = typeExpanded) },
                            shape = RoundedCornerShape(12.dp),
                            colors = admissionFieldColors(),
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = typeExpanded,
                            onDismissRequest = { typeExpanded = false }
                        ) {
                            AdmissionType.entries.forEach { type ->
                                DropdownMenuItem(
                                    text = { Text(type.label) },
                                    onClick = {
                                        admissionType = type
                                        typeExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    ExposedDropdownMenuBox(
                        expanded = statusExpanded,
                        onExpandedChange = { statusExpanded = !statusExpanded }
                    ) {
                        OutlinedTextField(
                            value = admissionStatus.label,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Admission Status *") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = statusExpanded) },
                            shape = RoundedCornerShape(12.dp),
                            colors = admissionFieldColors(),
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = statusExpanded,
                            onDismissRequest = { statusExpanded = false }
                        ) {
                            AdmissionStatus.entries.forEach { status ->
                                DropdownMenuItem(
                                    text = { Text(status.label) },
                                    onClick = {
                                        admissionStatus = status
                                        statusExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Notes (optional)") },
                        placeholder = { Text("Under observation, CT scan advised.") },
                        minLines = 2,
                        maxLines = 4,
                        shape = RoundedCornerShape(12.dp),
                        colors = admissionFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            PurpleGradientButton(
                text = "Save Admission",
                onClick = {
                    var valid = true
                    if (patientName.isBlank()) {
                        nameError = "Patient name is required"
                        valid = false
                    }
                    val parsedAge = ageText.toIntOrNull()
                    if (parsedAge == null || parsedAge !in 1..120) {
                        ageError = "Enter valid age"
                        valid = false
                    }
                    if (injuryInfo.isBlank()) {
                        injuryError = "Injury info is required"
                        valid = false
                    }
                    if (valid && parsedAge != null) {
                        onSaveAdmission(
                            selectedEmergencyId,
                            patientName,
                            parsedAge,
                            gender,
                            injuryInfo,
                            admissionDateTime,
                            admissionType,
                            admissionStatus,
                            notes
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
                onNavigateToAdmissions()
            },
            containerColor = White,
            icon = {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = SuccessGreen
                )
            },
            title = {
                Text(
                    text = "Patient Admitted",
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            },
            text = {
                Text(
                    text = "${patientName.trim()} has been saved under $selectedEmergencyId (${admissionStatus.label}).",
                    fontSize = 14.sp,
                    color = TextSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showSuccessDialog = false
                    onNavigateToAdmissions()
                }) {
                    Text("View Admissions", color = PrimaryPurple, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun admissionFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = PrimaryPurple,
    unfocusedBorderColor = CardBorder,
    focusedLabelColor = PrimaryPurple,
    focusedContainerColor = White,
    unfocusedContainerColor = White
)
