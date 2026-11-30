package com.accidentguard.ui.crash

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.accidentguard.R
import com.accidentguard.ui.components.BottomNavigationBar
import com.accidentguard.ui.navigation.Screen
import com.accidentguard.ui.theme.*
import com.accidentguard.viewmodel.CrashViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CrashAlertScreen(
    navController: NavController,
    viewModel: CrashViewModel
) {
    val state by viewModel.uiState.collectAsState()

    // Automatically trigger simulated crash if navigated directly to alert
    LaunchedEffect(Unit) {
        if (!state.isCrashDetected) {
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

    // Background is dark crimson/red gradient matching mockup Screen 8
    val isEmergencyActive = state.isCrashDetected && !state.isCancelled

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                if (isEmergencyActive) {
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF991B1B),
                            Color(0xFFDC2626),
                            Color(0xFF7F1D1D),
                            Color(0xFF450A0A)
                        )
                    )
                } else {
                    Brush.verticalGradient(listOf(CanvasBackground, CanvasBackground))
                }
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = if (isEmergencyActive) Color.White else TextPrimary
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Accident Detected",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isEmergencyActive) Color.White else TextPrimary
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (isEmergencyActive) {
                // Red Glowing Warning Circle with White Crash Car Icon
                Box(
                    modifier = Modifier
                        .size(110.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(86.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.35f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_crash_cars),
                            contentDescription = "Crash Icon",
                            tint = Color.White,
                            modifier = Modifier.size(52.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                Text(
                    text = "A possible crash has been\nidentified. Do you need\nemergency help?",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    lineHeight = 26.sp
                )

                Spacer(modifier = Modifier.height(36.dp))

                // Circular Animated Countdown Ring
                Box(
                    modifier = Modifier
                        .size(130.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.15f))
                        .border(
                            width = 4.dp,
                            color = Color.White.copy(alpha = 0.8f),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${state.countdownSeconds}s",
                        fontSize = 38.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                // Action Button 1: Solid White Button with Red Text & Paper Plane Icon
                Button(
                    onClick = {
                        // Immediately navigate to Emergency Timeline with sample/live incident ID
                        navController.navigate(Screen.EmergencyTimeline.createRoute("ACC-2025-0342"))
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = EmergencyRed
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Send,
                        contentDescription = null,
                        tint = EmergencyRed,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Send Emergency Alert",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = EmergencyRed
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Action Button 2: Outlined "I'm Safe (Cancel)"
                OutlinedButton(
                    onClick = {
                        viewModel.cancelEmergencyAlert()
                        navController.popBackStack()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Color.White
                    ),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, Color.White.copy(alpha = 0.8f))
                ) {
                    Text(
                        text = "I'm Safe (Cancel)",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
            } else {
                // Cancelled or Monitoring Standby
                Spacer(modifier = Modifier.height(60.dp))
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = ActiveGreen,
                    modifier = Modifier.size(72.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Emergency Alert Cancelled",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "You are marked safe. No notifications were dispatched.",
                    fontSize = 14.sp,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(32.dp))
                Button(
                    onClick = { viewModel.triggerSimulatedCrash() },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandPurplePrimary)
                ) {
                    Text("Trigger Test Alert")
                }
            }
        }
    }
}
