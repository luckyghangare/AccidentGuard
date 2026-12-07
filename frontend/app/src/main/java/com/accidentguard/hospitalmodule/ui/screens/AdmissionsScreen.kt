package com.accidentguard.hospitalmodule.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.accidentguard.hospitalmodule.data.HospitalUiState
import com.accidentguard.hospitalmodule.models.AdmissionStatus
import com.accidentguard.hospitalmodule.models.PatientAdmission
import com.accidentguard.hospitalmodule.theme.BackgroundColor
import com.accidentguard.hospitalmodule.theme.CardBorder
import com.accidentguard.hospitalmodule.theme.DividerColor
import com.accidentguard.hospitalmodule.theme.PrimaryPurple
import com.accidentguard.hospitalmodule.theme.TextMuted
import com.accidentguard.hospitalmodule.theme.TextPrimary
import com.accidentguard.hospitalmodule.theme.TextSecondary
import com.accidentguard.hospitalmodule.theme.White
import com.accidentguard.hospitalmodule.ui.components.AdmissionStatusBadge
import com.accidentguard.hospitalmodule.ui.components.EmptyStateCard
import com.accidentguard.hospitalmodule.ui.components.FilterTabItem
import com.accidentguard.hospitalmodule.ui.components.HospitalCard
import com.accidentguard.hospitalmodule.ui.components.HospitalGradientTopBar
import com.accidentguard.hospitalmodule.ui.components.SegmentedFilterRow

@Composable
fun AdmissionsScreen(
    uiState: HospitalUiState,
    onBack: () -> Unit,
    onNewAdmission: () -> Unit,
    onToggleStatus: (String) -> Unit,
    onOpenEmergency: (String) -> Unit
) {
    var selectedTab by remember { mutableStateOf("All") }
    var searchVisible by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedPatient by remember { mutableStateOf<PatientAdmission?>(null) }

    val allCount = uiState.admissions.size
    val admittedCount = uiState.admissions.count { it.admissionStatus == AdmissionStatus.ADMITTED }
    val dischargedCount = uiState.admissions.count { it.admissionStatus == AdmissionStatus.DISCHARGED }

    val filtered = remember(uiState.admissions, selectedTab, searchQuery) {
        uiState.admissions.filter { patient ->
            val matchesTab = when (selectedTab) {
                "Admitted" -> patient.admissionStatus == AdmissionStatus.ADMITTED
                "Discharged" -> patient.admissionStatus == AdmissionStatus.DISCHARGED
                else -> true
            }
            val q = searchQuery.trim()
            val matchesQuery = q.isEmpty() ||
                patient.patientName.contains(q, ignoreCase = true) ||
                patient.emergencyId.contains(q, ignoreCase = true) ||
                patient.injuryInfo.contains(q, ignoreCase = true)
            matchesTab && matchesQuery
        }
    }

    Scaffold(
        containerColor = BackgroundColor,
        topBar = {
            HospitalGradientTopBar(
                title = "Admissions",
                onNavigationClick = onBack,
                actions = {
                    IconButton(onClick = {
                        searchVisible = !searchVisible
                        if (!searchVisible) searchQuery = ""
                    }) {
                        Icon(
                            imageVector = if (searchVisible) Icons.Filled.Close else Icons.Filled.Search,
                            contentDescription = "Search admissions",
                            tint = White
                        )
                    }
                    IconButton(onClick = onNewAdmission) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = "Admit Patient",
                            tint = White
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNewAdmission,
                containerColor = PrimaryPurple,
                contentColor = White,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Admit Patient", fontWeight = FontWeight.SemiBold) }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (searchVisible) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search patient name, emergency ID...") },
                    leadingIcon = {
                        Icon(Icons.Filled.Search, contentDescription = null, tint = PrimaryPurple)
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryPurple,
                        unfocusedBorderColor = CardBorder,
                        focusedContainerColor = White,
                        unfocusedContainerColor = White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 12.dp)
                )
            }

            SegmentedFilterRow(
                tabs = listOf(
                    FilterTabItem("All", "All ($allCount)"),
                    FilterTabItem("Admitted", "Admitted ($admittedCount)"),
                    FilterTabItem("Discharged", "Discharged ($dischargedCount)")
                ),
                selectedKey = selectedTab,
                onSelect = { selectedTab = it }
            )

            if (filtered.isEmpty()) {
                Box(modifier = Modifier.padding(16.dp)) {
                    EmptyStateCard(
                        icon = Icons.Filled.Hotel,
                        title = "No patient records",
                        subtitle = "No patients found under the selected filter."
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 84.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filtered, key = { it.id }) { patient ->
                        PatientAdmissionCard(
                            patient = patient,
                            onClick = { selectedPatient = patient }
                        )
                    }
                }
            }
        }
    }

    selectedPatient?.let { current ->
        val latest = uiState.admissions.find { it.id == current.id } ?: current
        AlertDialog(
            onDismissRequest = { selectedPatient = null },
            containerColor = White,
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${latest.patientName} (${latest.age})",
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        fontSize = 18.sp
                    )
                    AdmissionStatusBadge(status = latest.admissionStatus)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PatientDetailRow("Emergency ID", latest.emergencyId)
                    PatientDetailRow("Gender", latest.gender)
                    PatientDetailRow("Injury", latest.injuryInfo)
                    PatientDetailRow("Admission Type", latest.admissionType.label)
                    PatientDetailRow("Admitted At", latest.admissionDateTime)
                    if (latest.notes.isNotBlank()) {
                        HorizontalDivider(color = DividerColor)
                        Text(
                            text = "Clinical Notes",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = TextPrimary
                        )
                        Text(
                            text = latest.notes,
                            fontSize = 13.sp,
                            color = TextSecondary
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onToggleStatus(latest.id)
                    selectedPatient = null
                }) {
                    Text(
                        text = if (latest.admissionStatus == AdmissionStatus.ADMITTED) {
                            "Mark Discharged"
                        } else {
                            "Re-admit Patient"
                        },
                        color = PrimaryPurple,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = {
                        selectedPatient = null
                        onOpenEmergency(latest.emergencyId)
                    }) {
                        Text("View Emergency", color = TextSecondary)
                    }
                    TextButton(onClick = { selectedPatient = null }) {
                        Text("Close", color = TextSecondary)
                    }
                }
            }
        )
    }
}

@Composable
private fun PatientDetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, fontSize = 13.sp, color = TextMuted)
        Text(text = value, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
    }
}

@Composable
private fun PatientAdmissionCard(
    patient: PatientAdmission,
    onClick: () -> Unit
) {
    HospitalCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${patient.patientName} (${patient.age})",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "${patient.emergencyId}  â€¢  ${patient.injuryInfo}",
                    fontSize = 13.sp,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = patient.admissionDateTime,
                    fontSize = 12.sp,
                    color = TextMuted
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            AdmissionStatusBadge(status = patient.admissionStatus)

            Spacer(modifier = Modifier.width(4.dp))

            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "Patient Details",
                tint = TextSecondary
            )
        }
    }
}
