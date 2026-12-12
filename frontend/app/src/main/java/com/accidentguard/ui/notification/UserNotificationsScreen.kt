package com.accidentguard.ui.notification

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.accidentguard.ui.components.NotificationCard
import com.accidentguard.ui.components.UserBottomNavigation
import com.accidentguard.ui.components.UserTopBar
import com.accidentguard.ui.navigation.Screen
import com.accidentguard.ui.theme.*
import com.accidentguard.viewmodel.AccidentViewModel
import com.accidentguard.viewmodel.ContactViewModel
import com.accidentguard.viewmodel.UserEmergencySyncViewModel

private data class UserNotificationEvent(
    val id: String,
    val title: String,
    val message: String,
    val timestamp: String,
    val category: String,
    val accentColor: Color,
    val icon: ImageVector,
    val targetRoute: String
)

@Composable
fun UserNotificationsScreen(
    navController: NavController
) {
    val colors = LocalUserColors.current
    val syncViewModel: UserEmergencySyncViewModel = viewModel()
    val accidentViewModel: AccidentViewModel = viewModel()
    val contactViewModel: ContactViewModel = viewModel()

    val syncedList by syncViewModel.syncedEmergencies.collectAsState()
    val accidentState by accidentViewModel.uiState.collectAsState()
    val contactState by contactViewModel.uiState.collectAsState()

    val readIds = remember { mutableStateMapOf<String, Boolean>() }

    val events = remember(syncedList, accidentState.accidents, contactState.receivedInvitations) {
        val list = mutableListOf<UserNotificationEvent>()

        contactState.receivedInvitations.forEach { invite ->
            list.add(
                UserNotificationEvent(
                    id = "inv-${invite.id}",
                    title = "Emergency Contact Invitation",
                    message = "${invite.name} (${invite.phoneNumber}) invited you as an emergency contact.",
                    timestamp = "Pending",
                    category = "Contacts",
                    accentColor = UserTeal,
                    icon = Icons.Rounded.PersonAdd,
                    targetRoute = Screen.EmergencyContacts.route
                )
            )
        }

        syncedList.forEach { item ->
            val statusClean = item.hospitalStatus.replace('_', ' ')
            val (accent, icon) = when (item.hospitalStatus.uppercase()) {
                "CANCELLED" -> UserWarningOrange to Icons.Rounded.Cancel
                "REJECTED" -> UserCriticalRed to Icons.Rounded.ReportProblem
                "DISPATCHED", "ON_THE_WAY" -> UserElectricBlue to Icons.Rounded.LocalShipping
                "ADMITTED", "DISCHARGED", "COMPLETED" -> UserSafeGreen to Icons.Rounded.LocalHospital
                else -> UserDangerRed to Icons.Rounded.Sos
            }
            val msg = buildString {
                append("${item.hospitalName} · Status: $statusClean")
                if (!item.ambulanceNumber.isNullOrBlank()) {
                    append(" · Ambulance ${item.ambulanceNumber}")
                }
            }
            list.add(
                UserNotificationEvent(
                    id = "sync-${item.emergencyId}",
                    title = "Incident ${item.emergencyId}",
                    message = msg,
                    timestamp = item.dateTime.ifBlank { "Live" },
                    category = "Emergency Sync",
                    accentColor = accent,
                    icon = icon,
                    targetRoute = Screen.EmergencyTimeline.createRoute(item.emergencyId)
                )
            )
        }

        accidentState.accidents.forEach { acc ->
            val syncKey = "sync-ACC-${acc.id}"
            val alreadyInSync = list.any { it.id == syncKey || it.id == "sync-ACC-LIVE-${acc.id}" }
            if (!alreadyInSync) {
                list.add(
                    UserNotificationEvent(
                        id = "acc-${acc.id}",
                        title = "Recorded Alert ACC-${acc.id}",
                        message = "Status: ${acc.status} · Impact: ${acc.impactG}G",
                        timestamp = "${acc.dateStr}, ${acc.timeStr}",
                        category = "Safety History",
                        accentColor = UserElectricBlue,
                        icon = Icons.Rounded.History,
                        targetRoute = Screen.EmergencyTimeline.createRoute("ACC-${acc.id}")
                    )
                )
            }
        }
        list
    }

    val unreadCount = events.count { readIds[it.id] != true }

    Scaffold(
        topBar = {
            UserTopBar(
                title = "Notifications",
                subtitle = if (unreadCount > 0) "$unreadCount unread updates" else "All caught up",
                onBackClick = {
                    if (!navController.popBackStack()) {
                        navController.navigate(Screen.Dashboard.route)
                    }
                },
                actions = {
                    if (events.isNotEmpty() && unreadCount > 0) {
                        TextButton(
                            onClick = {
                                events.forEach { readIds[it.id] = true }
                            }
                        ) {
                            Text("Mark all read", color = UserTeal, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            )
        },
        bottomBar = { UserBottomNavigation(navController = navController) },
        containerColor = colors.background
    ) { padding ->
        if (events.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .clip(CircleShape)
                            .background(colors.iconSoftBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsNone,
                            contentDescription = null,
                            tint = UserElectricBlue,
                            modifier = Modifier.size(38.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "No Notifications Yet",
                        color = colors.textPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Real-time crash alerts, hospital dispatch updates, and emergency contact invitations appear here.",
                        color = colors.textSecondary,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(events, key = { it.id }) { event ->
                    val isUnread = readIds[event.id] != true
                    NotificationCard(
                        title = event.title,
                        message = event.message,
                        timestamp = event.timestamp,
                        category = event.category,
                        accentColor = event.accentColor,
                        icon = event.icon,
                        isUnread = isUnread,
                        onClick = {
                            readIds[event.id] = true
                            navController.navigate(event.targetRoute)
                        }
                    )
                }
            }
        }
    }
}
