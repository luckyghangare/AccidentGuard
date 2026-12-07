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
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Icon
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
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
import com.accidentguard.hospitalmodule.theme.BackgroundColor
import com.accidentguard.hospitalmodule.theme.CardBorder
import com.accidentguard.hospitalmodule.theme.LightPurple
import com.accidentguard.hospitalmodule.theme.PrimaryPurple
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
    onBack: () -> Unit,
    onDispatch: (emergencyId: String, ambulanceId: String) -> Unit
) {
    val availableAmbulances = remember(ambulances) {
        ambulances.filter { it.status == AmbulanceStatus.AVAILABLE }
    }
    var selectedAmbulanceId by remember(availableAmbulances) {
        mutableStateOf(availableAmbulances.firstOrNull()?.id)
    }

    val emergencyId = emergency?.id ?: "ACC-2025-0342"

    Scaffold(
        containerColor = BackgroundColor,
        topBar = {
            HospitalGradientTopBar(
                title = "Dispatch Ambulance",
                onNavigationClick = onBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            // Emergency Summary Header
            HospitalCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = emergencyId,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        if (emergency != null) {
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = emergency.location,
                                fontSize = 13.sp,
                                color = TextSecondary
                            )
                        }
                    }
                    if (emergency != null) {
                        SeverityBadge(severity = emergency.severity)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Select Available Ambulance",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(10.dp))

            if (availableAmbulances.isEmpty()) {
                EmptyStateCard(
                    icon = Icons.Filled.LocalShipping,
                    title = "No available ambulances",
                    subtitle = "All ambulances are currently dispatched or in maintenance."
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
                            containerColor = if (selected) LightPurple.copy(alpha = 0.45f) else White,
                            borderColor = if (selected) PrimaryPurple else CardBorder,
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
                                        selectedColor = PrimaryPurple,
                                        unselectedColor = TextSecondary
                                    )
                                )
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .background(LightPurple, RoundedCornerShape(12.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.LocalShipping,
                                        contentDescription = null,
                                        tint = PrimaryPurple,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = ambulance.registrationNumber,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "Driver: ${ambulance.driverName}",
                                        fontSize = 13.sp,
                                        color = TextSecondary
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Filled.Phone,
                                            contentDescription = null,
                                            tint = PrimaryPurple,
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
                text = "Dispatch",
                enabled = selectedAmbulanceId != null,
                leadingIcon = Icons.Filled.LocalShipping,
                onClick = {
                    val ambId = selectedAmbulanceId ?: return@PurpleGradientButton
                    onDispatch(emergencyId, ambId)
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
