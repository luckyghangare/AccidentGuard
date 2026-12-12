package com.accidentguard.hospitalmodule.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Hotel
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PendingActions
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshContainer
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.accidentguard.hospitalmodule.data.HospitalUiState
import com.accidentguard.hospitalmodule.models.NotificationType
import com.accidentguard.hospitalmodule.theme.DeepNavy
import com.accidentguard.hospitalmodule.theme.DividerColor
import com.accidentguard.hospitalmodule.theme.EmergencyRed
import com.accidentguard.hospitalmodule.theme.EmergencyRedBg
import com.accidentguard.hospitalmodule.theme.HealthcareBackground
import com.accidentguard.hospitalmodule.theme.MedicalBlue
import com.accidentguard.hospitalmodule.theme.MedicalBlueLight
import com.accidentguard.hospitalmodule.theme.NavyLight
import com.accidentguard.hospitalmodule.theme.SuccessGreen
import com.accidentguard.hospitalmodule.theme.SuccessGreenBg
import com.accidentguard.hospitalmodule.theme.TealAccent
import com.accidentguard.hospitalmodule.theme.TealLight
import com.accidentguard.hospitalmodule.theme.TextMuted
import com.accidentguard.hospitalmodule.theme.TextPrimary
import com.accidentguard.hospitalmodule.theme.TextSecondary
import com.accidentguard.hospitalmodule.theme.WarningOrange
import com.accidentguard.hospitalmodule.theme.WarningOrangeBg
import com.accidentguard.hospitalmodule.theme.White
import com.accidentguard.hospitalmodule.ui.components.EmergencyAlertCard
import com.accidentguard.hospitalmodule.ui.components.EmergencyTimelineItem
import com.accidentguard.hospitalmodule.ui.components.EmptyStateCard
import com.accidentguard.hospitalmodule.ui.components.HospitalActionCard
import com.accidentguard.hospitalmodule.ui.components.HospitalBottomNavigation
import com.accidentguard.hospitalmodule.ui.components.HospitalCard
import com.accidentguard.hospitalmodule.ui.components.HospitalSectionHeader
import com.accidentguard.hospitalmodule.ui.components.HospitalSkeletonCard
import com.accidentguard.hospitalmodule.ui.components.HospitalStatCard
import com.accidentguard.hospitalmodule.ui.components.NotificationBellWithBadge
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    uiState: HospitalUiState,
    currentRoute: String,
    onNavigateBottomTab: (String) -> Unit,
    onRefresh: () -> Unit,
    onToggleOnlineStatus: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenEmergencies: (String?) -> Unit,
    onOpenEmergencyDetail: (String) -> Unit,
    onAcceptEmergency: (String) -> Unit,
    onDispatchEmergency: (String) -> Unit,
    onTrackEmergency: (String) -> Unit,
    onOpenAmbulances: (String?) -> Unit,
    onOpenAdmitPatient: () -> Unit,
    onOpenAdmissions: () -> Unit,
    onOpenTimeline: (String) -> Unit,
    onOpenProfile: () -> Unit,
    onExitHospitalModule: (() -> Unit)? = null
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val pullState = rememberPullToRefreshState()

    if (pullState.isRefreshing) {
        LaunchedEffect(true) {
            onRefresh()
        }
    }
    LaunchedEffect(uiState.isRefreshing) {
        if (!uiState.isRefreshing) {
            pullState.endRefresh()
        }
    }

    val liveAlerts = uiState.emergencies.take(3)
    val recentActivities = uiState.activities.take(5)

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = White,
                modifier = Modifier.width(295.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.verticalGradient(listOf(DeepNavy, NavyLight)))
                        .padding(horizontal = 20.dp, vertical = 24.dp)
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .background(TealAccent.copy(alpha = 0.22f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalHospital,
                                contentDescription = null,
                                tint = White,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = uiState.hospitalProfile.name,
                            color = White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${uiState.hospitalProfile.city} • ${if (uiState.hospitalProfile.isActive) "Online" else "Offline"}",
                            color = White.copy(alpha = 0.8f),
                            fontSize = 12.sp
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                DrawerMenuItem("Hospital Dashboard", Icons.Rounded.LocalHospital, true) {
                    scope.launch { drawerState.close() }
                }
                DrawerMenuItem("Emergency Alerts", Icons.Rounded.Warning, false) {
                    scope.launch { drawerState.close() }
                    onOpenEmergencies(null)
                }
                DrawerMenuItem("Live Ambulance Tracking", Icons.Rounded.MyLocation, false) {
                    scope.launch { drawerState.close() }
                    onNavigateBottomTab("tracking")
                }
                DrawerMenuItem("Ambulance Fleet", Icons.Rounded.DirectionsCar, false) {
                    scope.launch { drawerState.close() }
                    onOpenAmbulances(null)
                }
                DrawerMenuItem("Patient Admissions", Icons.Rounded.Hotel, false) {
                    scope.launch { drawerState.close() }
                    onOpenAdmissions()
                }
                DrawerMenuItem("Notifications", Icons.Rounded.Notifications, false) {
                    scope.launch { drawerState.close() }
                    onOpenNotifications()
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = DividerColor)
                DrawerMenuItem("Hospital Profile", Icons.Rounded.Person, false) {
                    scope.launch { drawerState.close() }
                    onOpenProfile()
                }
                if (onExitHospitalModule != null) {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = DividerColor)
                    DrawerMenuItem("Logout", Icons.AutoMirrored.Rounded.Logout, false) {
                        scope.launch { drawerState.close() }
                        onExitHospitalModule()
                    }
                }
            }
        }
    ) {
        Scaffold(
            containerColor = HealthcareBackground,
            topBar = {
                // Section 3A: Premium Healthcare Top Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.verticalGradient(listOf(DeepNavy, NavyLight)))
                        .statusBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 14.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                Icon(Icons.Rounded.Menu, contentDescription = "Menu", tint = White)
                            }

                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(White.copy(alpha = 0.14f), RoundedCornerShape(12.dp))
                                    .clickable { onOpenProfile() },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocalHospital,
                                    contentDescription = "Hospital Logo",
                                    tint = TealAccent,
                                    modifier = Modifier.size(24.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Welcome Back, Hospital Team",
                                    color = White.copy(alpha = 0.78f),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = uiState.hospitalProfile.name,
                                    color = White,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            IconButton(onClick = onRefresh) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = "Refresh",
                                    tint = White,
                                    modifier = Modifier.size(21.dp)
                                )
                            }

                            NotificationBellWithBadge(
                                unreadCount = uiState.unreadNotificationsCount,
                                onClick = onOpenNotifications
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Online/Offline Status & Sync Bar
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val isOnline = uiState.hospitalProfile.isActive
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = if (isOnline) SuccessGreen.copy(alpha = 0.22f) else White.copy(alpha = 0.14f),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable { onToggleOnlineStatus() }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .background(
                                                if (isOnline) SuccessGreen else TextMuted,
                                                CircleShape
                                            )
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isOnline) "Hospital Online • Accepting Alerts" else "Hospital Offline",
                                        color = White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }

                            Text(
                                text = uiState.lastSyncTimeLabel,
                                color = White.copy(alpha = 0.75f),
                                fontSize = 11.sp
                            )
                        }

                        if (uiState.isRefreshing) {
                            Spacer(modifier = Modifier.height(8.dp))
                            LinearProgressIndicator(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(2.5.dp)
                                    .clip(RoundedCornerShape(2.dp)),
                                color = TealAccent,
                                trackColor = White.copy(alpha = 0.2f)
                            )
                        }
                    }
                }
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
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (!uiState.lastErrorMessage.isNullOrBlank()) {
                        item {
                            HospitalCard(
                                containerColor = EmergencyRedBg,
                                borderColor = EmergencyRed.copy(alpha = 0.35f)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Warning,
                                        contentDescription = null,
                                        tint = EmergencyRed,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = uiState.lastErrorMessage,
                                        color = EmergencyRed,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }

                    // Section 3B: Emergency Overview (6 Premium Stat Cards)
                    item {
                        HospitalSectionHeader(
                            title = "Emergency Overview",
                            actionText = "All Cases",
                            onActionClick = { onOpenEmergencies(null) }
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                HospitalStatCard(
                                    modifier = Modifier.weight(1f),
                                    value = uiState.totalEmergencyCases.toString(),
                                    title = "Total Cases",
                                    subtitle = "All incidents",
                                    icon = Icons.Rounded.Assignment,
                                    accentColor = DeepNavy,
                                    accentBg = MedicalBlueLight,
                                    onClick = { onOpenEmergencies(null) }
                                )
                                HospitalStatCard(
                                    modifier = Modifier.weight(1f),
                                    value = uiState.activeEmergenciesCount.toString(),
                                    title = "Active Cases",
                                    subtitle = "${uiState.pendingAlertsCount} pending",
                                    icon = Icons.Rounded.NotificationsActive,
                                    accentColor = EmergencyRed,
                                    accentBg = EmergencyRedBg,
                                    onClick = { onOpenEmergencies("Pending") }
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                HospitalStatCard(
                                    modifier = Modifier.weight(1f),
                                    value = "${uiState.availableAmbulancesCount}/${uiState.totalAmbulancesCount}",
                                    title = "Ambulances Ready",
                                    subtitle = "${uiState.activeDispatchesCount} dispatched",
                                    icon = Icons.Rounded.LocalShipping,
                                    accentColor = TealAccent,
                                    accentBg = TealLight,
                                    onClick = { onOpenAmbulances("Available") }
                                )
                                HospitalStatCard(
                                    modifier = Modifier.weight(1f),
                                    value = uiState.admittedPatientsCount.toString(),
                                    title = "Admitted Patients",
                                    subtitle = "In hospital care",
                                    icon = Icons.Rounded.Hotel,
                                    accentColor = SuccessGreen,
                                    accentBg = SuccessGreenBg,
                                    onClick = onOpenAdmissions
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                HospitalStatCard(
                                    modifier = Modifier.weight(1f),
                                    value = uiState.pendingAdmissionsCount.toString(),
                                    title = "Pending Admissions",
                                    subtitle = "Awaiting intake",
                                    icon = Icons.Rounded.PendingActions,
                                    accentColor = WarningOrange,
                                    accentBg = WarningOrangeBg,
                                    onClick = onOpenAdmitPatient
                                )
                                HospitalStatCard(
                                    modifier = Modifier.weight(1f),
                                    value = uiState.criticalCasesCount.toString(),
                                    title = "Critical Cases",
                                    subtitle = "High priority",
                                    icon = Icons.Rounded.MedicalServices,
                                    accentColor = EmergencyRed,
                                    accentBg = EmergencyRedBg,
                                    onClick = { onOpenEmergencies("Critical") }
                                )
                            }
                        }
                    }

                    // Section 3C: Live Emergency Alerts
                    item {
                        HospitalSectionHeader(
                            title = "Live Emergency Alerts",
                            actionText = "View All (${uiState.emergencies.size})",
                            onActionClick = { onOpenEmergencies(null) }
                        )
                    }

                    if (uiState.isInitialLoading && liveAlerts.isEmpty()) {
                        items(2) {
                            HospitalSkeletonCard()
                        }
                    } else if (liveAlerts.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Rounded.CheckCircle,
                                title = "No Live Emergency Alerts",
                                subtitle = "All incoming crash and SOS alerts from the network will appear here automatically."
                            )
                        }
                    } else {
                        items(liveAlerts, key = { it.id }) { alert ->
                            EmergencyAlertCard(
                                alert = alert,
                                onClick = { onOpenEmergencyDetail(alert.id) },
                                onAccept = { onAcceptEmergency(alert.id) },
                                onDispatch = { onDispatchEmergency(alert.id) },
                                onTrack = { onTrackEmergency(alert.id) }
                            )
                        }
                    }

                    // Section 3D: Quick Actions
                    item {
                        HospitalSectionHeader(title = "Quick Actions")
                        Spacer(modifier = Modifier.height(10.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                HospitalActionCard(
                                    modifier = Modifier.weight(1f),
                                    title = "View Emergencies",
                                    subtitle = "${uiState.emergencies.size} total cases",
                                    icon = Icons.Rounded.Warning,
                                    accentColor = EmergencyRed,
                                    accentBg = EmergencyRedBg,
                                    onClick = { onOpenEmergencies(null) }
                                )
                                HospitalActionCard(
                                    modifier = Modifier.weight(1f),
                                    title = "Admit Patient",
                                    subtitle = "Register intake",
                                    icon = Icons.Rounded.Hotel,
                                    accentColor = SuccessGreen,
                                    accentBg = SuccessGreenBg,
                                    onClick = onOpenAdmitPatient
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                HospitalActionCard(
                                    modifier = Modifier.weight(1f),
                                    title = "Manage Ambulances",
                                    subtitle = "${uiState.totalAmbulancesCount} fleet units",
                                    icon = Icons.Rounded.DirectionsCar,
                                    accentColor = MedicalBlue,
                                    accentBg = MedicalBlueLight,
                                    onClick = { onOpenAmbulances(null) }
                                )
                                HospitalActionCard(
                                    modifier = Modifier.weight(1f),
                                    title = "Track Ambulance",
                                    subtitle = "${uiState.activeDispatchesCount} active",
                                    icon = Icons.Rounded.MyLocation,
                                    accentColor = TealAccent,
                                    accentBg = TealLight,
                                    onClick = { onNavigateBottomTab("tracking") }
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                HospitalActionCard(
                                    modifier = Modifier.weight(1f),
                                    title = "Emergency History",
                                    subtitle = "Case timeline",
                                    icon = Icons.Rounded.History,
                                    accentColor = DeepNavy,
                                    accentBg = MedicalBlueLight,
                                    onClick = {
                                        val firstId = uiState.emergencies.firstOrNull()?.id ?: ""
                                        if (firstId.isNotBlank()) onOpenTimeline(firstId)
                                        else onOpenEmergencies(null)
                                    }
                                )
                                HospitalActionCard(
                                    modifier = Modifier.weight(1f),
                                    title = "Hospital Profile",
                                    subtitle = "Facility & status",
                                    icon = Icons.Rounded.Person,
                                    accentColor = TealAccent,
                                    accentBg = TealLight,
                                    onClick = onOpenProfile
                                )
                            }
                        }
                    }

                    // Section 3E: Recent Activity Timeline
                    item {
                        HospitalSectionHeader(title = "Recent Activity")
                        Spacer(modifier = Modifier.height(10.dp))
                        if (recentActivities.isEmpty()) {
                            EmptyStateCard(
                                icon = Icons.Rounded.Timeline,
                                title = "No Recent Activity",
                                subtitle = "Dispatches, admissions, and incoming alerts will populate this timeline."
                            )
                        } else {
                            HospitalCard(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    recentActivities.forEachIndexed { idx, event ->
                                        val icon = when (event.type) {
                                            NotificationType.AMBULANCE_DISPATCHED -> Icons.Rounded.LocalShipping
                                            NotificationType.PATIENT_ADMITTED -> Icons.Rounded.Hotel
                                            NotificationType.EMERGENCY_ACCEPTED -> Icons.Rounded.CheckCircle
                                            NotificationType.NEW_EMERGENCY -> Icons.Rounded.NotificationsActive
                                        }
                                        EmergencyTimelineItem(
                                            title = event.title,
                                            subtitle = event.subtitle,
                                            timestamp = event.timestamp,
                                            icon = icon,
                                            isCompleted = event.type != NotificationType.NEW_EMERGENCY,
                                            isCurrent = idx == 0,
                                            isLast = idx == recentActivities.lastIndex
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item { Spacer(modifier = Modifier.height(8.dp)) }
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
}

@Composable
private fun DrawerMenuItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    NavigationDrawerItem(
        label = { Text(label, fontWeight = FontWeight.Medium) },
        selected = selected,
        onClick = onClick,
        icon = { Icon(icon, contentDescription = null) },
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp),
        colors = NavigationDrawerItemDefaults.colors(
            selectedContainerColor = MedicalBlueLight,
            selectedIconColor = MedicalBlue,
            selectedTextColor = DeepNavy,
            unselectedIconColor = TextSecondary,
            unselectedTextColor = TextPrimary
        )
    )
}
