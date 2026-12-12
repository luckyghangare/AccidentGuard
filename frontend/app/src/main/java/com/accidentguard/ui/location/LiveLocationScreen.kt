package com.accidentguard.ui.location

import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.navigation.NavController
import com.accidentguard.R
import com.accidentguard.ui.components.MonitoringStatusIndicator
import com.accidentguard.ui.components.UserBottomNavigation
import com.accidentguard.ui.components.UserTopBar
import com.accidentguard.ui.navigation.Screen
import com.accidentguard.ui.theme.*
import com.accidentguard.viewmodel.LocationViewModel
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import java.util.Locale

@Composable
fun LiveLocationScreen(
    navController: NavController,
    viewModel: LocationViewModel
) {
    val colors = LocalUserColors.current
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        Configuration.getInstance().load(context, context.getSharedPreferences("osmdroid", Context.MODE_PRIVATE))
        Configuration.getInstance().userAgentValue = context.packageName
    }

    val mapView = remember { MapView(context) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mapView.onDetach()
        }
    }

    val hasGpsReady = state.isGpsEnabled && state.hasPermission
    val currentGeoPoint = GeoPoint(state.latitude, state.longitude)

    fun fitAllMarkers() {
        val points = mutableListOf<GeoPoint>()
        points.add(currentGeoPoint)
        state.accidents.forEach { points.add(GeoPoint(it.latitude, it.longitude)) }
        state.hospitals.forEach { points.add(GeoPoint(it.latitude, it.longitude)) }
        state.emergencyAlerts.forEach { points.add(GeoPoint(it.latitude, it.longitude)) }

        if (points.size > 1) {
            val box = BoundingBox.fromGeoPoints(points)
            mapView.zoomToBoundingBox(box, true, 140)
        } else {
            mapView.controller.animateTo(currentGeoPoint)
            mapView.controller.setZoom(16.5)
        }
    }

    var initialFitPerformed by remember { mutableStateOf(false) }
    LaunchedEffect(state.accidents, state.hospitals) {
        if (!initialFitPerformed && (state.accidents.isNotEmpty() || state.hospitals.isNotEmpty())) {
            fitAllMarkers()
            initialFitPerformed = true
        }
    }

    LaunchedEffect(state.latitude, state.longitude) {
        if (state.isTrackingActive && !state.isLoading) {
            mapView.controller.animateTo(currentGeoPoint)
        }
    }

    Scaffold(
        topBar = {
            UserTopBar(
                title = "Live GPS Location",
                subtitle = "${state.hospitals.size} nearby hospitals · ${state.emergencyAlerts.size} active alerts",
                onBackClick = {
                    if (!navController.popBackStack()) {
                        navController.navigate(Screen.Dashboard.route)
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.fetchSafetyData(true) }) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Refresh Map Data",
                            tint = Color.White
                        )
                    }
                }
            )
        },
        bottomBar = { UserBottomNavigation(navController = navController) },
        containerColor = colors.background
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            AndroidView(
                factory = {
                    mapView.apply {
                        setTileSource(TileSourceFactory.MAPNIK)
                        setMultiTouchControls(true)
                        controller.setZoom(15.0)
                        controller.setCenter(currentGeoPoint)
                    }
                },
                update = { view ->
                    view.overlays.clear()

                    val userMarker = Marker(view).apply {
                        position = currentGeoPoint
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                        title = "Your Vehicle Location"
                        snippet = if (hasGpsReady) "GPS Active (${state.accuracy.toInt()}m)" else "Last Known Location"
                        icon = ContextCompat.getDrawable(context, R.drawable.ic_user_location)
                    }
                    view.overlays.add(userMarker)

                    state.accidents.forEach { accident ->
                        val accidentMarker = Marker(view).apply {
                            position = GeoPoint(accident.latitude, accident.longitude)
                            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                            title = "Accident Reported"
                            snippet = "Impact: ${accident.impactG}G at ${accident.timeStr}"
                            icon = ContextCompat.getDrawable(context, R.drawable.ic_accident)
                        }
                        view.overlays.add(accidentMarker)
                    }

                    state.emergencyAlerts.forEach { alert ->
                        val alertMarker = Marker(view).apply {
                            position = GeoPoint(alert.latitude, alert.longitude)
                            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                            title = "EMERGENCY: ${alert.status}"
                            snippet = "Driver: ${alert.victim.userName} (${alert.damageSeverity})"
                            icon = ContextCompat.getDrawable(context, R.drawable.ic_emergency)
                        }
                        view.overlays.add(alertMarker)
                    }

                    state.hospitals.forEach { hospital ->
                        val hospMarker = Marker(view).apply {
                            position = GeoPoint(hospital.latitude, hospital.longitude)
                            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                            title = hospital.name
                            snippet = "${hospital.address}\nAmbulances: ${hospital.availableAmbulances}/${hospital.totalAmbulances}"
                            icon = ContextCompat.getDrawable(context, R.drawable.ic_hospital)
                        }
                        view.overlays.add(hospMarker)
                    }

                    view.invalidate()
                },
                modifier = Modifier.fillMaxSize()
            )

            // Top Map Status Pills + GPS Unavailable Banner
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (state.isSafetyLoading) {
                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(999.dp)),
                        color = UserElectricBlue
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = colors.cardSurface.copy(alpha = 0.95f),
                        border = BorderStroke(1.dp, colors.cardBorder),
                        shadowElevation = 3.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MonitoringStatusIndicator(
                                label = if (hasGpsReady) state.gpsStatus.uppercase() else "GPS UNAVAILABLE",
                                color = if (hasGpsReady) UserSafeGreen else UserWarningOrange,
                                isLivePulse = hasGpsReady && state.isTrackingActive
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = colors.cardSurface.copy(alpha = 0.95f),
                        border = BorderStroke(1.dp, colors.cardBorder),
                        shadowElevation = 3.dp
                    ) {
                        Text(
                            text = "${state.hospitals.size} Hospitals",
                            color = colors.textPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                }

                if (!hasGpsReady) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = colors.cardSurface.copy(alpha = 0.96f)),
                        border = BorderStroke(1.dp, UserWarningOrange)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.GpsOff,
                                contentDescription = null,
                                tint = UserWarningOrange
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (!state.hasPermission) "Location Permission Needed" else "GPS Disabled",
                                    color = colors.textPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Enable GPS to broadcast live coordinates.",
                                    color = colors.textSecondary,
                                    fontSize = 11.sp
                                )
                            }
                            TextButton(
                                onClick = {
                                    if (!state.hasPermission) {
                                        navController.navigate(Screen.PermissionRequired.route)
                                    } else {
                                        context.startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
                                    }
                                }
                            ) {
                                Text("Enable", color = UserElectricBlue, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                state.safetyErrorMessage?.let { errMsg ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = colors.dangerSoftBg,
                        border = BorderStroke(1.dp, UserDangerRed.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = errMsg,
                            color = UserDangerRed,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            // Bottom Floating Telemetry Card + Map Controls
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SmallFloatingActionButton(
                        onClick = { fitAllMarkers() },
                        containerColor = colors.cardSurface,
                        contentColor = UserElectricBlue,
                        shape = CircleShape
                    ) {
                        Icon(Icons.Rounded.ZoomOutMap, contentDescription = "Fit All Markers")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    FloatingActionButton(
                        onClick = {
                            mapView.controller.animateTo(currentGeoPoint)
                            mapView.controller.setZoom(17.0)
                        },
                        containerColor = UserElectricBlue,
                        contentColor = Color.White,
                        shape = CircleShape
                    ) {
                        Icon(Icons.Rounded.MyLocation, contentDescription = "Recenter")
                    }
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = colors.cardSurface),
                    border = BorderStroke(1.dp, colors.cardBorder),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "LATITUDE / LONGITUDE",
                                    color = colors.textMuted,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.6.sp
                                )
                                Text(
                                    text = if (hasGpsReady || state.latitude != 0.0) {
                                        String.format(Locale.US, "%.5f°, %.5f°", state.latitude, state.longitude)
                                    } else {
                                        "Unavailable"
                                    },
                                    color = colors.textPrimary,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "ACCURACY",
                                    color = colors.textMuted,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (hasGpsReady) "${state.accuracy.toInt()} m" else "--",
                                    color = UserTeal,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider(color = colors.divider)
                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Schedule,
                                    contentDescription = null,
                                    tint = colors.textSecondary,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "Updated: ${state.lastUpdatedText}",
                                    color = colors.textSecondary,
                                    fontSize = 12.sp
                                )
                            }

                            Button(
                                onClick = {
                                    if (state.isTrackingActive) viewModel.stopTracking() else viewModel.startTracking()
                                },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (state.isTrackingActive) UserDangerRed else UserSafeGreen
                                ),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                modifier = Modifier.height(34.dp)
                            ) {
                                Text(
                                    text = if (state.isTrackingActive) "Pause Tracking" else "Start Tracking",
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
