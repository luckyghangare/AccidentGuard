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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.accidentguard.hospitalmodule.data.HospitalUiState
import com.accidentguard.hospitalmodule.models.EmergencyAlert
import com.accidentguard.hospitalmodule.models.EmergencySeverity
import com.accidentguard.hospitalmodule.models.EmergencyStatus
import com.accidentguard.hospitalmodule.theme.BackgroundColor
import com.accidentguard.hospitalmodule.theme.CardBorder
import com.accidentguard.hospitalmodule.theme.DangerRed
import com.accidentguard.hospitalmodule.theme.DangerRedBg
import com.accidentguard.hospitalmodule.theme.PrimaryPurple
import com.accidentguard.hospitalmodule.theme.SuccessGreen
import com.accidentguard.hospitalmodule.theme.SuccessGreenBg
import com.accidentguard.hospitalmodule.theme.TextPrimary
import com.accidentguard.hospitalmodule.theme.TextSecondary
import com.accidentguard.hospitalmodule.theme.WarningOrange
import com.accidentguard.hospitalmodule.theme.WarningOrangeBg
import com.accidentguard.hospitalmodule.theme.White
import com.accidentguard.hospitalmodule.ui.components.EmergencyStatusBadge
import com.accidentguard.hospitalmodule.ui.components.EmptyStateCard
import com.accidentguard.hospitalmodule.ui.components.FilterTabItem
import com.accidentguard.hospitalmodule.ui.components.HospitalBottomBar
import com.accidentguard.hospitalmodule.ui.components.HospitalCard
import com.accidentguard.hospitalmodule.ui.components.HospitalGradientTopBar
import com.accidentguard.hospitalmodule.ui.components.SegmentedFilterRow
import com.accidentguard.hospitalmodule.ui.components.SeverityBadge

@Composable
fun EmergenciesScreen(
    uiState: HospitalUiState,
    initialFilter: String?,
    currentRoute: String,
    onBack: () -> Unit,
    onNavigateBottomTab: (String) -> Unit,
    onOpenEmergencyDetail: (String) -> Unit
) {
    var selectedTab by remember(initialFilter) { mutableStateOf(initialFilter ?: "All") }
    var searchVisible by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    val allCount = uiState.emergencies.size
    val pendingCount = uiState.emergencies.count { it.status == EmergencyStatus.PENDING }
    val acceptedCount = uiState.emergencies.count {
        it.status == EmergencyStatus.ACCEPTED || it.status == EmergencyStatus.DISPATCHED
    }

    val filtered = remember(uiState.emergencies, selectedTab, searchQuery) {
        uiState.emergencies.filter { alert ->
            val matchesTab = when (selectedTab) {
                "Pending" -> alert.status == EmergencyStatus.PENDING
                "Accepted" -> alert.status == EmergencyStatus.ACCEPTED || alert.status == EmergencyStatus.DISPATCHED
                else -> true
            }
            val q = searchQuery.trim()
            val matchesQuery = q.isEmpty() ||
                alert.id.contains(q, ignoreCase = true) ||
                alert.location.contains(q, ignoreCase = true) ||
                alert.description.contains(q, ignoreCase = true)
            matchesTab && matchesQuery
        }
    }

    Scaffold(
        containerColor = BackgroundColor,
        topBar = {
            HospitalGradientTopBar(
                title = "Emergencies",
                onNavigationClick = onBack,
                actions = {
                    IconButton(onClick = {
                        searchVisible = !searchVisible
                        if (!searchVisible) searchQuery = ""
                    }) {
                        Icon(
                            imageVector = if (searchVisible) Icons.Filled.Close else Icons.Filled.Search,
                            contentDescription = "Search emergencies",
                            tint = White
                        )
                    }
                }
            )
        },
        bottomBar = {
            HospitalBottomBar(
                currentRoute = currentRoute,
                onNavigate = onNavigateBottomTab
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
                    placeholder = { Text("Search by ID or accident location...") },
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
                    FilterTabItem("Pending", "Pending ($pendingCount)"),
                    FilterTabItem("Accepted", "Accepted ($acceptedCount)")
                ),
                selectedKey = selectedTab,
                onSelect = { selectedTab = it }
            )

            if (filtered.isEmpty()) {
                Box(modifier = Modifier.padding(16.dp)) {
                    EmptyStateCard(
                        icon = Icons.Filled.Warning,
                        title = "No emergencies found",
                        subtitle = "No alerts match the selected filter or search."
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filtered, key = { it.id }) { alert ->
                        EmergencyListCard(
                            alert = alert,
                            onClick = { onOpenEmergencyDetail(alert.id) }
                        )
                    }
                    item { Spacer(modifier = Modifier.height(10.dp)) }
                }
            }
        }
    }
}

@Composable
private fun EmergencyListCard(
    alert: EmergencyAlert,
    onClick: () -> Unit
) {
    val (iconTint, iconBg) = when (alert.severity) {
        EmergencySeverity.HIGH -> DangerRed to DangerRedBg
        EmergencySeverity.MEDIUM -> WarningOrange to WarningOrangeBg
        EmergencySeverity.LOW -> SuccessGreen to SuccessGreenBg
    }
    val victimsLabel = if (alert.victimsCount == 1) "1 victim" else "${alert.victimsCount} victims"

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
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(iconBg, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Warning,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = alert.id,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = alert.location,
                    fontSize = 13.sp,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "$victimsLabel â€¢ ${alert.timeAgo}",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SeverityBadge(severity = alert.severity)
                EmergencyStatusBadge(status = alert.status)
            }
        }
    }
}
