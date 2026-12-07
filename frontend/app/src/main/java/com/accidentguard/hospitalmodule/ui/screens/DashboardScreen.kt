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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.accidentguard.hospitalmodule.data.HospitalUiState
import com.accidentguard.hospitalmodule.models.EmergencyAlert
import com.accidentguard.hospitalmodule.models.EmergencySeverity
import com.accidentguard.hospitalmodule.theme.BackgroundColor
import com.accidentguard.hospitalmodule.theme.DangerRed
import com.accidentguard.hospitalmodule.theme.DangerRedBg
import com.accidentguard.hospitalmodule.theme.DarkPurple
import com.accidentguard.hospitalmodule.theme.DividerColor
import com.accidentguard.hospitalmodule.theme.LightPurple
import com.accidentguard.hospitalmodule.theme.PrimaryPurple
import com.accidentguard.hospitalmodule.theme.SuccessGreen
import com.accidentguard.hospitalmodule.theme.SuccessGreenBg
import com.accidentguard.hospitalmodule.theme.TextPrimary
import com.accidentguard.hospitalmodule.theme.TextSecondary
import com.accidentguard.hospitalmodule.theme.WarningOrange
import com.accidentguard.hospitalmodule.theme.WarningOrangeBg
import com.accidentguard.hospitalmodule.theme.White
import com.accidentguard.hospitalmodule.ui.components.HospitalBottomBar
import com.accidentguard.hospitalmodule.ui.components.HospitalCard
import com.accidentguard.hospitalmodule.ui.components.HospitalGradientTopBar
import com.accidentguard.hospitalmodule.ui.components.NotificationBellWithBadge
import com.accidentguard.hospitalmodule.ui.components.SeverityBadge
import kotlinx.coroutines.launch

@Composable
fun DashboardScreen(
    uiState: HospitalUiState,
    currentRoute: String,
    onNavigateBottomTab: (String) -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenEmergencies: (String?) -> Unit,
    onOpenEmergencyDetail: (String) -> Unit,
    onOpenAmbulances: (String?) -> Unit,
    onOpenDispatchTracking: () -> Unit,
    onOpenAdmissions: () -> Unit,
    onOpenProfile: () -> Unit,
    onExitHospitalModule: (() -> Unit)? = null
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val recentAlerts = uiState.emergencies.take(3)

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = White,
                modifier = Modifier.width(290.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.verticalGradient(listOf(DarkPurple, PrimaryPurple)))
                        .padding(horizontal = 20.dp, vertical = 24.dp)
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(White.copy(alpha = 0.2f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LocalHospital,
                                contentDescription = null,
                                tint = White,
                                modifier = Modifier.size(26.dp)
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
                            text = "${uiState.hospitalProfile.city}, ${uiState.hospitalProfile.state}",
                            color = White.copy(alpha = 0.85f),
                            fontSize = 13.sp
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                DrawerMenuItem("Dashboard", Icons.Filled.LocalHospital, true) {
                    scope.launch { drawerState.close() }
                }
                DrawerMenuItem("Emergency Alerts", Icons.Filled.Warning, false) {
                    scope.launch { drawerState.close() }
                    onOpenEmergencies(null)
                }
                DrawerMenuItem("Dispatch Tracking", Icons.Filled.LocalShipping, false) {
                    scope.launch { drawerState.close() }
                    onOpenDispatchTracking()
                }
                DrawerMenuItem("Ambulance Fleet", Icons.Filled.DirectionsCar, false) {
                    scope.launch { drawerState.close() }
                    onOpenAmbulances(null)
                }
                DrawerMenuItem("Patient Admissions", Icons.Filled.Hotel, false) {
                    scope.launch { drawerState.close() }
                    onOpenAdmissions()
                }
                DrawerMenuItem("Notifications", Icons.Filled.Notifications, false) {
                    scope.launch { drawerState.close() }
                    onOpenNotifications()
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = DividerColor)
                DrawerMenuItem("Hospital Profile", Icons.Filled.Person, false) {
                    scope.launch { drawerState.close() }
                    onOpenProfile()
                }
                if (onExitHospitalModule != null) {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = DividerColor)
                    DrawerMenuItem("Logout", Icons.AutoMirrored.Filled.Logout, false) {
                        scope.launch { drawerState.close() }
                        onExitHospitalModule()
                    }
                }
            }
        }
    ) {
        Scaffold(
            containerColor = BackgroundColor,
            topBar = {
                HospitalGradientTopBar(
                    title = uiState.hospitalProfile.name,
                    subtitle = "${uiState.hospitalProfile.city}, ${uiState.hospitalProfile.state}",
                    navigationIcon = Icons.Filled.Menu,
                    onNavigationClick = { scope.launch { drawerState.open() } },
                    actions = {
                        androidx.compose.material3.Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = White.copy(alpha = 0.18f),
                            modifier = Modifier.padding(end = 4.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .background(SuccessGreen, CircleShape)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "LIVE",
                                    color = White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        NotificationBellWithBadge(
                            unreadCount = uiState.unreadNotificationsCount,
                            onClick = onOpenNotifications
                        )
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
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Text(
                        text = "Good Morning",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary,
                        modifier = Modifier.padding(top = 2.dp, bottom = 4.dp)
                    )
                }

                // 2x2 Summary KPI Cards
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            DashboardStatCard(
                                modifier = Modifier.weight(1f),
                                count = uiState.pendingAlertsCount.toString(),
                                label = "Pending Alerts",
                                icon = Icons.Filled.NotificationsActive,
                                iconTint = DangerRed,
                                iconBg = DangerRedBg,
                                onClick = { onOpenEmergencies("Pending") }
                            )
                            DashboardStatCard(
                                modifier = Modifier.weight(1f),
                                count = uiState.activeDispatchesCount.toString(),
                                label = "Active\nDispatches",
                                icon = Icons.Filled.LocalShipping,
                                iconTint = PrimaryPurple,
                                iconBg = LightPurple,
                                onClick = onOpenDispatchTracking
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            DashboardStatCard(
                                modifier = Modifier.weight(1f),
                                count = uiState.availableAmbulancesCount.toString(),
                                label = "Available\nAmbulances",
                                icon = Icons.Filled.DirectionsCar,
                                iconTint = SuccessGreen,
                                iconBg = SuccessGreenBg,
                                onClick = { onOpenAmbulances("Available") }
                            )
                            DashboardStatCard(
                                modifier = Modifier.weight(1f),
                                count = uiState.admittedPatientsCount.toString(),
                                label = "Admitted\nPatients",
                                icon = Icons.Filled.Hotel,
                                iconTint = PrimaryPurple,
                                iconBg = LightPurple,
                                onClick = onOpenAdmissions
                            )
                        }
                    }
                }

                // Recent Emergency Alerts Header
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Recent Emergency Alerts",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = "View All",
                            color = PrimaryPurple,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .clickable { onOpenEmergencies(null) }
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                    }
                }

                items(recentAlerts, key = { it.id }) { alert ->
                    RecentEmergencyCard(
                        alert = alert,
                        onClick = { onOpenEmergencyDetail(alert.id) }
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(6.dp))
                }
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
            selectedContainerColor = LightPurple,
            selectedIconColor = PrimaryPurple,
            selectedTextColor = PrimaryPurple,
            unselectedIconColor = TextSecondary,
            unselectedTextColor = TextPrimary
        )
    )
}

@Composable
private fun DashboardStatCard(
    count: String,
    label: String,
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    HospitalCard(
        modifier = modifier,
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(iconBg, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = iconTint,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = count,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = TextSecondary,
                lineHeight = 17.sp
            )
        }
    }
}

@Composable
private fun RecentEmergencyCard(
    alert: EmergencyAlert,
    onClick: () -> Unit
) {
    val (iconTint, iconBg) = when (alert.severity) {
        EmergencySeverity.HIGH -> DangerRed to DangerRedBg
        EmergencySeverity.MEDIUM -> WarningOrange to WarningOrangeBg
        EmergencySeverity.LOW -> SuccessGreen to SuccessGreenBg
    }
    val victimText = if (alert.victimsCount == 1) "1 victim" else "${alert.victimsCount} victims"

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
                    text = "$victimText â€¢ ${alert.timeAgo}",
                    fontSize = 13.sp,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = alert.location,
                    fontSize = 12.sp,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            SeverityBadge(severity = alert.severity)
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "Open",
                tint = TextSecondary
            )
        }
    }
}
