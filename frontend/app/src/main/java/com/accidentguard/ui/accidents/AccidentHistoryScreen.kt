package com.accidentguard.ui.accidents

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.accidentguard.data.model.Accident
import com.accidentguard.ui.components.*
import com.accidentguard.ui.navigation.Screen
import com.accidentguard.ui.theme.*
import com.accidentguard.viewmodel.AccidentViewModel
import java.util.Locale

data class HistoryDisplayItem(
    val id: String,
    val rawAccident: Accident,
    val status: String,
    val dateTime: String,
    val dateStr: String,
    val impactG: Float,
    val isHighImpact: Boolean,
    val statusColor: Color
)

@Composable
fun AccidentHistoryScreen(
    navController: NavController,
    viewModel: AccidentViewModel
) {
    val colors = LocalUserColors.current
    val state by viewModel.uiState.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedStatusFilter by remember { mutableStateOf("All") }
    var selectedSeverityFilter by remember { mutableStateOf("All") }
    var selectedDateFilter by remember { mutableStateOf("All Dates") }
    var selectedDetailItem by remember { mutableStateOf<HistoryDisplayItem?>(null) }

    LaunchedEffect(Unit) {
        viewModel.fetchAccidentHistory()
    }

    val statusTabs = listOf("All", "Admitted", "Resolved", "Cancelled")
    val severityTabs = listOf("All", "High (>=4G)", "Standard (<4G)")
    val dateTabs = listOf("All Dates", "Today", "This Month")
    val todayToken = remember {
        java.text.SimpleDateFormat("yyyy-MM-dd", Locale.US).format(java.util.Date())
    }
    val todayAltToken = remember {
        java.text.SimpleDateFormat("dd MMM", Locale.US).format(java.util.Date())
    }
    val monthToken = remember {
        java.text.SimpleDateFormat("yyyy-MM", Locale.US).format(java.util.Date())
    }
    val monthAltToken = remember {
        java.text.SimpleDateFormat("MMM yyyy", Locale.US).format(java.util.Date())
    }

    val historyItems = remember(state.accidents) {
        state.accidents.map { acc ->
            val isCancelled = acc.status.contains("cancel", ignoreCase = true)
            val isEmergencyActive = acc.status.equals("emergency_sent", ignoreCase = true) ||
                acc.status.contains("accept", ignoreCase = true) ||
                acc.status.contains("dispatch", ignoreCase = true) ||
                acc.status.contains("admit", ignoreCase = true)

            val mappedStatus = when {
                isCancelled -> "Cancelled"
                isEmergencyActive -> "Admitted"
                else -> "Resolved"
            }
            val color = when (mappedStatus) {
                "Cancelled" -> UserWarningOrange
                "Admitted" -> UserDangerRed
                else -> UserSafeGreen
            }
            HistoryDisplayItem(
                id = "ACC-${acc.id}",
                rawAccident = acc,
                status = mappedStatus,
                dateTime = "${acc.dateStr}, ${acc.timeStr}",
                dateStr = acc.dateStr,
                impactG = acc.impactG,
                isHighImpact = acc.impactG >= 4.0f,
                statusColor = color
            )
        }
    }

    val filteredList = remember(searchQuery, selectedStatusFilter, selectedSeverityFilter, selectedDateFilter, historyItems) {
        historyItems.filter { item ->
            val matchesStatus = selectedStatusFilter == "All" || item.status.equals(selectedStatusFilter, ignoreCase = true)
            val matchesSeverity = when (selectedSeverityFilter) {
                "High (>=4G)" -> item.isHighImpact
                "Standard (<4G)" -> !item.isHighImpact
                else -> true
            }
            val matchesDate = when (selectedDateFilter) {
                "Today" -> item.dateStr.contains(todayToken, ignoreCase = true) || item.dateStr.contains(todayAltToken, ignoreCase = true)
                "This Month" -> item.dateStr.contains(monthToken, ignoreCase = true) || item.dateStr.contains(monthAltToken, ignoreCase = true)
                else -> true
            }
            val q = searchQuery.trim()
            val matchesSearch = q.isEmpty() ||
                item.id.contains(q, ignoreCase = true) ||
                item.dateTime.contains(q, ignoreCase = true) ||
                item.status.contains(q, ignoreCase = true)

            matchesStatus && matchesSeverity && matchesDate && matchesSearch
        }
    }

    Scaffold(
        topBar = {
            UserTopBar(
                title = "Emergency History",
                subtitle = "${historyItems.size} recorded events",
                onBackClick = {
                    if (!navController.popBackStack()) {
                        navController.navigate(Screen.Dashboard.route)
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.fetchAccidentHistory() }) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Refresh History",
                            tint = Color.White
                        )
                    }
                }
            )
        },
        bottomBar = { UserBottomNavigation(navController = navController) },
        containerColor = colors.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            // Search Input
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search incident ID, date, or status", color = colors.textMuted) },
                leadingIcon = {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = UserElectricBlue)
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear", tint = colors.textMuted)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = colors.cardSurface,
                    unfocusedContainerColor = colors.cardSurface,
                    focusedBorderColor = UserElectricBlue,
                    unfocusedBorderColor = colors.cardBorder,
                    focusedTextColor = colors.textPrimary,
                    unfocusedTextColor = colors.textPrimary
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Status Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                statusTabs.forEach { tab ->
                    val selected = selectedStatusFilter == tab
                    FilterChip(
                        selected = selected,
                        onClick = { selectedStatusFilter = tab },
                        label = {
                            Text(
                                text = tab,
                                fontSize = 12.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = UserElectricBlue,
                            selectedLabelColor = Color.White,
                            containerColor = colors.cardSurface,
                            labelColor = colors.textSecondary
                        )
                    )
                }
            }

            // Impact Severity & Date Filter Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                dateTabs.forEach { df ->
                    val selected = selectedDateFilter == df
                    Surface(
                        modifier = Modifier.clickable { selectedDateFilter = df },
                        shape = RoundedCornerShape(999.dp),
                        color = if (selected) UserElectricBlue.copy(alpha = 0.14f) else colors.cardSurface,
                        border = BorderStroke(1.dp, if (selected) UserElectricBlue else colors.cardBorder)
                    ) {
                        Text(
                            text = df,
                            color = if (selected) UserElectricBlue else colors.textSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
                severityTabs.forEach { sev ->
                    val selected = selectedSeverityFilter == sev
                    Surface(
                        modifier = Modifier.clickable { selectedSeverityFilter = sev },
                        shape = RoundedCornerShape(999.dp),
                        color = if (selected) UserTeal.copy(alpha = 0.16f) else colors.cardSurface,
                        border = BorderStroke(
                            1.dp,
                            if (selected) UserTeal else colors.cardBorder
                        )
                    ) {
                        Text(
                            text = sev,
                            color = if (selected) UserTeal else colors.textSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            state.errorMessage?.let { err ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = colors.dangerSoftBg,
                    border = BorderStroke(1.dp, UserDangerRed.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(err, color = UserDangerRed, fontSize = 12.sp, modifier = Modifier.weight(1f))
                        TextButton(onClick = { viewModel.fetchAccidentHistory() }) {
                            Text("Retry", color = UserElectricBlue, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            if (state.isLoading && filteredList.isEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    repeat(3) { TelemetrySkeletonCard(heightDp = 104) }
                }
            } else if (filteredList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .background(colors.iconSoftBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.HistoryToggleOff,
                                contentDescription = null,
                                tint = UserElectricBlue,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = if (historyItems.isEmpty()) "No Accident Records" else "No Matching Incidents",
                            color = colors.textPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (historyItems.isEmpty()) {
                                "Your journeys are incident-free. Detected alerts and SOS dispatches appear here."
                            } else {
                                "Try clearing your search or selecting different filters."
                            },
                            color = colors.textSecondary,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(filteredList, key = { it.id }) { item ->
                        val coords = String.format(
                            Locale.US,
                            "Lat %.4f, Lon %.4f",
                            item.rawAccident.latitude,
                            item.rawAccident.longitude
                        )
                        EmergencyHistoryCard(
                            incidentId = item.id,
                            statusLabel = item.status,
                            statusColor = item.statusColor,
                            dateTime = item.dateTime,
                            locationSummary = coords,
                            impactSummary = "${item.impactG}G Impact",
                            onClick = { selectedDetailItem = item }
                        )
                    }
                }
            }
        }
    }

    selectedDetailItem?.let { item ->
        AlertDialog(
            onDismissRequest = { selectedDetailItem = null },
            containerColor = colors.cardSurface,
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.id,
                        color = colors.textPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    MonitoringStatusIndicator(
                        label = item.status,
                        color = item.statusColor
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    HistoryDetailRow("Recorded Time", item.dateTime, colors)
                    HistoryDetailRow("Impact Force", "${item.impactG} G", colors)
                    HistoryDetailRow(
                        "GPS Coordinates",
                        String.format(
                            Locale.US,
                            "%.5f, %.5f",
                            item.rawAccident.latitude,
                            item.rawAccident.longitude
                        ),
                        colors
                    )
                    HistoryDetailRow("Backend Status", item.rawAccident.status, colors)
                    HistoryDetailRow("Vehicle ID", "#${item.rawAccident.vehicleId}", colors)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val routeId = item.id
                        selectedDetailItem = null
                        navController.navigate(Screen.EmergencyTimeline.createRoute(routeId))
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = UserElectricBlue)
                ) {
                    Text("Open Timeline", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedDetailItem = null }) {
                    Text("Close", color = colors.textSecondary)
                }
            }
        )
    }
}

@Composable
private fun HistoryDetailRow(label: String, value: String, colors: UserExtendedColors) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = colors.textSecondary, fontSize = 12.sp)
        Text(value, color = colors.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}
