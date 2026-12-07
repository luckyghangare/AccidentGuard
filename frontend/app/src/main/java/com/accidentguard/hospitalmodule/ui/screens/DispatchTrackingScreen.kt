package com.accidentguard.hospitalmodule.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.accidentguard.hospitalmodule.models.DispatchRecord
import com.accidentguard.hospitalmodule.models.DispatchStep
import com.accidentguard.hospitalmodule.theme.BackgroundColor
import com.accidentguard.hospitalmodule.theme.CardBorder
import com.accidentguard.hospitalmodule.theme.LightPurple
import com.accidentguard.hospitalmodule.theme.PrimaryPurple
import com.accidentguard.hospitalmodule.theme.SuccessGreen
import com.accidentguard.hospitalmodule.theme.SuccessGreenBg
import com.accidentguard.hospitalmodule.theme.SuccessGreenText
import com.accidentguard.hospitalmodule.theme.TextMuted
import com.accidentguard.hospitalmodule.theme.TextPrimary
import com.accidentguard.hospitalmodule.theme.TextSecondary
import com.accidentguard.hospitalmodule.theme.White
import com.accidentguard.hospitalmodule.ui.components.EmptyStateCard
import com.accidentguard.hospitalmodule.ui.components.HospitalCard
import com.accidentguard.hospitalmodule.ui.components.HospitalGradientTopBar
import com.accidentguard.hospitalmodule.ui.components.HospitalOutlinedButton
import com.accidentguard.hospitalmodule.ui.components.PurpleGradientButton
import com.accidentguard.hospitalmodule.ui.components.StatusPillBadge
import kotlinx.coroutines.launch

@Composable
fun DispatchTrackingScreen(
    dispatchRecord: DispatchRecord?,
    onBack: () -> Unit,
    onViewMap: (String) -> Unit,
    onUpdateStep: (emergencyId: String, nextStep: DispatchStep) -> Unit,
    onAdmitPatient: (String) -> Unit
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var showStepDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = BackgroundColor,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            HospitalGradientTopBar(
                title = "Dispatch Detail",
                onNavigationClick = onBack
            )
        }
    ) { innerPadding ->
        if (dispatchRecord == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp)
            ) {
                EmptyStateCard(
                    icon = Icons.Filled.LocalShipping,
                    title = "No active dispatch",
                    subtitle = "Accept an emergency and dispatch an ambulance to track it here."
                )
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Emergency, Ambulance & Driver Card
            HospitalCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(LightPurple, RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.LocalShipping,
                                    contentDescription = null,
                                    tint = PrimaryPurple,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = dispatchRecord.emergencyId,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        }
                        StatusPillBadge(
                            text = dispatchRecord.currentStep.label,
                            backgroundColor = SuccessGreenBg,
                            textColor = SuccessGreenText
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "Ambulance: ${dispatchRecord.ambulanceReg}",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = "Driver: ${dispatchRecord.driverName}",
                                fontSize = 14.sp,
                                color = TextSecondary
                            )
                            Text(
                                text = "Phone: ${dispatchRecord.driverPhone}",
                                fontSize = 12.sp,
                                color = TextMuted
                            )
                        }

                        IconButton(
                            onClick = {
                                try {
                                    val dialIntent = Intent(Intent.ACTION_DIAL).apply {
                                        data = Uri.parse("tel:${dispatchRecord.driverPhone}")
                                    }
                                    context.startActivity(dialIntent)
                                } catch (_: Exception) {
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Calling ${dispatchRecord.driverName} (${dispatchRecord.driverPhone})")
                                    }
                                }
                            },
                            modifier = Modifier
                                .size(46.dp)
                                .background(LightPurple, CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Call,
                                contentDescription = "Call Driver",
                                tint = PrimaryPurple
                            )
                        }
                    }
                }
            }

            // Timeline Card
            HospitalCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Dispatch Timeline",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    val steps = DispatchStep.entries
                    steps.forEachIndexed { index, step ->
                        val isCompleted = step.order < dispatchRecord.currentStep.order ||
                            (step == DispatchStep.COMPLETED && dispatchRecord.currentStep == DispatchStep.COMPLETED)
                        val isCurrent = step == dispatchRecord.currentStep &&
                            dispatchRecord.currentStep != DispatchStep.COMPLETED
                        val isLast = index == steps.lastIndex

                        val subText = when {
                            step == DispatchStep.ON_THE_WAY && (isCurrent || isCompleted) ->
                                "ETA: ${dispatchRecord.etaMinutes} min (${dispatchRecord.distanceKm} km)"
                            dispatchRecord.stepTimestamps.containsKey(step) ->
                                dispatchRecord.stepTimestamps[step]
                            else -> null
                        }

                        TimelineStepRow(
                            title = step.label,
                            subtitle = subText,
                            isCompleted = isCompleted,
                            isCurrent = isCurrent,
                            isLast = isLast
                        )
                    }
                }
            }

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HospitalOutlinedButton(
                    text = "View Map",
                    onClick = { onViewMap(dispatchRecord.emergencyId) },
                    leadingIcon = Icons.Filled.Map,
                    modifier = Modifier.weight(1f)
                )
                PurpleGradientButton(
                    text = "Update Status",
                    onClick = { showStepDialog = true },
                    leadingIcon = Icons.Filled.Refresh,
                    modifier = Modifier.weight(1f)
                )
            }

            if (dispatchRecord.currentStep.order >= DispatchStep.ARRIVED_AT_HOSPITAL.order) {
                HospitalOutlinedButton(
                    text = "Proceed to Patient Admission",
                    onClick = { onAdmitPatient(dispatchRecord.emergencyId) },
                    leadingIcon = Icons.Filled.Hotel,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    if (showStepDialog && dispatchRecord != null) {
        var selectedStep by remember(dispatchRecord.currentStep) {
            mutableStateOf(
                DispatchStep.entries.getOrNull(dispatchRecord.currentStep.order + 1)
                    ?: dispatchRecord.currentStep
            )
        }
        AlertDialog(
            onDismissRequest = { showStepDialog = false },
            containerColor = White,
            title = {
                Text(
                    text = "Update Dispatch Status",
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            },
            text = {
                Column {
                    DispatchStep.entries.forEach { step ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedStep = step }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selectedStep == step,
                                onClick = { selectedStep = step },
                                colors = RadioButtonDefaults.colors(selectedColor = PrimaryPurple)
                            )
                            Text(
                                text = step.label,
                                fontSize = 14.sp,
                                color = TextPrimary,
                                fontWeight = if (selectedStep == step) FontWeight.SemiBold else FontWeight.Normal
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onUpdateStep(dispatchRecord.emergencyId, selectedStep)
                    showStepDialog = false
                    scope.launch {
                        snackbarHostState.showSnackbar("Dispatch status updated to ${selectedStep.label}")
                    }
                }) {
                    Text("Update", color = PrimaryPurple, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showStepDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun TimelineStepRow(
    title: String,
    subtitle: String?,
    isCompleted: Boolean,
    isCurrent: Boolean,
    isLast: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(34.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .then(
                        when {
                            isCompleted -> Modifier.background(SuccessGreen, CircleShape)
                            isCurrent -> Modifier.background(PrimaryPurple, CircleShape)
                            else -> Modifier
                                .background(White, CircleShape)
                                .border(2.dp, CardBorder, CircleShape)
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isCompleted) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = null,
                        tint = White,
                        modifier = Modifier.size(15.dp)
                    )
                } else if (isCurrent) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(White, CircleShape)
                    )
                }
            }

            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(2.5.dp)
                        .fillMaxHeight()
                        .padding(vertical = 3.dp)
                        .background(if (isCompleted) SuccessGreen.copy(alpha = 0.6f) else CardBorder)
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.padding(bottom = if (isLast) 4.dp else 18.dp)) {
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = if (isCurrent || isCompleted) FontWeight.Bold else FontWeight.Medium,
                color = if (isCurrent || isCompleted) TextPrimary else TextMuted
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontSize = 13.sp,
                    color = if (isCurrent) PrimaryPurple else TextSecondary,
                    fontWeight = if (isCurrent) FontWeight.SemiBold else FontWeight.Normal
                )
            }
        }
    }
}
