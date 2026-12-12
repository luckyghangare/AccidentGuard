package com.accidentguard.hospitalmodule.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.accidentguard.hospitalmodule.data.HospitalViewModel
import com.accidentguard.hospitalmodule.models.NotificationType
import com.accidentguard.hospitalmodule.theme.HospitalModuleTheme
import com.accidentguard.hospitalmodule.ui.screens.AccidentLocationScreen
import com.accidentguard.hospitalmodule.ui.screens.AddAmbulanceScreen
import com.accidentguard.hospitalmodule.ui.screens.AdmissionsScreen
import com.accidentguard.hospitalmodule.ui.screens.AmbulanceListScreen
import com.accidentguard.hospitalmodule.ui.screens.DashboardScreen
import com.accidentguard.hospitalmodule.ui.screens.DispatchAmbulanceScreen
import com.accidentguard.hospitalmodule.ui.screens.DispatchTrackingScreen
import com.accidentguard.hospitalmodule.ui.screens.EmergenciesScreen
import com.accidentguard.hospitalmodule.ui.screens.EmergencyDetailScreen
import com.accidentguard.hospitalmodule.ui.screens.HospitalEmergencyTimelineScreen
import com.accidentguard.hospitalmodule.ui.screens.HospitalProfileScreen
import com.accidentguard.hospitalmodule.ui.screens.NotificationsScreen
import com.accidentguard.hospitalmodule.ui.screens.PatientAdmissionScreen
import com.accidentguard.hospitalmodule.ui.screens.RejectEmergencyScreen
import com.accidentguard.hospitalmodule.ui.screens.SplashScreen

object HospitalRoutes {
    const val SPLASH = "splash"
    const val DASHBOARD = "dashboard"
    const val NOTIFICATIONS = "notifications"
    const val EMERGENCIES = "emergencies"
    const val EMERGENCY_DETAIL = "emergency_detail"
    const val EMERGENCY_TIMELINE = "emergency_timeline"
    const val ACCIDENT_LOCATION = "accident_location"
    const val REJECT_EMERGENCY = "reject_emergency"
    const val DISPATCH_AMBULANCE = "dispatch_ambulance"
    const val TRACKING = "tracking"
    const val DISPATCH_TRACKING = "dispatch_tracking"
    const val AMBULANCES = "ambulances"
    const val ADD_AMBULANCE = "add_ambulance"
    const val PATIENT_ADMISSION = "patient_admission"
    const val ADMISSIONS = "admissions"
    const val PROFILE = "profile"
}

@Composable
fun HospitalModuleRoot(
    hospitalName: String = "",
    hospitalEmail: String = "",
    hospitalPhone: String = "",
    hospitalCity: String = "",
    hospitalAddress: String = "",
    onExitHospitalModule: (() -> Unit)? = null
) {
    HospitalModuleTheme {
        val hospitalViewModel: HospitalViewModel = viewModel()
        val uiState by hospitalViewModel.uiState.collectAsState()

        LaunchedEffect(hospitalName, hospitalEmail, hospitalPhone, hospitalCity, hospitalAddress) {
            if (hospitalName.isNotBlank()) {
                val base = uiState.hospitalProfile
                hospitalViewModel.updateHospitalProfile(
                    base.copy(
                        name = hospitalName,
                        email = hospitalEmail.ifBlank { base.email },
                        phone = hospitalPhone.ifBlank { base.phone },
                        city = hospitalCity.ifBlank { base.city },
                        address = hospitalAddress.ifBlank { base.address }
                    )
                )
            }
        }

        HospitalNavGraph(
            viewModel = hospitalViewModel,
            onExitHospitalModule = onExitHospitalModule
        )
    }
}

@Composable
fun HospitalNavGraph(
    viewModel: HospitalViewModel = viewModel(),
    onExitHospitalModule: (() -> Unit)? = null
) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsState()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: HospitalRoutes.SPLASH

    val navigateBottomTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(HospitalRoutes.DASHBOARD) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    NavHost(
        navController = navController,
        startDestination = HospitalRoutes.SPLASH,
        enterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Left,
                animationSpec = tween(250)
            ) + fadeIn(animationSpec = tween(220))
        },
        exitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Left,
                animationSpec = tween(220)
            ) + fadeOut(animationSpec = tween(180))
        },
        popEnterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Right,
                animationSpec = tween(240)
            ) + fadeIn(animationSpec = tween(220))
        },
        popExitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Right,
                animationSpec = tween(220)
            ) + fadeOut(animationSpec = tween(180))
        }
    ) {
        composable(HospitalRoutes.SPLASH) {
            SplashScreen(
                onNavigateToDashboard = {
                    navController.navigate(HospitalRoutes.DASHBOARD) {
                        popUpTo(HospitalRoutes.SPLASH) { inclusive = true }
                    }
                }
            )
        }

        composable(HospitalRoutes.DASHBOARD) {
            DashboardScreen(
                uiState = uiState,
                currentRoute = currentRoute,
                onNavigateBottomTab = navigateBottomTab,
                onRefresh = { viewModel.refreshDashboard(userInitiated = true) },
                onToggleOnlineStatus = { viewModel.toggleHospitalOnlineStatus() },
                onOpenNotifications = { navController.navigate(HospitalRoutes.NOTIFICATIONS) },
                onOpenEmergencies = { filter ->
                    val route = if (filter != null) {
                        "${HospitalRoutes.EMERGENCIES}?filter=$filter"
                    } else {
                        HospitalRoutes.EMERGENCIES
                    }
                    navController.navigate(route)
                },
                onOpenEmergencyDetail = { emergencyId ->
                    navController.navigate("${HospitalRoutes.EMERGENCY_DETAIL}/$emergencyId")
                },
                onAcceptEmergency = { id -> viewModel.acceptEmergency(id) },
                onDispatchEmergency = { id ->
                    navController.navigate("${HospitalRoutes.DISPATCH_AMBULANCE}/$id")
                },
                onTrackEmergency = { id ->
                    navController.navigate("${HospitalRoutes.DISPATCH_TRACKING}/$id")
                },
                onOpenAmbulances = { filter ->
                    val route = if (filter != null) {
                        "${HospitalRoutes.AMBULANCES}?filter=$filter"
                    } else {
                        HospitalRoutes.AMBULANCES
                    }
                    navController.navigate(route)
                },
                onOpenAdmitPatient = { navController.navigate(HospitalRoutes.PATIENT_ADMISSION) },
                onOpenAdmissions = { navController.navigate(HospitalRoutes.ADMISSIONS) },
                onOpenTimeline = { id ->
                    navController.navigate("${HospitalRoutes.EMERGENCY_TIMELINE}/$id")
                },
                onOpenProfile = { navigateBottomTab(HospitalRoutes.PROFILE) },
                onExitHospitalModule = onExitHospitalModule
            )
        }

        composable(HospitalRoutes.NOTIFICATIONS) {
            NotificationsScreen(
                uiState = uiState,
                onBack = { navController.popBackStack() },
                onMarkAllRead = { viewModel.markAllNotificationsRead() },
                onNotificationClick = { notif ->
                    viewModel.markNotificationRead(notif.id)
                    when (notif.type) {
                        NotificationType.PATIENT_ADMITTED -> navController.navigate(HospitalRoutes.ADMISSIONS)
                        NotificationType.AMBULANCE_DISPATCHED -> {
                            val id = notif.targetEmergencyId ?: viewModel.getLatestActiveDispatch()?.emergencyId
                            if (id != null) {
                                navController.navigate("${HospitalRoutes.DISPATCH_TRACKING}/$id")
                            } else {
                                navigateBottomTab(HospitalRoutes.TRACKING)
                            }
                        }
                        else -> {
                            val id = notif.targetEmergencyId
                            if (id != null) {
                                navController.navigate("${HospitalRoutes.EMERGENCY_DETAIL}/$id")
                            } else {
                                navController.navigate(HospitalRoutes.EMERGENCIES)
                            }
                        }
                    }
                }
            )
        }

        composable(
            route = "${HospitalRoutes.EMERGENCIES}?filter={filter}",
            arguments = listOf(
                navArgument("filter") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) { entry ->
            val filter = entry.arguments?.getString("filter")
            EmergenciesScreen(
                uiState = uiState,
                initialFilter = filter,
                currentRoute = currentRoute,
                onBack = { navController.popBackStack() },
                onRefresh = { viewModel.refreshDashboard(userInitiated = true) },
                onNavigateBottomTab = navigateBottomTab,
                onOpenEmergencyDetail = { id ->
                    navController.navigate("${HospitalRoutes.EMERGENCY_DETAIL}/$id")
                },
                onAcceptEmergency = { id -> viewModel.acceptEmergency(id) },
                onDispatchEmergency = { id ->
                    navController.navigate("${HospitalRoutes.DISPATCH_AMBULANCE}/$id")
                },
                onTrackEmergency = { id ->
                    navController.navigate("${HospitalRoutes.DISPATCH_TRACKING}/$id")
                }
            )
        }

        composable(
            route = "${HospitalRoutes.EMERGENCY_DETAIL}/{emergencyId}",
            arguments = listOf(navArgument("emergencyId") { type = NavType.StringType })
        ) { entry ->
            val emergencyId = entry.arguments?.getString("emergencyId") ?: ""
            val emergency = uiState.emergencies.find { it.id == emergencyId }
            EmergencyDetailScreen(
                emergency = emergency,
                hospitalProfile = uiState.hospitalProfile,
                onBack = { navController.popBackStack() },
                onViewMap = { id -> navController.navigate("${HospitalRoutes.ACCIDENT_LOCATION}/$id") },
                onViewTimeline = { id -> navController.navigate("${HospitalRoutes.EMERGENCY_TIMELINE}/$id") },
                onAccept = { id -> viewModel.acceptEmergency(id) },
                onReject = { id -> navController.navigate("${HospitalRoutes.REJECT_EMERGENCY}/$id") },
                onDispatchAmbulance = { id -> navController.navigate("${HospitalRoutes.DISPATCH_AMBULANCE}/$id") },
                onTrackDispatch = { id -> navController.navigate("${HospitalRoutes.DISPATCH_TRACKING}/$id") },
                onAdmitPatient = { id -> navController.navigate("${HospitalRoutes.PATIENT_ADMISSION}?emergencyId=$id") }
            )
        }

        composable(
            route = "${HospitalRoutes.EMERGENCY_TIMELINE}/{emergencyId}",
            arguments = listOf(navArgument("emergencyId") { type = NavType.StringType })
        ) { entry ->
            val emergencyId = entry.arguments?.getString("emergencyId") ?: ""
            val emergency = uiState.emergencies.find { it.id == emergencyId }
            val dispatchRecord = uiState.dispatches[emergencyId]
            HospitalEmergencyTimelineScreen(
                emergency = emergency,
                dispatchRecord = dispatchRecord,
                onBack = { navController.popBackStack() },
                onOpenTracking = { id -> navController.navigate("${HospitalRoutes.DISPATCH_TRACKING}/$id") },
                onOpenAdmit = { id -> navController.navigate("${HospitalRoutes.PATIENT_ADMISSION}?emergencyId=$id") }
            )
        }

        composable(
            route = "${HospitalRoutes.ACCIDENT_LOCATION}/{emergencyId}",
            arguments = listOf(navArgument("emergencyId") { type = NavType.StringType })
        ) { entry ->
            val emergencyId = entry.arguments?.getString("emergencyId") ?: ""
            val emergency = uiState.emergencies.find { it.id == emergencyId }
            AccidentLocationScreen(
                emergency = emergency,
                hospitalProfile = uiState.hospitalProfile,
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = "${HospitalRoutes.REJECT_EMERGENCY}/{emergencyId}",
            arguments = listOf(navArgument("emergencyId") { type = NavType.StringType })
        ) { entry ->
            val emergencyId = entry.arguments?.getString("emergencyId") ?: ""
            val emergency = uiState.emergencies.find { it.id == emergencyId }
            RejectEmergencyScreen(
                emergency = emergency,
                onBack = { navController.popBackStack() },
                onConfirmReject = { id, reason, remarks ->
                    viewModel.rejectEmergency(id, reason, remarks)
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = "${HospitalRoutes.DISPATCH_AMBULANCE}/{emergencyId}",
            arguments = listOf(navArgument("emergencyId") { type = NavType.StringType })
        ) { entry ->
            val emergencyId = entry.arguments?.getString("emergencyId") ?: ""
            val emergency = uiState.emergencies.find { it.id == emergencyId }
            DispatchAmbulanceScreen(
                emergency = emergency,
                ambulances = uiState.ambulances,
                isActionLoading = uiState.isActionLoading,
                onBack = { navController.popBackStack() },
                onDispatch = { id, ambulanceId, onDone ->
                    viewModel.dispatchAmbulance(id, ambulanceId, onResult = onDone)
                },
                onDispatchSuccessNavigate = { id ->
                    navController.navigate("${HospitalRoutes.DISPATCH_TRACKING}/$id") {
                        popUpTo("${HospitalRoutes.DISPATCH_AMBULANCE}/$id") { inclusive = true }
                    }
                }
            )
        }

        // Bottom Nav Tracking Tab
        composable(HospitalRoutes.TRACKING) {
            val activeDispatch = viewModel.getLatestActiveDispatch()
            DispatchTrackingScreen(
                dispatchRecord = activeDispatch,
                hospitalProfile = uiState.hospitalProfile,
                currentRoute = currentRoute,
                showBottomBar = true,
                onBack = { navController.popBackStack() },
                onNavigateBottomTab = navigateBottomTab,
                onRefreshTracking = { viewModel.refreshDashboard(userInitiated = true) },
                onViewMap = { id -> navController.navigate("${HospitalRoutes.ACCIDENT_LOCATION}/$id") },
                onViewTimeline = { id -> navController.navigate("${HospitalRoutes.EMERGENCY_TIMELINE}/$id") },
                onUpdateStep = { id, nextStep -> viewModel.updateDispatchStep(id, nextStep) },
                onAdmitPatient = { id -> navController.navigate("${HospitalRoutes.PATIENT_ADMISSION}?emergencyId=$id") }
            )
        }

        // Case-specific Dispatch Tracking screen
        composable(
            route = "${HospitalRoutes.DISPATCH_TRACKING}/{emergencyId}",
            arguments = listOf(navArgument("emergencyId") { type = NavType.StringType })
        ) { entry ->
            val emergencyId = entry.arguments?.getString("emergencyId") ?: ""
            val dispatchRecord = uiState.dispatches[emergencyId] ?: viewModel.getLatestActiveDispatch()
            DispatchTrackingScreen(
                dispatchRecord = dispatchRecord,
                hospitalProfile = uiState.hospitalProfile,
                currentRoute = currentRoute,
                showBottomBar = false,
                onBack = { navController.popBackStack() },
                onRefreshTracking = { viewModel.refreshDashboard(userInitiated = true) },
                onViewMap = { id -> navController.navigate("${HospitalRoutes.ACCIDENT_LOCATION}/$id") },
                onViewTimeline = { id -> navController.navigate("${HospitalRoutes.EMERGENCY_TIMELINE}/$id") },
                onUpdateStep = { id, nextStep -> viewModel.updateDispatchStep(id, nextStep) },
                onAdmitPatient = { id -> navController.navigate("${HospitalRoutes.PATIENT_ADMISSION}?emergencyId=$id") }
            )
        }

        composable(
            route = "${HospitalRoutes.AMBULANCES}?filter={filter}",
            arguments = listOf(
                navArgument("filter") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) { entry ->
            val filter = entry.arguments?.getString("filter")
            AmbulanceListScreen(
                uiState = uiState,
                initialFilter = filter,
                currentRoute = currentRoute,
                onBack = { navController.popBackStack() },
                onNavigateBottomTab = navigateBottomTab,
                onAddAmbulance = { navController.navigate(HospitalRoutes.ADD_AMBULANCE) },
                onUpdateAmbulanceStatus = { id, status, onDone ->
                    viewModel.updateAmbulanceStatus(id, status, onDone)
                }
            )
        }

        composable(HospitalRoutes.ADD_AMBULANCE) {
            AddAmbulanceScreen(
                isActionLoading = uiState.isActionLoading,
                onBack = { navController.popBackStack() },
                onSaveAmbulance = { reg, type, driver, phone, status, onDone ->
                    viewModel.addAmbulance(reg, type, driver, phone, status, onDone)
                }
            )
        }

        composable(
            route = "${HospitalRoutes.PATIENT_ADMISSION}?emergencyId={emergencyId}",
            arguments = listOf(
                navArgument("emergencyId") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) { entry ->
            val emergencyId = entry.arguments?.getString("emergencyId")
            PatientAdmissionScreen(
                initialEmergencyId = emergencyId,
                emergencies = uiState.emergencies,
                isActionLoading = uiState.isActionLoading,
                onBack = { navController.popBackStack() },
                onSaveAdmission = { emId, name, phone, email, veh, injury, cond, priority, dt, notes, onDone ->
                    viewModel.admitPatient(
                        emergencyId = emId,
                        patientName = name,
                        contactPhone = phone,
                        contactEmail = email,
                        vehicleInfo = veh,
                        injuryDescription = injury,
                        medicalCondition = cond,
                        admissionPriority = priority,
                        admissionDateTime = dt,
                        notes = notes,
                        onResult = onDone
                    )
                },
                onNavigateToAdmissions = {
                    navController.navigate(HospitalRoutes.ADMISSIONS) {
                        popUpTo("${HospitalRoutes.PATIENT_ADMISSION}?emergencyId=$emergencyId") {
                            inclusive = true
                        }
                    }
                }
            )
        }

        composable(HospitalRoutes.ADMISSIONS) {
            AdmissionsScreen(
                uiState = uiState,
                onBack = { navController.popBackStack() },
                onNewAdmission = { navController.navigate(HospitalRoutes.PATIENT_ADMISSION) },
                onToggleStatus = { patientId -> viewModel.toggleAdmissionStatus(patientId) },
                onOpenEmergency = { emId -> navController.navigate("${HospitalRoutes.EMERGENCY_DETAIL}/$emId") }
            )
        }

        composable(HospitalRoutes.PROFILE) {
            HospitalProfileScreen(
                profile = uiState.hospitalProfile,
                currentRoute = currentRoute,
                onBack = { navController.popBackStack() },
                onNavigateBottomTab = navigateBottomTab,
                onUpdateProfile = { updated -> viewModel.updateHospitalProfile(updated) },
                onLogout = onExitHospitalModule
            )
        }
    }
}
