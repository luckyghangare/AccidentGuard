package com.accidentguard.hospitalmodule.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshContainer
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.accidentguard.hospitalmodule.data.HospitalUiState
import com.accidentguard.hospitalmodule.models.EmergencySeverity
import com.accidentguard.hospitalmodule.models.EmergencyStatus
import com.accidentguard.hospitalmodule.theme.CardBorder
import com.accidentguard.hospitalmodule.theme.DeepNavy
import com.accidentguard.hospitalmodule.theme.HealthcareBackground
import com.accidentguard.hospitalmodule.theme.MedicalBlue
import com.accidentguard.hospitalmodule.theme.MedicalBlueLight
import com.accidentguard.hospitalmodule.theme.TextSecondary
import com.accidentguard.hospitalmodule.theme.White
import com.accidentguard.hospitalmodule.ui.components.EmergencyAlertCard
import com.accidentguard.hospitalmodule.ui.components.EmptyStateCard
import com.accidentguard.hospitalmodule.ui.components.HospitalBottomNavigation
import com.accidentguard.hospitalmodule.ui.components.HospitalGradientTopBar
import com.accidentguard.hospitalmodule.ui.components.HospitalSearchBar
import com.accidentguard.hospitalmodule.ui.components.HospitalSkeletonCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmergenciesScreen(
    uiState: HospitalUiState,
    initialFilter: String?,
    currentRoute: String,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onNavigateBottomTab: (String) -> Unit,
    onOpenEmergencyDetail: (String) -> Unit,
    onAcceptEmergency: (String) -> Unit,
    onDispatchEmergency: (String) -> Unit,
    onTrackEmergency: (String) -> Unit
) {
    val initialStatus = if (initialFilter in listOf("Pending", "Accepted", "Dispatched", "Admitted", "Rejected")) {
        initialFilter ?: "All"
    } else "All"
    val initialSeverity = if (initialFilter == "Critical") "Critical" else "All"

    var selectedStatus by remember(initialFilter) { mutableStateOf(initialStatus) }
    var selectedSeverity by remember(initialFilter) { mutableStateOf(initialSeverity) }
    var sortByPriority by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    val pullState = rememberPullToRefreshState()
    if (pullState.isRefreshing) {
        LaunchedEffect(true) { onRefresh() }
    }
    LaunchedEffect(uiState.isRefreshing) {
        if (!uiState.isRefreshing) pullState.endRefresh()
    }

    val statusOptions = listOf("All", "Pending", "Accepted", "Dispatched", "Admitted", "Rejected")
    val severityOptions = listOf("All", "Critical", "High", "Medium", "Low")

    val filtered = remember(uiState.emergencies, selectedStatus, selectedSeverity, sortByPriority, searchQuery) {
        val list = uiState.emergencies.filter { alert ->
            val matchesStatus = when (selectedStatus) {
                "Pending" -> alert.status == EmergencyStatus.PENDING
                "Accepted" -> alert.status == EmergencyStatus.ACCEPTED
                "Dispatched" -> alert.status == EmergencyStatus.DISPATCHED
                "Admitted" -> alert.status == EmergencyStatus.ADMITTED || alert.status == EmergencyStatus.COMPLETED
                "Rejected" -> alert.status == EmergencyStatus.REJECTED
                else -> true
            }
            val matchesSeverity = when (selectedSeverity) {
                "Critical" -> alert.severity == EmergencySeverity.CRITICAL
                "High" -> alert.severity == EmergencySeverity.HIGH
                "Medium" -> alert.severity == EmergencySeverity.MEDIUM
                "Low" -> alert.severity == EmergencySeverity.LOW
                else -> true
            }
            val q = searchQuery.trim()
            val matchesQuery = q.isEmpty() ||
                alert.id.contains(q, ignoreCase = true) ||
                alert.location.contains(q, ignoreCase = true) ||
                (alert.victimName?.contains(q, ignoreCase = true) == true) ||
                (alert.vehicleNumber?.contains(q, ignoreCase = true) == true)
            matchesStatus && matchesSeverity && matchesQuery
        }

        if (sortByPriority) {
            list.sortedByDescending { it.severity.priorityWeight }
        } else {
            list
        }
    }

    Scaffold(
        containerColor = HealthcareBackground,
        topBar = {
            HospitalGradientTopBar(
                title = "Emergency Management",
                subtitle = "${filtered.size} matching case(s)",
                onNavigationClick = onBack,
                actions = {
                    IconButton(onClick = { sortByPriority = !sortByPriority }) {
                        Icon(
                            imageVector = Icons.Rounded.SwapVert,
                            contentDescription = "Toggle Sort",
                            tint = White
                        )
                    }
                    IconButton(onClick = onRefresh) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Refresh",
                            tint = White
                        )
                    }
                }
            )
        },
        bottomBar = {
            HospitalBottomNavigation(
                currentRoute = currentRoute,
                onNavigate = onNavigateBottomTab
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .nestedScroll(pullState.nestedScrollConnection)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Search & Sort Indicator Bar
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HospitalSearchBar(
                        query = searchQuery,
                        onQueryChange = { searchQuery = it },
                        placeholder = "Search Emergency ID, location, patient, vehicle..."
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Status Filter",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextSecondary
                        )
                        Surface(
                            onClick = { sortByPriority = !sortByPriority },
                            shape = RoundedCornerShape(16.dp),
                            color = MedicalBlueLight,
                            border = BorderStroke(1.dp, MedicalBlue.copy(alpha = 0.25f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SwapVert,
                                    contentDescription = null,
                                    tint = MedicalBlue,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (sortByPriority) "Sort: Priority" else "Sort: Latest",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DeepNavy
                                )
                            }
                        }
                    }

                    // Status filter chips
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        statusOptions.forEach { status ->
                            FilterChip(
                                selected = selectedStatus == status,
                                onClick = { selectedStatus = status },
                                label = { Text(status, fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = DeepNavy,
                                    selectedLabelColor = White,
                                    containerColor = White,
                                    labelColor = TextSecondary
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selectedStatus == status,
                                    borderColor = CardBorder
                                )
                            )
                        }
                    }

                    // Severity filter chips
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        severityOptions.forEach { sev ->
                            FilterChip(
                                selected = selectedSeverity == sev,
                                onClick = { selectedSeverity = sev },
                                label = { Text(if (sev == "All") "All Severities" else sev, fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MedicalBlue,
                                    selectedLabelColor = White,
                                    containerColor = White,
                                    labelColor = TextSecondary
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selectedSeverity == sev,
                                    borderColor = CardBorder
                                )
                            )
                        }
                    }
                }

                if (uiState.isInitialLoading && uiState.emergencies.isEmpty()) {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HospitalSkeletonCard()
                        HospitalSkeletonCard()
                    }
                } else if (filtered.isEmpty()) {
                    Box(modifier = Modifier.padding(16.dp)) {
                        EmptyStateCard(
                            icon = Icons.Rounded.Warning,
                            title = "No Emergencies Found",
                            subtitle = if (uiState.emergencies.isEmpty()) {
                                "No emergency incidents have been reported to this hospital yet."
                            } else {
                                "Try clearing search or changing status/severity filters."
                            }
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(filtered, key = { it.id }) { alert ->
                            EmergencyAlertCard(
                                alert = alert,
                                onClick = { onOpenEmergencyDetail(alert.id) },
                                onAccept = { onAcceptEmergency(alert.id) },
                                onDispatch = { onDispatchEmergency(alert.id) },
                                onTrack = { onTrackEmergency(alert.id) }
                            )
                        }
                        item { Spacer(modifier = Modifier.height(12.dp)) }
                    }
                }
            }

            PullToRefreshContainer(
                state = pullState,
                modifier = Modifier.align(Alignment.TopCenter),
                containerColor = White,
                contentColor = MedicalBlue
            )
        }
    }
}
