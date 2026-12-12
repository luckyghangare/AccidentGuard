package com.accidentguard.ui.crash

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.accidentguard.ui.components.MonitoringStatusIndicator
import com.accidentguard.ui.navigation.Screen
import com.accidentguard.ui.theme.*
import com.accidentguard.viewmodel.CrashViewModel
import com.accidentguard.viewmodel.LocationViewModel
import java.util.Locale

@Composable
fun CrashAlertScreen(
    navController: NavController,
    viewModel: CrashViewModel
) {
    val colors = LocalUserColors.current
    val state by viewModel.uiState.collectAsState()
    val locationViewModel: LocationViewModel = viewModel()
    val locationState by locationViewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        if (!state.isCrashDetected && !state.isSent && !state.isCancelled) {
            viewModel.triggerSimulatedCrash()
        }
    }

    LaunchedEffect(state.activeCallSessionId, state.livekitToken, state.livekitUrl) {
        val sessionId = state.activeCallSessionId
        val token = state.livekitToken
        val url = state.livekitUrl

        if (sessionId != null && token != null && url != null) {
            navController.navigate(Screen.ActiveCall.createRoute(sessionId, token, url, "Emergency (Victim)")) {
                popUpTo(Screen.CrashAlert.route) { inclusive = false }
            }
        } else if (sessionId != null) {
            navController.navigate(Screen.ActiveCallTransition.createRoute(sessionId))
        }
    }

    val isEmergencyActive = (state.isCrashDetected || state.isSent) && !state.isCancelled
    val hasGpsReady = locationState.isGpsEnabled && locationState.hasPermission

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                if (isEmergencyActive) {
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF7F1D1D),
                            Color(0xFFB91C1C),
                            Color(0xFF991B1B),
                            UserDeepNavy
                        )
                    )
                } else {
                    Brush.verticalGradient(listOf(colors.background, colors.background))
                }
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { navController.popBackStack() },
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            if (isEmergencyActive) Color.White.copy(alpha = 0.16f) else colors.cardElevated
                        )
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = if (isEmergencyActive) Color.White else colors.textPrimary
                    )
                }

                MonitoringStatusIndicator(
                    label = when {
                        state.isSent -> "SOS CONFIRMED"
                        state.isSending -> "SENDING"
                        state.isCancelled -> "CANCELLED"
                        else -> "COUNTDOWN"
                    },
                    color = when {
                        state.isSent -> UserSafeGreen
                        state.isCancelled -> UserWarningOrange
                        else -> Color.White
                    },
                    isLivePulse = isEmergencyActive && !state.isSent
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            if (isEmergencyActive) {
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.14f),
                    modifier = Modifier.size(164.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        val animatedProgress by animateFloatAsState(
                            targetValue = if (state.isSent) 1f else (state.countdownSeconds / 10f).coerceIn(0f, 1f),
                            animationSpec = tween(450),
                            label = "sosProgress"
                        )
                        CircularProgressIndicator(
                            progress = { animatedProgress },
                            modifier = Modifier.size(152.dp),
                            color = if (state.isSent) UserSafeGreen else Color.White,
                            trackColor = Color.White.copy(alpha = 0.2f),
                            strokeWidth = 8.dp
                        )
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            if (state.isSending) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    modifier = Modifier.size(36.dp)
                                )
                            } else if (state.isSent) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Sent",
                                    tint = Color.White,
                                    modifier = Modifier.size(48.dp)
                                )
                                Text(
                                    text = "SENT",
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp
                                )
                            } else {
                                Text(
                                    text = "${state.countdownSeconds}s",
                                    color = Color.White,
                                    fontSize = 42.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = "AUTO SOS",
                                    color = Color.White.copy(alpha = 0.8f),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                Text(
                    text = if (state.isSent) "Emergency Alert Dispatched" else "Emergency SOS Activated",
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = state.alertStatusMessage,
                    color = Color.White.copy(alpha = 0.88f),
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Telemetry & GPS Confirmation Card
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = Color.Black.copy(alpha = 0.25f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SosDetailRow(
                            icon = Icons.Rounded.GpsFixed,
                            label = "GPS Status",
                            value = if (hasGpsReady) {
                                String.format(Locale.US, "%.4f, %.4f", locationState.latitude, locationState.longitude)
                            } else {
                                "GPS disabled — fallback active"
                            }
                        )
                        SosDetailRow(
                            icon = Icons.Rounded.DirectionsCar,
                            label = "Vehicle",
                            value = state.vehicleName
                        )
                        SosDetailRow(
                            icon = Icons.Rounded.Sensors,
                            label = "Impact Telemetry",
                            value = "${state.impactG}G"
                        )
                        state.reportedAccidentId?.let { id ->
                            SosDetailRow(
                                icon = Icons.Rounded.ConfirmationNumber,
                                label = "Incident ID",
                                value = "ACC-LIVE-$id"
                            )
                        }
                    }
                }

                if (!state.errorMessage.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFF450A0A),
                        border = BorderStroke(1.dp, UserWarningOrange)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ErrorOutline,
                                contentDescription = null,
                                tint = UserWarningOrange
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = state.errorMessage!!,
                                color = Color.White,
                                fontSize = 12.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                if (state.isSent && state.reportedAccidentId != null) {
                    Button(
                        onClick = {
                            navController.navigate(
                                Screen.EmergencyTimeline.createRoute("ACC-LIVE-${state.reportedAccidentId}")
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = UserCriticalRed
                        )
                    ) {
                        Icon(Icons.Rounded.Timeline, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Track Hospital & Ambulance",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                } else {
                    Button(
                        onClick = { viewModel.sendImmediateEmergencyAlert() },
                        enabled = !state.isSending,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = UserCriticalRed
                        )
                    ) {
                        if (state.isSending) {
                            CircularProgressIndicator(
                                color = UserCriticalRed,
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Sending Alert...", fontWeight = FontWeight.Bold)
                        } else {
                            Icon(Icons.Rounded.Send, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (state.errorMessage != null) "Retry Emergency SOS" else "Send Emergency Alert Now",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedButton(
                    onClick = {
                        viewModel.cancelEmergencyAlert()
                        navController.popBackStack()
                    },
                    enabled = !state.isSending,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.78f))
                ) {
                    Text(
                        text = "I'm Safe — Cancel Alert",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                Spacer(modifier = Modifier.height(48.dp))
                Box(
                    modifier = Modifier
                        .size(88.dp)
                        .clip(CircleShape)
                        .background(colors.safeSoftBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = UserSafeGreen,
                        modifier = Modifier.size(52.dp)
                    )
                }
                Spacer(modifier = Modifier.height(18.dp))
                Text(
                    text = "Emergency Alert Cancelled",
                    color = colors.textPrimary,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "You are marked safe and alert countdown stopped.",
                    color = colors.textSecondary,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(28.dp))
                Button(
                    onClick = { viewModel.triggerSimulatedCrash() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = UserDangerRed)
                ) {
                    Text("Activate SOS Countdown", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun SosDetailRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.8f),
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                color = Color.White.copy(alpha = 0.78f),
                fontSize = 12.sp
            )
        }
        Text(
            text = value,
            color = Color.White,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
