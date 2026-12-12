package com.accidentguard.hospitalmodule.ui.screens

import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.accidentguard.hospitalmodule.data.HospitalUiState
import com.accidentguard.hospitalmodule.models.Ambulance
import com.accidentguard.hospitalmodule.models.AmbulanceStatus
import com.accidentguard.hospitalmodule.theme.CardBorder
import com.accidentguard.hospitalmodule.theme.DeepNavy
import com.accidentguard.hospitalmodule.theme.DividerColor
import com.accidentguard.hospitalmodule.theme.HealthcareBackground
import com.accidentguard.hospitalmodule.theme.MedicalBlue
import com.accidentguard.hospitalmodule.theme.TextSecondary
import com.accidentguard.hospitalmodule.theme.White
import com.accidentguard.hospitalmodule.ui.components.AmbulanceStatusCard
import com.accidentguard.hospitalmodule.ui.components.EmptyStateCard
import com.accidentguard.hospitalmodule.ui.components.HospitalBottomNavigation
import com.accidentguard.hospitalmodule.ui.components.HospitalGradientTopBar
import com.accidentguard.hospitalmodule.ui.components.HospitalSearchBar
import kotlinx.coroutines.launch

@Composable
fun AmbulanceListScreen(
    uiState: HospitalUiState,
    initialFilter: String?,
    currentRoute: String,
    onBack: () -> Unit,
    onNavigateBottomTab: (String) -> Unit,
    onAddAmbulance: () -> Unit,
    onUpdateAmbulanceStatus: (String, AmbulanceStatus, (Result<String>) -> Unit) -> Unit
) {
    var selectedFilter by remember(initialFilter) { mutableStateOf(initialFilter ?: "All") }
    var searchQuery by remember { mutableStateOf("") }
    var selectedAmbulanceForDetails by remember { mutableStateOf<Ambulance?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val statusFilters = listOf("All", "Available", "Dispatched", "On The Way", "Busy", "Offline")

    val filtered = remember(uiState.ambulances, selectedFilter, searchQuery) {
        uiState.ambulances.filter { amb ->
            val matchesStatus = when (selectedFilter) {
                "Available" -> amb.status == AmbulanceStatus.AVAILABLE
                "Dispatched" -> amb.status == AmbulanceStatus.DISPATCHED
                "On The Way" -> amb.status == AmbulanceStatus.ON_THE_WAY
                "Busy" -> amb.status == AmbulanceStatus.BUSY
                "Offline" -> amb.status == AmbulanceStatus.OFFLINE
                else -> true
            }
            val q = searchQuery.trim()
            val matchesQuery = q.isEmpty() ||
                amb.registrationNumber.contains(q, ignoreCase = true) ||
                amb.driverName.contains(q, ignoreCase = true) ||
                amb.vehicleType.contains(q, ignoreCase = true)
            matchesStatus && matchesQuery
        }
    }

    Scaffold(
        containerColor = HealthcareBackground,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            HospitalGradientTopBar(
                title = "Ambulance Fleet",
                subtitle = "${uiState.availableAmbulancesCount} of ${uiState.totalAmbulancesCount} units available",
                onNavigationClick = onBack,
                actions = {
                    IconButton(onClick = onAddAmbulance) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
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
                containerColor = DeepNavy,
                contentColor = White,
                icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                text = { Text("Add Ambulance", fontWeight = FontWeight.SemiBold) }
            )
        },
        bottomBar = {
            HospitalBottomNavigation(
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
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HospitalSearchBar(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    placeholder = "Search ambulance reg no, driver, vehicle type..."
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    statusFilters.forEach { filter ->
                        FilterChip(
                            selected = selectedFilter == filter,
                            onClick = { selectedFilter = filter },
                            label = { Text(filter, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DeepNavy,
                                selectedLabelColor = White,
                                containerColor = White,
                                labelColor = TextSecondary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selectedFilter == filter,
                                borderColor = CardBorder
                            )
                        )
                    }
                }
            }

            if (filtered.isEmpty()) {
                Box(modifier = Modifier.padding(16.dp)) {
                    EmptyStateCard(
                        icon = Icons.Rounded.LocalShipping,
                        title = "No Ambulances Found",
                        subtitle = "No fleet units match the selected status or search query."
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 84.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filtered, key = { it.id }) { ambulance ->
                        AmbulanceStatusCard(
                            ambulance = ambulance,
                            onClick = { selectedAmbulanceForDetails = ambulance }
                        )
                    }
                }
            }
        }
    }

    selectedAmbulanceForDetails?.let { amb ->
        var chosenStatus by remember(amb) { mutableStateOf(amb.status) }
        AlertDialog(
            onDismissRequest = { selectedAmbulanceForDetails = null },
            containerColor = White,
            title = {
                Text(
                    text = amb.registrationNumber,
                    fontWeight = FontWeight.Bold,
                    color = DeepNavy
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "${amb.vehicleType}\nDriver: ${amb.driverName} (${amb.driverPhone})",
                        fontSize = 13.sp,
                        color = TextSecondary
                    )
                    if (!amb.assignedEmergencyId.isNullOrBlank()) {
                        Text(
                            text = "Assigned Emergency: ${amb.assignedEmergencyId}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MedicalBlue
                        )
                    }
                    if (!amb.currentLocation.isNullOrBlank()) {
                        Text(
                            text = "Location: ${amb.currentLocation}",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp), color = DividerColor)
                    Text(
                        text = "Update Unit Status",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = DeepNavy
                    )
                    AmbulanceStatus.entries.forEach { status ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = chosenStatus == status,
                                onClick = { chosenStatus = status },
                                colors = RadioButtonDefaults.colors(selectedColor = MedicalBlue)
                            )
                            Text(text = status.label, fontSize = 13.sp, color = DeepNavy)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onUpdateAmbulanceStatus(amb.id, chosenStatus) { res ->
                        scope.launch {
                            res.onSuccess { msg -> snackbarHostState.showSnackbar(msg) }
                            res.onFailure { err -> snackbarHostState.showSnackbar(err.message ?: "Update failed") }
                        }
                    }
                    selectedAmbulanceForDetails = null
                }) {
                    Text("Save Status", color = MedicalBlue, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedAmbulanceForDetails = null }) {
                    Text("Close", color = TextSecondary)
                }
            }
        )
    }
}
