package com.accidentguard.hospitalmodule.data

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.accidentguard.data.local.TokenManager
import com.accidentguard.data.model.HospitalStats
import com.accidentguard.data.repository.HospitalRepository
import com.accidentguard.data.sync.LiveSyncHub
import com.accidentguard.data.sync.SyncedEmergency
import com.accidentguard.hospitalmodule.models.AdmissionPriority
import com.accidentguard.hospitalmodule.models.AdmissionStatus
import com.accidentguard.hospitalmodule.models.Ambulance
import com.accidentguard.hospitalmodule.models.AmbulanceStatus
import com.accidentguard.hospitalmodule.models.DispatchRecord
import com.accidentguard.hospitalmodule.models.DispatchStep
import com.accidentguard.hospitalmodule.models.EmergencyAlert
import com.accidentguard.hospitalmodule.models.EmergencySeverity
import com.accidentguard.hospitalmodule.models.EmergencyStatus
import com.accidentguard.hospitalmodule.models.HospitalActivityEvent
import com.accidentguard.hospitalmodule.models.HospitalNotification
import com.accidentguard.hospitalmodule.models.HospitalProfile
import com.accidentguard.hospitalmodule.models.NotificationType
import com.accidentguard.hospitalmodule.models.PatientAdmission
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class HospitalUiState(
    val hospitalProfile: HospitalProfile = HospitalProfile(
        name = "Hospital Operations Center",
        isActive = true,
        email = "",
        phone = "",
        address = "",
        city = "",
        latitude = "0.0",
        longitude = "0.0"
    ),
    val emergencies: List<EmergencyAlert> = emptyList(),
    val ambulances: List<Ambulance> = emptyList(),
    val dispatches: Map<String, DispatchRecord> = emptyMap(),
    val notifications: List<HospitalNotification> = emptyList(),
    val activities: List<HospitalActivityEvent> = emptyList(),
    val admissions: List<PatientAdmission> = emptyList(),
    val backendStats: HospitalStats? = null,
    val isInitialLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isActionLoading: Boolean = false,
    val lastErrorMessage: String? = null,
    val lastSyncTimeLabel: String = "Syncing..."
) {
    val totalEmergencyCases: Int
        get() = maxOf(backendStats?.totalEmergencies ?: 0, emergencies.size)

    val activeEmergenciesCount: Int
        get() = emergencies.count {
            it.status == EmergencyStatus.PENDING ||
                it.status == EmergencyStatus.ACCEPTED ||
                it.status == EmergencyStatus.DISPATCHED
        }

    val pendingAlertsCount: Int
        get() = emergencies.count { it.status == EmergencyStatus.PENDING }

    val activeDispatchesCount: Int
        get() = maxOf(
            backendStats?.activeDispatches ?: 0,
            emergencies.count { it.status == EmergencyStatus.DISPATCHED }
        )

    val availableAmbulancesCount: Int
        get() = if (ambulances.isNotEmpty()) {
            ambulances.count { it.status == AmbulanceStatus.AVAILABLE }
        } else {
            backendStats?.availableAmbulances ?: hospitalProfile.availableAmbulances
        }

    val totalAmbulancesCount: Int
        get() = maxOf(
            backendStats?.totalAmbulances ?: 0,
            ambulances.size,
            hospitalProfile.totalAmbulances
        )

    val admittedPatientsCount: Int
        get() = maxOf(
            backendStats?.admittedPatients ?: 0,
            admissions.count { it.admissionStatus == AdmissionStatus.ADMITTED }
        )

    val pendingAdmissionsCount: Int
        get() = emergencies.count {
            it.status == EmergencyStatus.PENDING ||
                it.status == EmergencyStatus.ACCEPTED ||
                it.status == EmergencyStatus.DISPATCHED
        }

    val criticalCasesCount: Int
        get() = emergencies.count {
            it.severity == EmergencySeverity.CRITICAL || it.severity == EmergencySeverity.HIGH
        }

    val unreadNotificationsCount: Int
        get() = notifications.count { !it.isRead }
}

class HospitalViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val tokenManager = TokenManager(application)
    private val repo = HospitalRepository()
    private val fleetPrefs = appContext.getSharedPreferences("hospital_fleet_store", Context.MODE_PRIVATE)
    private val seenAlertIds = mutableSetOf<String>()

    private val _uiState = MutableStateFlow(HospitalUiState())
    val uiState: StateFlow<HospitalUiState> = _uiState.asStateFlow()

    init {
        hydrateInitialProfileAndFleet()
        observeLiveSyncHub()
        startBackendAutoSync()
    }

    private fun hydrateInitialProfileAndFleet() {
        val totalFromToken = tokenManager.getHospitalTotalAmbulances().coerceAtLeast(1)
        val availFromToken = tokenManager.getHospitalAvailableAmbulances().coerceIn(0, totalFromToken)

        val initialProfile = HospitalProfile(
            name = tokenManager.getUserName().ifBlank { "Hospital Operations Center" },
            isActive = true,
            email = tokenManager.getUserEmail(),
            phone = tokenManager.getUserPhone(),
            address = tokenManager.getHospitalAddress(),
            city = tokenManager.getHospitalCity(),
            latitude = "21.1458",
            longitude = "79.0882",
            totalAmbulances = totalFromToken,
            availableAmbulances = availFromToken
        )

        val storedUnits = loadOrInitializeFleetUnits(totalFromToken, availFromToken, initialProfile.phone)
        _uiState.update {
            it.copy(
                hospitalProfile = initialProfile,
                ambulances = storedUnits
            )
        }
    }

    private fun observeLiveSyncHub() {
        viewModelScope.launch {
            LiveSyncHub.syncedEmergencies.collect { syncedList ->
                mergeSyncedEmergencies(syncedList)
            }
        }
    }

    private fun startBackendAutoSync() {
        viewModelScope.launch {
            while (isActive) {
                fetchBackendSnapshot(userInitiated = false)
                delay(4000)
            }
        }
    }

    fun refreshDashboard(userInitiated: Boolean = true) {
        viewModelScope.launch {
            fetchBackendSnapshot(userInitiated = userInitiated)
        }
    }

    fun clearError() {
        _uiState.update { it.copy(lastErrorMessage = null) }
    }

    private suspend fun fetchBackendSnapshot(userInitiated: Boolean) {
        val token = tokenManager.getAuthToken()
        if (token.isNullOrBlank() || !tokenManager.isHospital()) {
            _uiState.update {
                it.copy(
                    isInitialLoading = false,
                    isRefreshing = false,
                    lastSyncTimeLabel = currentTimeString()
                )
            }
            return
        }

        if (userInitiated) {
            _uiState.update { it.copy(isRefreshing = true, lastErrorMessage = null) }
        }

        repo.getHospitalProfile(token).onSuccess { hosp ->
            val updatedProfile = HospitalProfile(
                id = hosp.id,
                name = hosp.name,
                isActive = hosp.isActive,
                email = hosp.email,
                phone = hosp.phoneNumber,
                address = hosp.address,
                city = hosp.city,
                latitude = hosp.latitude.toString(),
                longitude = hosp.longitude.toString(),
                totalAmbulances = hosp.totalAmbulances,
                availableAmbulances = hosp.availableAmbulances
            )
            tokenManager.saveHospitalFleet(hosp.totalAmbulances, hosp.availableAmbulances)
            _uiState.update { state ->
                val reconciled = reconcileFleetSize(
                    current = state.ambulances,
                    targetTotal = hosp.totalAmbulances,
                    targetAvailable = hosp.availableAmbulances,
                    defaultPhone = hosp.phoneNumber
                )
                saveFleetUnits(reconciled)
                state.copy(
                    hospitalProfile = updatedProfile,
                    ambulances = reconciled
                )
            }
        }

        val statsResult = repo.getStats(token)
        statsResult.onSuccess { stats ->
            tokenManager.saveHospitalFleet(stats.totalAmbulances, stats.availableAmbulances)
            _uiState.update { it.copy(backendStats = stats) }
        }

        val alertsResult = repo.getAlerts(token)
        alertsResult.onSuccess { backendAlerts ->
            val profile = _uiState.value.hospitalProfile
            val hospLat = profile.latitude.toDoubleOrNull() ?: 21.1458
            val hospLon = profile.longitude.toDoubleOrNull() ?: 79.0882

            if (backendAlerts.isNotEmpty()) {
                LiveSyncHub.syncFromBackendHospitalAlerts(
                    alerts = backendAlerts,
                    hospitalName = profile.name,
                    hospitalLat = hospLat,
                    hospitalLon = hospLon
                )
            } else {
                mergeBackendAlertsDirectly(emptyList())
            }

            _uiState.update {
                it.copy(
                    isInitialLoading = false,
                    isRefreshing = false,
                    lastErrorMessage = null,
                    lastSyncTimeLabel = "Live • ${currentTimeString()}"
                )
            }
        }.onFailure { err ->
            _uiState.update {
                it.copy(
                    isInitialLoading = false,
                    isRefreshing = false,
                    lastErrorMessage = if (userInitiated) err.message ?: "Unable to reach hospital server" else it.lastErrorMessage,
                    lastSyncTimeLabel = "Offline / Cached"
                )
            }
        }
    }

    private fun mergeBackendAlertsDirectly(alerts: List<com.accidentguard.data.model.EmergencyAlert>) {
        if (alerts.isEmpty() && LiveSyncHub.syncedEmergencies.value.isEmpty()) {
            _uiState.update { it.copy(isInitialLoading = false, isRefreshing = false) }
        }
    }

    private fun mergeSyncedEmergencies(syncedList: List<SyncedEmergency>) {
        _uiState.update { state ->
            val existingById = state.emergencies.associateBy { it.id }
            val hospLat = state.hospitalProfile.latitude.toDoubleOrNull() ?: 21.1458
            val hospLon = state.hospitalProfile.longitude.toDoubleOrNull() ?: 79.0882
            val newNotifications = mutableListOf<HospitalNotification>()
            val dispatchesMap = state.dispatches.toMutableMap()
            val admissionsList = state.admissions.toMutableList()
            val activityList = mutableListOf<HospitalActivityEvent>()

            val mergedEmergencies = syncedList.map { synced ->
                val existing = existingById[synced.emergencyId]
                val statusEnum = when (synced.hospitalStatus.uppercase()) {
                    "PENDING" -> EmergencyStatus.PENDING
                    "ACCEPTED" -> EmergencyStatus.ACCEPTED
                    "DISPATCHED", "ON_THE_WAY", "ARRIVED_AT_SCENE", "ARRIVED_AT_HOSPITAL" -> EmergencyStatus.DISPATCHED
                    "ADMITTED", "DISCHARGED" -> EmergencyStatus.ADMITTED
                    "REJECTED", "CANCELLED" -> EmergencyStatus.REJECTED
                    "COMPLETED" -> EmergencyStatus.COMPLETED
                    else -> existing?.status ?: EmergencyStatus.PENDING
                }

                val severity = when {
                    synced.impactG >= 8.0f -> EmergencySeverity.CRITICAL
                    synced.impactG >= 5.0f -> EmergencySeverity.HIGH
                    synced.impactG >= 2.5f -> EmergencySeverity.MEDIUM
                    else -> EmergencySeverity.LOW
                }

                val hasCoords = synced.latitude != 0.0 || synced.longitude != 0.0
                val dist = if (hasCoords) {
                    LiveSyncHub.calculateDistanceKm(synced.latitude, synced.longitude, hospLat, hospLon)
                } else {
                    0.0
                }
                val eta = synced.etaMinutes ?: if (hasCoords) LiveSyncHub.estimateEtaMinutes(dist) else 0

                val alert = EmergencyAlert(
                    id = synced.emergencyId,
                    dateTime = synced.dateTime.ifBlank { currentDateTimeString() },
                    location = synced.locationText,
                    landmark = "${synced.vehicleName} (${synced.vehicleNumber})",
                    description = "Impact: ${synced.impactG}G • Victim: ${synced.victimName} (${synced.victimPhone})",
                    victimsCount = 1,
                    vehiclesCount = 1,
                    severity = severity,
                    status = statusEnum,
                    timeAgo = existing?.timeAgo ?: synced.dateTime.substringAfter(",").trim().ifBlank { "Live" },
                    latitude = synced.latitude,
                    longitude = synced.longitude,
                    distanceKm = dist,
                    etaMinutes = eta,
                    impactG = synced.impactG.toDouble(),
                    rejectionReason = synced.rejectionReason ?: existing?.rejectionReason,
                    rejectionRemarks = synced.rejectionRemarks ?: existing?.rejectionRemarks,
                    assignedAmbulanceId = existing?.assignedAmbulanceId,
                    assignedAmbulanceNumber = synced.ambulanceNumber ?: existing?.assignedAmbulanceNumber,
                    assignedDriverName = synced.driverName ?: existing?.assignedDriverName,
                    assignedDriverPhone = synced.driverPhone ?: existing?.assignedDriverPhone,
                    notes = synced.admissionNotes ?: existing?.notes,
                    createdAt = synced.dateTime,
                    dispatchedAt = existing?.dispatchedAt,
                    admittedAt = existing?.admittedAt,
                    backendAlertId = synced.backendAlertId ?: existing?.backendAlertId,
                    backendAccidentId = synced.backendAccidentId ?: existing?.backendAccidentId,
                    victimName = synced.victimName,
                    victimPhone = synced.victimPhone,
                    vehicleName = synced.vehicleName,
                    vehicleNumber = synced.vehicleNumber
                )

                if (existing == null && seenAlertIds.add(synced.emergencyId)) {
                    val notifType = when (statusEnum) {
                        EmergencyStatus.ADMITTED -> NotificationType.PATIENT_ADMITTED
                        EmergencyStatus.DISPATCHED -> NotificationType.AMBULANCE_DISPATCHED
                        EmergencyStatus.ACCEPTED -> NotificationType.EMERGENCY_ACCEPTED
                        else -> NotificationType.NEW_EMERGENCY
                    }
                    newNotifications.add(
                        HospitalNotification(
                            id = "NOTIF-${synced.emergencyId}-${System.currentTimeMillis()}",
                            type = notifType,
                            title = when (statusEnum) {
                                EmergencyStatus.PENDING -> "New Emergency Alert"
                                EmergencyStatus.DISPATCHED -> "Ambulance Dispatched"
                                EmergencyStatus.ADMITTED -> "Patient Admitted"
                                else -> "Emergency Update"
                            },
                            subtitle = "${synced.emergencyId} • ${synced.victimName} (${severity.label})",
                            timestamp = synced.dateTime.ifBlank { "Just now" },
                            isRead = statusEnum != EmergencyStatus.PENDING,
                            targetEmergencyId = synced.emergencyId
                        )
                    )
                }

                // Sync Dispatch record
                if (!synced.ambulanceNumber.isNullOrBlank() &&
                    (statusEnum == EmergencyStatus.DISPATCHED || statusEnum == EmergencyStatus.ADMITTED || statusEnum == EmergencyStatus.COMPLETED)
                ) {
                    val prevDispatch = dispatchesMap[synced.emergencyId]
                    val mappedStep = when (synced.hospitalStatus.uppercase()) {
                        "ARRIVED_AT_SCENE" -> DispatchStep.ARRIVED
                        "ARRIVED_AT_HOSPITAL", "ADMITTED" -> DispatchStep.ADMITTED
                        "COMPLETED" -> DispatchStep.COMPLETED
                        else -> prevDispatch?.currentStep ?: DispatchStep.DISPATCHED
                    }
                    dispatchesMap[synced.emergencyId] = DispatchRecord(
                        emergencyId = synced.emergencyId,
                        backendAlertId = alert.backendAlertId,
                        ambulanceId = prevDispatch?.ambulanceId ?: "AMB-UNIT",
                        ambulanceReg = synced.ambulanceNumber,
                        driverName = synced.driverName ?: "Emergency Unit",
                        driverPhone = synced.driverPhone ?: "108",
                        currentStep = mappedStep,
                        stepTimestamps = prevDispatch?.stepTimestamps ?: mapOf(
                            DispatchStep.REPORTED to alert.dateTime,
                            DispatchStep.NOTIFIED to alert.dateTime,
                            DispatchStep.DISPATCHED to currentTimeString()
                        ),
                        etaMinutes = synced.etaMinutes,
                        distanceKm = if (hasCoords) dist else null,
                        accidentLat = synced.latitude,
                        accidentLon = synced.longitude,
                        lastUpdatedLabel = currentTimeString()
                    )
                }

                // Sync Admission record from backend ADMITTED alerts
                if (statusEnum == EmergencyStatus.ADMITTED &&
                    admissionsList.none { it.emergencyId == synced.emergencyId }
                ) {
                    admissionsList.add(
                        0,
                        PatientAdmission(
                            id = "ADM-${synced.emergencyId}",
                            backendAlertId = synced.backendAlertId,
                            emergencyId = synced.emergencyId,
                            patientName = synced.victimName,
                            contactPhone = synced.victimPhone,
                            contactEmail = "",
                            vehicleInfo = "${synced.vehicleName} (${synced.vehicleNumber})",
                            injuryDescription = severity.label + " Impact (${synced.impactG}G)",
                            medicalCondition = severity.label,
                            admissionPriority = when (severity) {
                                EmergencySeverity.CRITICAL -> AdmissionPriority.CRITICAL
                                EmergencySeverity.HIGH -> AdmissionPriority.URGENT
                                else -> AdmissionPriority.STANDARD
                            },
                            admissionDateTime = synced.dateTime.ifBlank { currentDateTimeString() },
                            admissionStatus = if (synced.hospitalStatus.equals("DISCHARGED", true)) {
                                AdmissionStatus.DISCHARGED
                            } else {
                                AdmissionStatus.ADMITTED
                            },
                            notes = synced.admissionNotes ?: "Admitted via emergency alert"
                        )
                    )
                }

                // Recent activity event
                activityList.add(
                    HospitalActivityEvent(
                        id = "ACT-${synced.emergencyId}",
                        title = when (statusEnum) {
                            EmergencyStatus.PENDING -> "Emergency received • ${synced.emergencyId}"
                            EmergencyStatus.ACCEPTED -> "Emergency accepted • ${synced.emergencyId}"
                            EmergencyStatus.DISPATCHED -> "Ambulance ${synced.ambulanceNumber ?: ""} dispatched"
                            EmergencyStatus.ADMITTED -> "Patient ${synced.victimName} admitted"
                            EmergencyStatus.COMPLETED -> "Emergency ${synced.emergencyId} completed"
                            EmergencyStatus.REJECTED -> "Emergency ${synced.emergencyId} rejected"
                        },
                        subtitle = "${synced.victimName} • ${synced.locationText}",
                        timestamp = synced.dateTime.ifBlank { "Live" },
                        type = when (statusEnum) {
                            EmergencyStatus.ADMITTED -> NotificationType.PATIENT_ADMITTED
                            EmergencyStatus.DISPATCHED -> NotificationType.AMBULANCE_DISPATCHED
                            EmergencyStatus.ACCEPTED -> NotificationType.EMERGENCY_ACCEPTED
                            else -> NotificationType.NEW_EMERGENCY
                        },
                        emergencyId = synced.emergencyId
                    )
                )

                alert
            }

            // Reconcile dispatched ambulance unit statuses
            val dispatchedRegs = mergedEmergencies
                .filter { it.status == EmergencyStatus.DISPATCHED && !it.assignedAmbulanceNumber.isNullOrBlank() }
                .associateBy { it.assignedAmbulanceNumber!! }

            val updatedFleet = state.ambulances.map { unit ->
                val matched = dispatchedRegs[unit.registrationNumber]
                if (matched != null) {
                    unit.copy(
                        status = AmbulanceStatus.DISPATCHED,
                        assignedEmergencyId = matched.id,
                        currentLocation = matched.location
                    )
                } else if (unit.status == AmbulanceStatus.DISPATCHED && unit.assignedEmergencyId != null) {
                    unit.copy(status = AmbulanceStatus.AVAILABLE, assignedEmergencyId = null, currentLocation = null)
                } else {
                    unit
                }
            }

            state.copy(
                emergencies = mergedEmergencies,
                ambulances = updatedFleet,
                dispatches = dispatchesMap,
                admissions = admissionsList,
                notifications = newNotifications + state.notifications,
                activities = (activityList + state.activities).distinctBy { it.id }.take(10),
                isInitialLoading = false
            )
        }
    }

    fun getLatestActiveDispatch(): DispatchRecord? =
        _uiState.value.dispatches.values.firstOrNull { it.currentStep != DispatchStep.COMPLETED }
            ?: _uiState.value.dispatches.values.firstOrNull()

    fun acceptEmergency(emergencyId: String) {
        val alert = _uiState.value.emergencies.find { it.id == emergencyId } ?: return
        val profile = _uiState.value.hospitalProfile
        val now = currentTimeString()

        _uiState.update { state ->
            val updated = state.emergencies.map { item ->
                if (item.id == emergencyId && item.status == EmergencyStatus.PENDING) {
                    item.copy(status = EmergencyStatus.ACCEPTED)
                } else {
                    item
                }
            }
            val event = HospitalActivityEvent(
                id = "ACT-ACC-$emergencyId-$now",
                title = "Emergency accepted • $emergencyId",
                subtitle = "${alert.victimName ?: "Patient"} • Preparing dispatch",
                timestamp = now,
                type = NotificationType.EMERGENCY_ACCEPTED,
                emergencyId = emergencyId
            )
            state.copy(
                emergencies = updated,
                activities = listOf(event) + state.activities.take(9)
            )
        }

        LiveSyncHub.upsertFromHospitalAction(
            emergencyId = emergencyId,
            status = "ACCEPTED",
            hospitalName = profile.name,
            hospitalLat = profile.latitude.toDoubleOrNull() ?: 21.1458,
            hospitalLon = profile.longitude.toDoubleOrNull() ?: 79.0882,
            etaMinutes = alert.etaMinutes,
            latitude = alert.latitude,
            longitude = alert.longitude
        )
    }

    fun rejectEmergency(emergencyId: String, reason: String, remarks: String) {
        val alert = _uiState.value.emergencies.find { it.id == emergencyId }
        val profile = _uiState.value.hospitalProfile

        _uiState.update { state ->
            val updated = state.emergencies.map { item ->
                if (item.id == emergencyId) {
                    item.copy(
                        status = EmergencyStatus.REJECTED,
                        rejectionReason = reason,
                        rejectionRemarks = remarks.ifBlank { null }
                    )
                } else {
                    item
                }
            }
            state.copy(emergencies = updated)
        }

        LiveSyncHub.upsertFromHospitalAction(
            emergencyId = emergencyId,
            status = "REJECTED",
            hospitalName = profile.name,
            hospitalLat = profile.latitude.toDoubleOrNull() ?: 21.1458,
            hospitalLon = profile.longitude.toDoubleOrNull() ?: 79.0882,
            rejectionReason = reason,
            rejectionRemarks = remarks.ifBlank { null },
            latitude = alert?.latitude,
            longitude = alert?.longitude
        )
    }

    fun dispatchAmbulance(
        emergencyId: String,
        ambulanceId: String,
        notes: String = "Dispatched from Hospital Operations Center",
        onResult: (Result<String>) -> Unit
    ) {
        val currentState = _uiState.value
        val emergency = currentState.emergencies.find { it.id == emergencyId }
        val ambulance = currentState.ambulances.find { it.id == ambulanceId }
        if (emergency == null || ambulance == null) {
            onResult(Result.failure(Exception("Emergency or ambulance selection invalid")))
            return
        }

        val token = tokenManager.getAuthToken()
        val backendAlertId = emergency.backendAlertId

        viewModelScope.launch {
            _uiState.update { it.copy(isActionLoading = true, lastErrorMessage = null) }

            if (!token.isNullOrBlank() && backendAlertId != null) {
                val apiResult = repo.dispatchAmbulance(
                    token = token,
                    alertId = backendAlertId,
                    ambulanceNumber = ambulance.registrationNumber,
                    driverName = ambulance.driverName,
                    driverPhone = ambulance.driverPhone,
                    etaMinutes = emergency.etaMinutes.coerceAtLeast(5),
                    notes = notes
                )
                apiResult.onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isActionLoading = false,
                            lastErrorMessage = err.message ?: "Dispatch API request failed"
                        )
                    }
                    onResult(Result.failure(err))
                    return@launch
                }
            }

            applySuccessfulDispatch(emergency, ambulance)
            _uiState.update { it.copy(isActionLoading = false) }
            onResult(Result.success("${ambulance.registrationNumber} dispatched to $emergencyId"))
        }
    }

    private fun applySuccessfulDispatch(emergency: EmergencyAlert, ambulance: Ambulance) {
        val profile = _uiState.value.hospitalProfile
        val now = currentTimeString()

        _uiState.update { state ->
            val updatedEmergencies = state.emergencies.map { alert ->
                if (alert.id == emergency.id) {
                    alert.copy(
                        status = EmergencyStatus.DISPATCHED,
                        assignedAmbulanceId = ambulance.id,
                        assignedAmbulanceNumber = ambulance.registrationNumber,
                        assignedDriverName = ambulance.driverName,
                        assignedDriverPhone = ambulance.driverPhone,
                        dispatchedAt = now
                    )
                } else {
                    alert
                }
            }

            val updatedAmbulances = state.ambulances.map { amb ->
                if (amb.id == ambulance.id) {
                    amb.copy(
                        status = AmbulanceStatus.DISPATCHED,
                        assignedEmergencyId = emergency.id,
                        currentLocation = emergency.location
                    )
                } else {
                    amb
                }
            }
            saveFleetUnits(updatedAmbulances)

            val dispatchRecord = DispatchRecord(
                emergencyId = emergency.id,
                backendAlertId = emergency.backendAlertId,
                ambulanceId = ambulance.id,
                ambulanceReg = ambulance.registrationNumber,
                driverName = ambulance.driverName,
                driverPhone = ambulance.driverPhone,
                currentStep = DispatchStep.DISPATCHED,
                stepTimestamps = mapOf(
                    DispatchStep.REPORTED to emergency.dateTime,
                    DispatchStep.NOTIFIED to emergency.dateTime,
                    DispatchStep.ACCEPTED to now,
                    DispatchStep.ASSIGNED to now,
                    DispatchStep.DISPATCHED to now
                ),
                etaMinutes = emergency.etaMinutes.takeIf { it > 0 },
                distanceKm = emergency.distanceKm.takeIf { it > 0.0 },
                accidentLat = emergency.latitude,
                accidentLon = emergency.longitude,
                lastUpdatedLabel = now
            )

            val event = HospitalActivityEvent(
                id = "ACT-DISP-${emergency.id}-$now",
                title = "Ambulance ${ambulance.registrationNumber} dispatched",
                subtitle = "${emergency.id} • Driver: ${ambulance.driverName}",
                timestamp = now,
                type = NotificationType.AMBULANCE_DISPATCHED,
                emergencyId = emergency.id
            )

            state.copy(
                emergencies = updatedEmergencies,
                ambulances = updatedAmbulances,
                dispatches = state.dispatches + (emergency.id to dispatchRecord),
                activities = listOf(event) + state.activities.take(9)
            )
        }

        LiveSyncHub.upsertFromHospitalAction(
            emergencyId = emergency.id,
            status = "DISPATCHED",
            hospitalName = profile.name,
            hospitalLat = profile.latitude.toDoubleOrNull() ?: 21.1458,
            hospitalLon = profile.longitude.toDoubleOrNull() ?: 79.0882,
            ambulanceNumber = ambulance.registrationNumber,
            driverName = ambulance.driverName,
            driverPhone = ambulance.driverPhone,
            etaMinutes = emergency.etaMinutes,
            latitude = emergency.latitude,
            longitude = emergency.longitude
        )
    }

    fun updateDispatchStep(emergencyId: String, nextStep: DispatchStep) {
        val currentState = _uiState.value
        val currentDispatch = currentState.dispatches[emergencyId] ?: return
        val emergency = currentState.emergencies.find { it.id == emergencyId }
        val profile = currentState.hospitalProfile
        val now = currentTimeString()

        _uiState.update { state ->
            val current = state.dispatches[emergencyId] ?: return@update state
            val updatedTimestamps = current.stepTimestamps.toMutableMap()
            DispatchStep.entries.filter { it.order <= nextStep.order }.forEach { step ->
                if (!updatedTimestamps.containsKey(step)) {
                    updatedTimestamps[step] = now
                }
            }

            val updatedDispatch = current.copy(
                currentStep = nextStep,
                stepTimestamps = updatedTimestamps,
                etaMinutes = if (nextStep.order >= DispatchStep.ARRIVED.order) 0 else current.etaMinutes,
                lastUpdatedLabel = now
            )

            val updatedEmergencies = if (nextStep == DispatchStep.COMPLETED) {
                state.emergencies.map {
                    if (it.id == emergencyId) it.copy(status = EmergencyStatus.COMPLETED) else it
                }
            } else {
                state.emergencies
            }

            val updatedAmbulances = if (nextStep == DispatchStep.COMPLETED) {
                state.ambulances.map {
                    if (it.id == current.ambulanceId) {
                        it.copy(status = AmbulanceStatus.AVAILABLE, assignedEmergencyId = null, currentLocation = null)
                    } else {
                        it
                    }
                }
            } else {
                state.ambulances
            }
            saveFleetUnits(updatedAmbulances)

            state.copy(
                dispatches = state.dispatches + (emergencyId to updatedDispatch),
                emergencies = updatedEmergencies,
                ambulances = updatedAmbulances
            )
        }

        val syncStatus = when (nextStep) {
            DispatchStep.REPORTED, DispatchStep.NOTIFIED -> "PENDING"
            DispatchStep.ACCEPTED, DispatchStep.ASSIGNED -> "ACCEPTED"
            DispatchStep.DISPATCHED -> "ON_THE_WAY"
            DispatchStep.ARRIVED -> "ARRIVED_AT_SCENE"
            DispatchStep.ADMITTED -> "ADMITTED"
            DispatchStep.COMPLETED -> "COMPLETED"
        }

        LiveSyncHub.upsertFromHospitalAction(
            emergencyId = emergencyId,
            status = syncStatus,
            hospitalName = profile.name,
            hospitalLat = profile.latitude.toDoubleOrNull() ?: 21.1458,
            hospitalLon = profile.longitude.toDoubleOrNull() ?: 79.0882,
            ambulanceNumber = currentDispatch.ambulanceReg,
            driverName = currentDispatch.driverName,
            driverPhone = currentDispatch.driverPhone,
            etaMinutes = if (nextStep.order >= DispatchStep.ARRIVED.order) 0 else currentDispatch.etaMinutes,
            latitude = emergency?.latitude,
            longitude = emergency?.longitude
        )
    }

    fun addAmbulance(
        registrationNumber: String,
        vehicleType: String,
        driverName: String,
        driverPhone: String,
        initialStatus: AmbulanceStatus,
        onResult: (Result<String>) -> Unit
    ) {
        val newAmbulance = Ambulance(
            id = "AMB-${System.currentTimeMillis()}",
            registrationNumber = registrationNumber.trim().uppercase(),
            vehicleType = vehicleType,
            driverName = driverName.trim(),
            driverPhone = driverPhone.trim(),
            status = initialStatus
        )
        val newList = listOf(newAmbulance) + _uiState.value.ambulances
        val newTotal = newList.size
        val newAvailable = newList.count { it.status == AmbulanceStatus.AVAILABLE }

        viewModelScope.launch {
            _uiState.update { it.copy(isActionLoading = true, lastErrorMessage = null) }
            val token = tokenManager.getAuthToken()
            if (!token.isNullOrBlank() && tokenManager.isHospital()) {
                repo.updateFleet(token, totalAmbulances = newTotal, availableAmbulances = newAvailable)
                    .onFailure { err ->
                        _uiState.update {
                            it.copy(isActionLoading = false, lastErrorMessage = err.message ?: "Fleet update failed")
                        }
                        onResult(Result.failure(err))
                        return@launch
                    }
            }
            saveFleetUnits(newList)
            tokenManager.saveHospitalFleet(newTotal, newAvailable)
            _uiState.update {
                it.copy(
                    ambulances = newList,
                    isActionLoading = false,
                    hospitalProfile = it.hospitalProfile.copy(
                        totalAmbulances = newTotal,
                        availableAmbulances = newAvailable
                    )
                )
            }
            onResult(Result.success("Ambulance ${newAmbulance.registrationNumber} added"))
        }
    }

    fun updateAmbulanceStatus(
        ambulanceId: String,
        newStatus: AmbulanceStatus,
        onResult: (Result<String>) -> Unit = {}
    ) {
        val updatedList = _uiState.value.ambulances.map { amb ->
            if (amb.id == ambulanceId) {
                amb.copy(
                    status = newStatus,
                    assignedEmergencyId = if (newStatus == AmbulanceStatus.AVAILABLE) null else amb.assignedEmergencyId
                )
            } else {
                amb
            }
        }
        val total = updatedList.size
        val available = updatedList.count { it.status == AmbulanceStatus.AVAILABLE }

        viewModelScope.launch {
            _uiState.update { it.copy(isActionLoading = true, lastErrorMessage = null) }
            val token = tokenManager.getAuthToken()
            if (!token.isNullOrBlank() && tokenManager.isHospital()) {
                repo.updateFleet(token, totalAmbulances = total, availableAmbulances = available)
                    .onFailure { err ->
                        _uiState.update {
                            it.copy(isActionLoading = false, lastErrorMessage = err.message ?: "Status update failed")
                        }
                        onResult(Result.failure(err))
                        return@launch
                    }
            }
            saveFleetUnits(updatedList)
            tokenManager.saveHospitalFleet(total, available)
            _uiState.update {
                it.copy(
                    ambulances = updatedList,
                    isActionLoading = false,
                    hospitalProfile = it.hospitalProfile.copy(
                        totalAmbulances = total,
                        availableAmbulances = available
                    )
                )
            }
            onResult(Result.success("Ambulance status updated to ${newStatus.label}"))
        }
    }

    fun admitPatient(
        emergencyId: String,
        patientName: String,
        contactPhone: String,
        contactEmail: String,
        vehicleInfo: String,
        injuryDescription: String,
        medicalCondition: String,
        admissionPriority: AdmissionPriority,
        admissionDateTime: String,
        notes: String,
        onResult: (Result<String>) -> Unit
    ) {
        val emergency = _uiState.value.emergencies.find { it.id == emergencyId }
        val profile = _uiState.value.hospitalProfile
        val token = tokenManager.getAuthToken()
        val backendAlertId = emergency?.backendAlertId
        val compiledNotes = buildString {
            append("Patient: ${patientName.trim()}")
            if (injuryDescription.isNotBlank()) append(" | Injury: ${injuryDescription.trim()}")
            if (medicalCondition.isNotBlank()) append(" | Condition: ${medicalCondition.trim()}")
            append(" | Priority: ${admissionPriority.label}")
            if (notes.isNotBlank()) append(" | Notes: ${notes.trim()}")
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isActionLoading = true, lastErrorMessage = null) }

            if (!token.isNullOrBlank() && backendAlertId != null) {
                repo.admitPatient(token, backendAlertId, compiledNotes)
                    .onFailure { err ->
                        _uiState.update {
                            it.copy(isActionLoading = false, lastErrorMessage = err.message ?: "Admission failed")
                        }
                        onResult(Result.failure(err))
                        return@launch
                    }
            }

            val now = currentTimeString()
            val newAdmission = PatientAdmission(
                id = "PAT-${System.currentTimeMillis()}",
                backendAlertId = backendAlertId,
                emergencyId = emergencyId,
                patientName = patientName.trim(),
                contactPhone = contactPhone.trim(),
                contactEmail = contactEmail.trim(),
                vehicleInfo = vehicleInfo.trim(),
                injuryDescription = injuryDescription.trim(),
                medicalCondition = medicalCondition.trim(),
                admissionPriority = admissionPriority,
                admissionDateTime = admissionDateTime.ifBlank { currentDateTimeString() },
                admissionStatus = AdmissionStatus.ADMITTED,
                notes = notes.trim()
            )

            _uiState.update { state ->
                val updatedEmergencies = state.emergencies.map {
                    if (it.id == emergencyId) it.copy(status = EmergencyStatus.ADMITTED, admittedAt = now) else it
                }
                val event = HospitalActivityEvent(
                    id = "ACT-ADM-${newAdmission.id}",
                    title = "Patient ${newAdmission.patientName} admitted",
                    subtitle = "$emergencyId • ${admissionPriority.label}",
                    timestamp = now,
                    type = NotificationType.PATIENT_ADMITTED,
                    emergencyId = emergencyId
                )
                state.copy(
                    isActionLoading = false,
                    emergencies = updatedEmergencies,
                    admissions = listOf(newAdmission) + state.admissions,
                    activities = listOf(event) + state.activities.take(9)
                )
            }

            LiveSyncHub.upsertFromHospitalAction(
                emergencyId = emergencyId,
                status = "ADMITTED",
                hospitalName = profile.name,
                hospitalLat = profile.latitude.toDoubleOrNull() ?: 21.1458,
                hospitalLon = profile.longitude.toDoubleOrNull() ?: 79.0882,
                admissionNotes = compiledNotes,
                latitude = emergency?.latitude,
                longitude = emergency?.longitude
            )

            onResult(Result.success("${newAdmission.patientName} admitted successfully"))
        }
    }

    fun toggleAdmissionStatus(patientId: String) {
        var emId: String? = null
        var nextStatus: AdmissionStatus? = null

        _uiState.update { state ->
            val updated = state.admissions.map { patient ->
                if (patient.id == patientId) {
                    val toggled = if (patient.admissionStatus == AdmissionStatus.ADMITTED) {
                        AdmissionStatus.DISCHARGED
                    } else {
                        AdmissionStatus.ADMITTED
                    }
                    emId = patient.emergencyId
                    nextStatus = toggled
                    patient.copy(admissionStatus = toggled)
                } else {
                    patient
                }
            }
            state.copy(admissions = updated)
        }

        val emergencyId = emId
        val status = nextStatus
        if (emergencyId != null && status != null) {
            val profile = _uiState.value.hospitalProfile
            LiveSyncHub.upsertFromHospitalAction(
                emergencyId = emergencyId,
                status = if (status == AdmissionStatus.ADMITTED) "ADMITTED" else "DISCHARGED",
                hospitalName = profile.name,
                hospitalLat = profile.latitude.toDoubleOrNull() ?: 21.1458,
                hospitalLon = profile.longitude.toDoubleOrNull() ?: 79.0882
            )
        }
    }

    fun markNotificationRead(notificationId: String) {
        _uiState.update { state ->
            state.copy(
                notifications = state.notifications.map {
                    if (it.id == notificationId) it.copy(isRead = true) else it
                }
            )
        }
    }

    fun markAllNotificationsRead() {
        _uiState.update { state ->
            state.copy(notifications = state.notifications.map { it.copy(isRead = true) })
        }
    }

    fun updateHospitalProfile(updatedProfile: HospitalProfile) {
        _uiState.update { it.copy(hospitalProfile = updatedProfile) }
    }

    fun toggleHospitalOnlineStatus() {
        _uiState.update { state ->
            state.copy(
                hospitalProfile = state.hospitalProfile.copy(isActive = !state.hospitalProfile.isActive)
            )
        }
    }

    private fun currentTimeString(): String =
        SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())

    private fun currentDateTimeString(): String =
        SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date())

    private fun loadOrInitializeFleetUnits(total: Int, available: Int, defaultPhone: String): List<Ambulance> {
        val raw = fleetPrefs.getString("units_json", null)
        if (!raw.isNullOrBlank()) {
            try {
                val arr = JSONArray(raw)
                val parsed = mutableListOf<Ambulance>()
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val statusName = obj.optString("status", AmbulanceStatus.AVAILABLE.name)
                    val status = runCatching { AmbulanceStatus.valueOf(statusName) }
                        .getOrDefault(AmbulanceStatus.AVAILABLE)
                    parsed.add(
                        Ambulance(
                            id = obj.getString("id"),
                            registrationNumber = obj.getString("reg"),
                            vehicleType = obj.getString("type"),
                            driverName = obj.getString("driver"),
                            driverPhone = obj.getString("phone"),
                            status = status
                        )
                    )
                }
                if (parsed.isNotEmpty()) {
                    return reconcileFleetSize(parsed, total, available, defaultPhone)
                }
            } catch (_: Exception) {
            }
        }
        return reconcileFleetSize(emptyList(), total, available, defaultPhone)
    }

    private fun reconcileFleetSize(
        current: List<Ambulance>,
        targetTotal: Int,
        targetAvailable: Int,
        defaultPhone: String
    ): List<Ambulance> {
        val list = current.toMutableList()
        var idx = list.size + 1
        while (list.size < targetTotal) {
            val status = if (list.count { it.status == AmbulanceStatus.AVAILABLE } < targetAvailable) {
                AmbulanceStatus.AVAILABLE
            } else {
                AmbulanceStatus.BUSY
            }
            list.add(
                Ambulance(
                    id = "AMB-UNIT-$idx",
                    registrationNumber = "AMB-${idx.toString().padStart(2, '0')}",
                    vehicleType = if (idx % 2 == 1) "ALS (Advanced Life Support)" else "BLS (Basic Life Support)",
                    driverName = "Emergency Unit $idx",
                    driverPhone = defaultPhone.ifBlank { "108" },
                    status = status
                )
            )
            idx++
        }
        return list
    }

    private fun saveFleetUnits(units: List<Ambulance>) {
        val arr = JSONArray()
        units.forEach { u ->
            arr.put(
                JSONObject().apply {
                    put("id", u.id)
                    put("reg", u.registrationNumber)
                    put("type", u.vehicleType)
                    put("driver", u.driverName)
                    put("phone", u.driverPhone)
                    put("status", u.status.name)
                }
            )
        }
        fleetPrefs.edit().putString("units_json", arr.toString()).apply()
    }
}
