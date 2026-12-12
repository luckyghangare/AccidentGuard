package com.accidentguard.ui.emergency

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.navigation.NavController
import androidx.lifecycle.viewmodel.compose.viewModel
import com.accidentguard.R
import com.accidentguard.ui.components.BottomNavigationBar
import com.accidentguard.ui.navigation.Screen
import com.accidentguard.ui.theme.*
import com.accidentguard.viewmodel.UserEmergencySyncViewModel
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AmbulanceTrackingScreen(
    navController: NavController,
    accidentId: String = "ACC-2025-0342"
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val syncViewModel: UserEmergencySyncViewModel = viewModel()
    val syncedList by syncViewModel.syncedEmergencies.collectAsState()
    val live = syncedList.find { it.emergencyId == accidentId }
        ?: syncedList.firstOrNull { it.hospitalStatus != "CANCELLED" }

    // Initialize Osmdroid Configuration safely
    LaunchedEffect(Unit) {
        Configuration.getInstance().load(context, context.getSharedPreferences("osmdroid", Context.MODE_PRIVATE))
        Configuration.getInstance().userAgentValue = context.packageName
    }

    val mapView = remember {
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            controller.setZoom(14.5)
        }
    }

    // Map Lifecycle observer - untouched map functionality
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

    // Coordinates: Emergency Location & Hospital & Ambulance (synced live)
    val accidentLocation = remember(live?.latitude, live?.longitude) {
        GeoPoint(live?.latitude ?: 23.2599, live?.longitude ?: 77.4126)
    }
    val hospitalLocation = remember(live?.hospitalLat, live?.hospitalLon) {
        GeoPoint(live?.hospitalLat ?: 23.2650, live?.hospitalLon ?: 77.4200)
    }
    val ambulanceLocation = remember(accidentLocation, hospitalLocation) {
        GeoPoint(
            (accidentLocation.latitude + hospitalLocation.latitude) / 2.0,
            (accidentLocation.longitude + hospitalLocation.longitude) / 2.0
        )
    }

    LaunchedEffect(mapView, accidentLocation, hospitalLocation, live?.ambulanceNumber, live?.hospitalName) {
        mapView.overlays.clear()
        mapView.controller.setCenter(ambulanceLocation)

        // Add ambulance marker
        val ambMarker = Marker(mapView).apply {
            position = ambulanceLocation
            title = "Ambulance ${live?.ambulanceNumber ?: "MP04 AB 1234"} (${live?.hospitalStatus ?: "En Route"})"
            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
        }
        mapView.overlays.add(ambMarker)

        // Add hospital marker
        val hospMarker = Marker(mapView).apply {
            position = hospitalLocation
            title = live?.hospitalName ?: "City Care Hospital"
            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
        }
        mapView.overlays.add(hospMarker)

        // Route line polyline
        val routeLine = Polyline().apply {
            addPoint(hospitalLocation)
            addPoint(ambulanceLocation)
            addPoint(accidentLocation)
            outlinePaint.color = android.graphics.Color.parseColor("#6C2DB9")
            outlinePaint.strokeWidth = 10f
        }
        mapView.overlays.add(routeLine)
        mapView.invalidate()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Ambulance Tracking",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        if (!navController.popBackStack()) {
                            navController.navigate(Screen.Dashboard.route)
                        }
                    }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BrandPurplePrimary)
            )
        },
        bottomBar = { BottomNavigationBar(navController = navController) },
        containerColor = CanvasBackground
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Horizontal Phase Stepper: Dispatched -> En Route -> Arrived -> Admitted
            val st = live?.hospitalStatus?.uppercase() ?: "ON_THE_WAY"
            val isDispatched = st in setOf("DISPATCHED", "ON_THE_WAY", "ARRIVED_AT_SCENE", "ARRIVED_AT_HOSPITAL", "ADMITTED", "COMPLETED")
            val isEnRouteDone = st in setOf("ARRIVED_AT_SCENE", "ARRIVED_AT_HOSPITAL", "ADMITTED", "COMPLETED")
            val isArrived = st in setOf("ARRIVED_AT_SCENE", "ARRIVED_AT_HOSPITAL", "ADMITTED", "COMPLETED")
            val isAdmitted = st in setOf("ADMITTED", "COMPLETED")

            Surface(
                color = Color.White,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PhaseChip("Dispatched", isDone = isDispatched, isActive = st == "DISPATCHED")
                    Box(modifier = Modifier.width(20.dp).height(2.dp).background(if (isDispatched) ActiveGreen else Color(0xFFE5E7EB)))
                    PhaseChip("En Route", isDone = isEnRouteDone, isActive = st == "ON_THE_WAY")
                    Box(modifier = Modifier.width(20.dp).height(2.dp).background(if (isArrived) ActiveGreen else Color(0xFFE5E7EB)))
                    PhaseChip("Arrived", isDone = isAdmitted, isActive = st == "ARRIVED_AT_SCENE" || st == "ARRIVED_AT_HOSPITAL")
                    Box(modifier = Modifier.width(20.dp).height(2.dp).background(if (isAdmitted) ActiveGreen else Color(0xFFE5E7EB)))
                    PhaseChip("Admitted", isDone = isAdmitted, isActive = isAdmitted)
                }
            }

            // Embedded Map View (Preserved Osmdroid map engine)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .border(1.dp, BorderGrey, RoundedCornerShape(20.dp))
            ) {
                AndroidView(
                    factory = { mapView },
                    modifier = Modifier.fillMaxSize()
                )

                // Floating Re-center GPS button
                FloatingActionButton(
                    onClick = {
                        mapView.controller.animateTo(ambulanceLocation)
                        mapView.controller.setZoom(16.0)
                    },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(16.dp)
                        .size(46.dp),
                    shape = CircleShape,
                    containerColor = Color.White,
                    contentColor = BrandPurplePrimary
                ) {
                    Icon(Icons.Default.MyLocation, contentDescription = "Center")
                }
            }

            // Driver & Ambulance Info Card matching Screen 11 mockup
            Card(
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = BrandPurpleLight,
                            modifier = Modifier.size(50.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.DirectionsCar,
                                    contentDescription = null,
                                    tint = BrandPurplePrimary,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Ambulance ${live?.ambulanceNumber ?: "MP04 AB 1234"}",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Driver: ${live?.driverName ?: "Suresh Yadav"}",
                                fontSize = 13.sp,
                                color = TextSecondary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Metric Chips Row: ETA | Distance
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            color = BrandPurpleLight
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Schedule,
                                    contentDescription = null,
                                    tint = BrandPurplePrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text("ETA", fontSize = 10.sp, color = TextMuted)
                                    Text("${live?.etaMinutes ?: 8} min", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = BrandPurpleDark)
                                }
                            }
                        }

                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            color = BrandPurpleLight
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.NearMe,
                                    contentDescription = null,
                                    tint = BrandPurplePrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text("Distance", fontSize = 10.sp, color = TextMuted)
                                    Text("${live?.distanceKm ?: 2.8} km", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = BrandPurpleDark)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Button: "View Live Location"
                    OutlinedButton(
                        onClick = {
                            navController.navigate(Screen.LiveLocation.route)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = BrandPurplePrimary),
                        border = androidx.compose.foundation.BorderStroke(1.5.dp, BrandPurplePrimary)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Navigation,
                            contentDescription = null,
                            tint = BrandPurplePrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "View Live Location",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PhaseChip(label: String, isDone: Boolean, isActive: Boolean) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(
                    when {
                        isDone -> ActiveGreen
                        isActive -> BrandPurplePrimary
                        else -> Color(0xFFE5E7EB)
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            if (isDone) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
            } else if (isActive) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
            color = if (isActive) BrandPurplePrimary else TextSecondary
        )
    }
}
