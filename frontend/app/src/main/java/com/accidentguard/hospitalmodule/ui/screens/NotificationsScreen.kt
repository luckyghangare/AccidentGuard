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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.accidentguard.hospitalmodule.data.HospitalUiState
import com.accidentguard.hospitalmodule.models.HospitalNotification
import com.accidentguard.hospitalmodule.models.NotificationType
import com.accidentguard.hospitalmodule.theme.BackgroundColor
import com.accidentguard.hospitalmodule.theme.DangerRed
import com.accidentguard.hospitalmodule.theme.DangerRedBg
import com.accidentguard.hospitalmodule.theme.LightPurple
import com.accidentguard.hospitalmodule.theme.PrimaryPurple
import com.accidentguard.hospitalmodule.theme.SuccessGreen
import com.accidentguard.hospitalmodule.theme.SuccessGreenBg
import com.accidentguard.hospitalmodule.theme.TextMuted
import com.accidentguard.hospitalmodule.theme.TextPrimary
import com.accidentguard.hospitalmodule.theme.TextSecondary
import com.accidentguard.hospitalmodule.theme.White
import com.accidentguard.hospitalmodule.ui.components.EmptyStateCard
import com.accidentguard.hospitalmodule.ui.components.FilterTabItem
import com.accidentguard.hospitalmodule.ui.components.HospitalCard
import com.accidentguard.hospitalmodule.ui.components.HospitalGradientTopBar
import com.accidentguard.hospitalmodule.ui.components.SegmentedFilterRow

@Composable
fun NotificationsScreen(
    uiState: HospitalUiState,
    onBack: () -> Unit,
    onMarkAllRead: () -> Unit,
    onNotificationClick: (HospitalNotification) -> Unit
) {
    var selectedTab by remember { mutableStateOf("All") }

    val allCount = uiState.notifications.size
    val unreadCount = uiState.unreadNotificationsCount

    val filtered = remember(uiState.notifications, selectedTab) {
        if (selectedTab == "Unread") {
            uiState.notifications.filter { !it.isRead }
        } else {
            uiState.notifications
        }
    }

    Scaffold(
        containerColor = BackgroundColor,
        topBar = {
            HospitalGradientTopBar(
                title = "Notifications",
                onNavigationClick = onBack,
                actions = {
                    if (unreadCount > 0) {
                        IconButton(onClick = onMarkAllRead) {
                            Icon(
                                imageVector = Icons.Filled.DoneAll,
                                contentDescription = "Mark all read",
                                tint = White
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            SegmentedFilterRow(
                tabs = listOf(
                    FilterTabItem("All", "All ($allCount)"),
                    FilterTabItem("Unread", "Unread ($unreadCount)")
                ),
                selectedKey = selectedTab,
                onSelect = { selectedTab = it }
            )

            if (filtered.isEmpty()) {
                Box(modifier = Modifier.padding(16.dp)) {
                    EmptyStateCard(
                        icon = Icons.Filled.NotificationsNone,
                        title = "No unread notifications",
                        subtitle = "You're all caught up with hospital alerts."
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filtered, key = { it.id }) { notification ->
                        NotificationCard(
                            notification = notification,
                            onClick = { onNotificationClick(notification) }
                        )
                    }
                    item { Spacer(modifier = Modifier.height(12.dp)) }
                }
            }
        }
    }
}

@Composable
private fun NotificationCard(
    notification: HospitalNotification,
    onClick: () -> Unit
) {
    val (icon, tint, bg) = when (notification.type) {
        NotificationType.NEW_EMERGENCY -> Triple(Icons.Filled.Warning, DangerRed, DangerRedBg)
        NotificationType.AMBULANCE_DISPATCHED -> Triple(Icons.Filled.LocalShipping, PrimaryPurple, LightPurple)
        NotificationType.PATIENT_ADMITTED -> Triple(Icons.Filled.Hotel, PrimaryPurple, LightPurple)
        NotificationType.EMERGENCY_ACCEPTED -> Triple(Icons.Filled.CheckCircle, SuccessGreen, SuccessGreenBg)
    }

    HospitalCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        containerColor = if (notification.isRead) White else Color(0xFFFCF9FF)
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
                    .background(bg, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = notification.title,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        modifier = Modifier.weight(1f, fill = false),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!notification.isRead) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(DangerRed, CircleShape)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = notification.subtitle,
                    fontSize = 13.sp,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = notification.timestamp,
                    fontSize = 12.sp,
                    color = TextMuted
                )
            }

            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "Open",
                tint = TextSecondary
            )
        }
    }
}
