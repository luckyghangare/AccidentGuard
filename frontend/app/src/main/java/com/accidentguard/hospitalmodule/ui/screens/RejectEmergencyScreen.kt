package com.accidentguard.hospitalmodule.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import com.accidentguard.hospitalmodule.models.EmergencyAlert
import com.accidentguard.hospitalmodule.theme.CardBorder
import com.accidentguard.hospitalmodule.theme.DeepNavy
import com.accidentguard.hospitalmodule.theme.EmergencyRed
import com.accidentguard.hospitalmodule.theme.HealthcareBackground
import com.accidentguard.hospitalmodule.theme.MedicalBlue
import com.accidentguard.hospitalmodule.theme.MedicalBlueLight
import com.accidentguard.hospitalmodule.theme.TextMuted
import com.accidentguard.hospitalmodule.theme.TextPrimary
import com.accidentguard.hospitalmodule.theme.TextSecondary
import com.accidentguard.hospitalmodule.theme.White
import com.accidentguard.hospitalmodule.ui.components.HospitalCard
import com.accidentguard.hospitalmodule.ui.components.HospitalGradientTopBar
import com.accidentguard.hospitalmodule.ui.components.PurpleGradientButton
import com.accidentguard.hospitalmodule.ui.components.SeverityBadge

@Composable
fun RejectEmergencyScreen(
    emergency: EmergencyAlert?,
    onBack: () -> Unit,
    onConfirmReject: (emergencyId: String, reason: String, remarks: String) -> Unit
) {
    val reasons = listOf(
        "No available ambulance",
        "Hospital capacity full",
        "Outside service capability",
        "Other (specify)"
    )

    var selectedReason by remember { mutableStateOf(reasons.first()) }
    var remarks by remember { mutableStateOf("") }
    var remarksError by remember { mutableStateOf<String?>(null) }

    val emergencyId = emergency?.id ?: ""

    Scaffold(
        containerColor = HealthcareBackground,
        topBar = {
            HospitalGradientTopBar(
                title = "Reject Emergency",
                subtitle = emergencyId,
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
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = emergencyId.ifBlank { "Emergency Case" },
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = DeepNavy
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

            HospitalCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row {
                        Text(
                            text = "Select reason for rejection",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = DeepNavy
                        )
                        Text(
                            text = " *",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = EmergencyRed
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    reasons.forEach { reason ->
                        val isSelected = selectedReason == reason
                        HospitalCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            containerColor = if (isSelected) MedicalBlueLight.copy(alpha = 0.55f) else White,
                            borderColor = if (isSelected) MedicalBlue else CardBorder,
                            onClick = {
                                selectedReason = reason
                                remarksError = null
                            }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        selectedReason = reason
                                        remarksError = null
                                    }
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = isSelected,
                                    onClick = {
                                        selectedReason = reason
                                        remarksError = null
                                    },
                                    colors = RadioButtonDefaults.colors(
                                        selectedColor = MedicalBlue,
                                        unselectedColor = TextSecondary
                                    )
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = reason,
                                    fontSize = 14.sp,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                    color = TextPrimary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedTextField(
                        value = remarks,
                        onValueChange = {
                            if (it.length <= 200) {
                                remarks = it
                                remarksError = null
                            }
                        },
                        label = {
                            Text(
                                if (selectedReason == "Other (specify)") {
                                    "Specify rejection reason *"
                                } else {
                                    "Additional remarks (optional)"
                                }
                            )
                        },
                        placeholder = { Text("Enter clinical or operational remarks...") },
                        isError = remarksError != null,
                        supportingText = {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = remarksError ?: "",
                                    color = EmergencyRed,
                                    fontSize = 12.sp
                                )
                                Text(
                                    text = "${remarks.length}/200",
                                    color = TextMuted,
                                    fontSize = 12.sp
                                )
                            }
                        },
                        minLines = 3,
                        maxLines = 5,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MedicalBlue,
                            unfocusedBorderColor = CardBorder,
                            focusedLabelColor = MedicalBlue
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            PurpleGradientButton(
                text = "Confirm Reject",
                onClick = {
                    if (selectedReason == "Other (specify)" && remarks.isBlank()) {
                        remarksError = "Please specify a reason in remarks"
                    } else if (emergencyId.isNotBlank()) {
                        onConfirmReject(emergencyId, selectedReason, remarks)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
