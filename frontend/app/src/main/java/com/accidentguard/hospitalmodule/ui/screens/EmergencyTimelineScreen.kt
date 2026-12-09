package com.accidentguard.hospitalmodule.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AssignmentTurnedIn
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Hotel
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.ReportProblem
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.accidentguard.hospitalmodule.models.DispatchRecord
import com.accidentguard.hospitalmodule.models.DispatchStep
import com.accidentguard.hospitalmodule.models.EmergencyAlert
import com.accidentguard.hospitalmodule.models.EmergencyStatus
import com.accidentguard.hospitalmodule.theme.DeepNavy
import com.accidentguard.hospitalmodule.theme.HealthcareBackground
import com.accidentguard.hospitalmodule.theme.TextSecondary
import com.accidentguard.hospitalmodule.ui.components.EmergencyStatusBadge
import com.accidentguard.hospitalmodule.ui.components.EmergencyTimelineItem
import com.accidentguard.hospitalmodule.ui.components.EmptyStateCard
import com.accidentguard.hospitalmodule.ui.components.HospitalCard
import com.accidentguard.hospitalmodule.ui.components.HospitalGradientTopBar
import com.accidentguard.hospitalmodule.ui.components.HospitalOutlinedButton
import com.accidentguard.hospitalmodule.ui.components.PurpleGradientButton
import com.accidentguard.hospitalmodule.ui.components.SeverityBadge

@Composable
fun HospitalEmergencyTimelineScreen(
    emergency: EmergencyAlert?,
    dispatchRecord: DispatchRecord?,
    onBack: () -> Unit,
    onOpenTracking: (String) -> Unit,
    onOpenAdmit: (String) -> Unit
) {
    Scaffold(
        containerColor = HealthcareBackground,
        topBar = {
            HospitalGradientTopBar(
                title = "Emergency Timeline",
                subtitle = emergency?.id ?: "Case Audit Log",
                onNavigationClick = onBack
            )
        }
    ) { innerPadding ->
        if (emergency == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp)
            ) {
                EmptyStateCard(
                    icon = Icons.Rounded.Timeline,
                    title = "No Case Selected",
                    subtitle = "Select an emergency from the list to inspect its complete 8-step response timeline."
                )
            }
            return@Scaffold
        }

        val currentOrder = when {
            emergency.status == EmergencyStatus.COMPLETED -> DispatchStep.COMPLETED.order
            emergency.status == EmergencyStatus.ADMITTED -> DispatchStep.ADMITTED.order
            dispatchRecord != null -> maxOf(dispatchRecord.currentStep.order, DispatchStep.DISPATCHED.order)
            emergency.status == EmergencyStatus.DISPATCHED -> DispatchStep.DISPATCHED.order
            emergency.status == EmergencyStatus.ACCEPTED -> DispatchStep.ACCEPTED.order
            else -> DispatchStep.NOTIFIED.order
        }

        val stepsMeta = listOf(
            Triple(DispatchStep.REPORTED, Icons.Rounded.ReportProblem, "Crash impact ${emergency.impactG}G • ${emergency.location}"),
            Triple(DispatchStep.NOTIFIED, Icons.Rounded.NotificationsActive, "Emergency alert delivered to hospital"),
            Triple(DispatchStep.ACCEPTED, Icons.Rounded.CheckCircle, if (currentOrder >= DispatchStep.ACCEPTED.order) "Accepted by hospital team" else "Awaiting acceptance"),
            Triple(DispatchStep.ASSIGNED, Icons.Rounded.AssignmentTurnedIn, emergency.assignedAmbulanceNumber?.let { "Unit $it (${emergency.assignedDriverName ?: "Driver"})" } ?: "Awaiting unit assignment"),
            Triple(DispatchStep.DISPATCHED, Icons.Rounded.LocalShipping, emergency.dispatchedAt?.let { "Dispatched at $it" } ?: "Pending dispatch"),
            Triple(DispatchStep.ARRIVED, Icons.Rounded.MyLocation, if (currentOrder >= DispatchStep.ARRIVED.order) "Ambulance arrived at scene/hospital" else "Pending arrival"),
            Triple(DispatchStep.ADMITTED, Icons.Rounded.Hotel, emergency.admittedAt?.let { "Admitted at $it" } ?: if (emergency.status == EmergencyStatus.ADMITTED) "Patient admitted to emergency care" else "Pending admission"),
            Triple(DispatchStep.COMPLETED, Icons.Rounded.LocalHospital, if (emergency.status == EmergencyStatus.COMPLETED) "Emergency response closed" else "Ongoing response")
        )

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
                            text = emergency.id,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = DeepNavy
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${emergency.victimName ?: "Victim"} • ${emergency.dateTime}",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        EmergencyStatusBadge(status = emergency.status)
                        SeverityBadge(severity = emergency.severity)
                    }
                }
            }

            HospitalCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    stepsMeta.forEachIndexed { idx, (step, icon, desc) ->
                        val isCompleted = step.order < currentOrder ||
                            (step == DispatchStep.COMPLETED && currentOrder == DispatchStep.COMPLETED.order) ||
                            (step == DispatchStep.ADMITTED && currentOrder >= DispatchStep.ADMITTED.order)
                        val isCurrent = step.order == currentOrder && !isCompleted
                        val ts = dispatchRecord?.stepTimestamps?.get(step)
                            ?: when (step) {
                                DispatchStep.REPORTED, DispatchStep.NOTIFIED -> emergency.createdAt ?: emergency.dateTime
                                DispatchStep.DISPATCHED -> emergency.dispatchedAt
                                DispatchStep.ADMITTED -> emergency.admittedAt
                                else -> null
                            }

                        EmergencyTimelineItem(
                            title = step.label,
                            subtitle = desc,
                            timestamp = ts,
                            icon = icon,
                            isCompleted = isCompleted,
                            isCurrent = isCurrent,
                            isLast = idx == stepsMeta.lastIndex
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HospitalOutlinedButton(
                    text = "Track Ambulance",
                    onClick = { onOpenTracking(emergency.id) },
                    leadingIcon = Icons.Rounded.MyLocation,
                    modifier = Modifier.weight(1f)
                )
                PurpleGradientButton(
                    text = "Admit Patient",
                    onClick = { onOpenAdmit(emergency.id) },
                    leadingIcon = Icons.Rounded.Hotel,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
