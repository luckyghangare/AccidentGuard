package com.accidentguard.hospitalmodule.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.accidentguard.hospitalmodule.models.Ambulance
import com.accidentguard.hospitalmodule.models.AmbulanceStatus
import com.accidentguard.hospitalmodule.models.EmergencyAlert
import com.accidentguard.hospitalmodule.theme.CardBorder
import com.accidentguard.hospitalmodule.theme.DeepNavy
import com.accidentguard.hospitalmodule.theme.EmergencyRed
import com.accidentguard.hospitalmodule.theme.HealthcareBackground
import com.accidentguard.hospitalmodule.theme.MedicalBlue
import com.accidentguard.hospitalmodule.theme.MedicalBlueLight
import com.accidentguard.hospitalmodule.theme.TextPrimary
import com.accidentguard.hospitalmodule.theme.TextSecondary
import com.accidentguard.hospitalmodule.theme.White
import com.accidentguard.hospitalmodule.ui.components.AmbulanceStatusBadge
import com.accidentguard.hospitalmodule.ui.components.EmptyStateCard
import com.accidentguard.hospitalmodule.ui.components.HospitalCard
import com.accidentguard.hospitalmodule.ui.components.HospitalGradientTopBar
import com.accidentguard.hospitalmodule.ui.components.PurpleGradientButton
import com.accidentguard.hospitalmodule.ui.components.SeverityBadge

@Composable
fun DispatchAmbulanceScreen(
    emergency: EmergencyAlert?,
    ambulances: List<Ambulance>,
    isActionLoading: Boolean,
    onBack: () -> Unit,
    onDispatch: (emergencyId: String, ambulanceId: String, onDone: (Result<String>) -> Unit) -> Unit,
    onDispatchSuccessNavigate: (String) -> Unit
) {
    val availableAmbulances = remember(ambulances) {
        ambulances.filter { it.status == AmbulanceStatus.AVAILABLE }
    }
    var selectedAmbulanceId by remember(availableAmbulances) {
        mutableStateOf(availableAmbulances.firstOrNull()?.id)
    }
    var showConfirmDialog by remember { mutableStateOf(false) }
    var dispatchError by remember { mutableStateOf<String?>(null) }

    val selectedAmbulance = availableAmbulances.find { it.id == selectedAmbulanceId }
    val emergencyId = emergency?.id ?: ""

    Scaffold(
        containerColor = HealthcareBackground,
        topBar = {
            HospitalGradientTopBar(
                title = "Dispatch Ambulance",
                subtitle = emergencyId.ifBlank { "Assign Fleet Unit" },
                onNavigationClick = onBack
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (emergency == null) {
                Box(modifier = Modifier.padding(16.dp)) {
                    EmptyStateCard(
                        icon = Icons.Rounded.Warning,
                        title = "Emergency Not Selected",
                        subtitle = "Select an active emergency case to dispatch an ambulance."
                    )
                }
                return@Scaffold
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Emergency Information Card
                HospitalCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = emergency.id,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = DeepNavy
                            )
                            SeverityBadge(severity = emergency.severity)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.LocationOn,
                                contentDescription = null,
                                tint = EmergencyRed,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = emergency.location,
                                fontSize = 13.sp,
                                color = TextPrimary,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        if (!emergency.victimName.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Patient: ${emergency.victimName} • ${emergency.vehicleName ?: "Vehicle"}",
                                fontSize = 12.sp,
                                color = TextSecondary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Available Ambulances (${availableAmbulances.size})",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = DeepNavy
                )

                Spacer(modifier = Modifier.height(10.dp))

                if (availableAmbulances.isEmpty()) {
                    EmptyStateCard(
                        icon = Icons.Rounded.LocalShipping,
                        title = "No Available Ambulances",
                        subtitle = "All fleet units are currently dispatched, busy, or offline. Update fleet status to dispatch."
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(availableAmbulances, key = { it.id }) { ambulance ->
                            val selected = selectedAmbulanceId == ambulance.id
                            HospitalCard(
                                modifier = Modifier.fillMaxWidth(),
                                containerColor = if (selected) MedicalBlueLight.copy(alpha = 0.55f) else White,
                                borderColor = if (selected) MedicalBlue else CardBorder,
                                onClick = { selectedAmbulanceId = ambulance.id }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = selected,
                                        onClick = { selectedAmbulanceId = ambulance.id },
                                        colors = RadioButtonDefaults.colors(
                                            selectedColor = MedicalBlue,
                                            unselectedColor = TextSecondary
                                        )
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .background(
                                                MedicalBlueLight,
                                                RoundedCornerShape(12.dp)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.LocalShipping,
                                            contentDescription = null,
                                            tint = MedicalBlue,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = ambulance.registrationNumber,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = DeepNavy
                                        )
                                        Text(
                                            text = "${ambulance.vehicleType} • ${ambulance.driverName}",
                                            fontSize = 12.sp,
                                            color = TextSecondary
                                        )
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Rounded.Phone,
                                                contentDescription = null,
                                                tint = MedicalBlue,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = ambulance.driverPhone,
                                                fontSize = 12.sp,
                                                color = TextSecondary
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        AmbulanceStatusBadge(status = ambulance.status)
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                PurpleGradientButton(
                    text = "Confirm & Dispatch Ambulance",
                    enabled = selectedAmbulance != null && !isActionLoading,
                    leadingIcon = Icons.Rounded.LocalShipping,
                    onClick = { showConfirmDialog = true },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (isActionLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    HospitalCard {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator(color = MedicalBlue)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("Dispatching ambulance...", fontWeight = FontWeight.SemiBold, color = DeepNavy)
                        }
                    }
                }
            }
        }
    }

    if (showConfirmDialog && selectedAmbulance != null && emergency != null) {
        AlertDialog(
            onDismissRequest = { showConfirmDialog = false },
            containerColor = White,
            title = {
                Text(
                    text = "Confirm Emergency Dispatch",
                    fontWeight = FontWeight.Bold,
                    color = DeepNavy
                )
            },
            text = {
                Text(
                    text = "Dispatch ${selectedAmbulance.registrationNumber} (Driver: ${selectedAmbulance.driverName}) to ${emergency.id} at ${emergency.location}?",
                    fontSize = 14.sp,
                    color = TextSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showConfirmDialog = false
                    onDispatch(emergency.id, selectedAmbulance.id) { result ->
                        result.onSuccess {
                            onDispatchSuccessNavigate(emergency.id)
                        }.onFailure { err ->
                            dispatchError = err.message ?: "Dispatch request failed on server."
                        }
                    }
                }) {
                    Text("Dispatch Now", color = MedicalBlue, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }

    if (dispatchError != null) {
        AlertDialog(
            onDismissRequest = { dispatchError = null },
            containerColor = White,
            title = { Text("Dispatch Failed", fontWeight = FontWeight.Bold, color = EmergencyRed) },
            text = { Text(dispatchError ?: "Unable to dispatch ambulance.", color = TextSecondary) },
            confirmButton = {
                TextButton(onClick = { dispatchError = null }) {
                    Text("OK", color = MedicalBlue, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}
