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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.accidentguard.hospitalmodule.data.HospitalUiState
import com.accidentguard.hospitalmodule.models.Ambulance
import com.accidentguard.hospitalmodule.models.AmbulanceStatus
import com.accidentguard.hospitalmodule.theme.BackgroundColor
import com.accidentguard.hospitalmodule.theme.CardBorder
import com.accidentguard.hospitalmodule.theme.LightPurple
import com.accidentguard.hospitalmodule.theme.PrimaryPurple
import com.accidentguard.hospitalmodule.theme.TextMuted
import com.accidentguard.hospitalmodule.theme.TextPrimary
import com.accidentguard.hospitalmodule.theme.TextSecondary
import com.accidentguard.hospitalmodule.theme.White
import com.accidentguard.hospitalmodule.ui.components.AmbulanceStatusBadge
import com.accidentguard.hospitalmodule.ui.components.EmptyStateCard
import com.accidentguard.hospitalmodule.ui.components.FilterTabItem
import com.accidentguard.hospitalmodule.ui.components.HospitalBottomBar
import com.accidentguard.hospitalmodule.ui.components.HospitalCard
import com.accidentguard.hospitalmodule.ui.components.HospitalGradientTopBar
import com.accidentguard.hospitalmodule.ui.components.SegmentedFilterRow

@Composable
fun AmbulanceListScreen(
    uiState: HospitalUiState,
    initialFilter: String?,
    currentRoute: String,
    onBack: () -> Unit,
    onNavigateBottomTab: (String) -> Unit,
    onAddAmbulance: () -> Unit,
    onUpdateAmbulanceStatus: (String, AmbulanceStatus) -> Unit
) {
    var selectedTab by remember(initialFilter) { mutableStateOf(initialFilter ?: "All") }
    var searchVisible by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedAmbulanceForStatus by remember { mutableStateOf<Ambulance?>(null) }

    val allCount = uiState.ambulances.size
    val availableCount = uiState.ambulances.count { it.status == AmbulanceStatus.AVAILABLE }
    val dispatchedCount = uiState.ambulances.count { it.status == AmbulanceStatus.DISPATCHED }

    val filtered = remember(uiState.ambulances, selectedTab, searchQuery) {
        uiState.ambulances.filter { amb ->
            val matchesTab = when (selectedTab) {
                "Available" -> amb.status == AmbulanceStatus.AVAILABLE
                "Dispatched" -> amb.status == AmbulanceStatus.DISPATCHED
                else -> true
            }
            val q = searchQuery.trim()
            val matchesQuery = q.isEmpty() ||
                amb.registrationNumber.contains(q, ignoreCase = true) ||
                amb.driverName.contains(q, ignoreCase = true) ||
                amb.vehicleType.contains(q, ignoreCase = true)
            matchesTab && matchesQuery
        }
    }

    Scaffold(
        containerColor = BackgroundColor,
        topBar = {
            HospitalGradientTopBar(
                title = "Ambulances",
                onNavigationClick = onBack,
                actions = {
                    IconButton(onClick = {
                        searchVisible = !searchVisible
                        if (!searchVisible) searchQuery = ""
                    }) {
                        Icon(
                            imageVector = if (searchVisible) Icons.Filled.Close else Icons.Filled.Search,
                            contentDescription = "Search ambulances",
                            tint = White
                        )
                    }
                    IconButton(onClick = onAddAmbulance) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = "Add Ambulance",
                            tint = White
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddAmbulance,
                containerColor = PrimaryPurple,
                contentColor = White,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Add Ambulance", fontWeight = FontWeight.SemiBold) }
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
                    placeholder = { Text("Search reg no, driver, or vehicle type...") },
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
                    FilterTabItem("Available", "Available ($availableCount)"),
                    FilterTabItem("Dispatched", "Dispatched ($dispatchedCount)")
                ),
                selectedKey = selectedTab,
                onSelect = { selectedTab = it }
            )

            if (filtered.isEmpty()) {
                Box(modifier = Modifier.padding(16.dp)) {
                    EmptyStateCard(
                        icon = Icons.Filled.LocalShipping,
                        title = "No ambulances found",
                        subtitle = "No ambulances match the current filter or search."
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 84.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filtered, key = { it.id }) { ambulance ->
                        AmbulanceItemCard(
                            ambulance = ambulance,
                            onClick = { selectedAmbulanceForStatus = ambulance }
                        )
                    }
                }
            }
        }
    }

    selectedAmbulanceForStatus?.let { amb ->
        var chosenStatus by remember(amb) { mutableStateOf(amb.status) }
        AlertDialog(
            onDismissRequest = { selectedAmbulanceForStatus = null },
            containerColor = White,
            title = {
                Text(
                    text = "${amb.registrationNumber} Status",
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            },
            text = {
                Column {
                    Text(
                        text = "${amb.vehicleType}\nDriver: ${amb.driverName} (${amb.driverPhone})",
                        fontSize = 13.sp,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    AmbulanceStatus.entries.forEach { status ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = chosenStatus == status,
                                onClick = { chosenStatus = status },
                                colors = RadioButtonDefaults.colors(selectedColor = PrimaryPurple)
                            )
                            Text(text = status.label, fontSize = 14.sp, color = TextPrimary)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onUpdateAmbulanceStatus(amb.id, chosenStatus)
                    selectedAmbulanceForStatus = null
                }) {
                    Text("Save", color = PrimaryPurple, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedAmbulanceForStatus = null }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun AmbulanceItemCard(
    ambulance: Ambulance,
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
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .background(LightPurple, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.LocalShipping,
                    contentDescription = null,
                    tint = PrimaryPurple,
                    modifier = Modifier.size(24.dp)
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
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = ambulance.vehicleType,
                    fontSize = 12.sp,
                    color = PrimaryPurple,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Driver: ${ambulance.driverName}",
                        fontSize = 13.sp,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.Filled.Phone,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = ambulance.driverPhone,
                        fontSize = 12.sp,
                        color = TextMuted
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))
            AmbulanceStatusBadge(status = ambulance.status)
        }
    }
}
