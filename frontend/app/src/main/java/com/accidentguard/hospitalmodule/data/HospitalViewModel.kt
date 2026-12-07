package com.accidentguard.hospitalmodule.data

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.accidentguard.data.local.TokenManager
import com.accidentguard.data.repository.HospitalRepository
import com.accidentguard.data.sync.LiveSyncHub
import com.accidentguard.data.sync.SyncedEmergency
import com.accidentguard.hospitalmodule.models.AdmissionStatus
import com.accidentguard.hospitalmodule.models.AdmissionType
import com.accidentguard.hospitalmodule.models.Ambulance
import com.accidentguard.hospitalmodule.models.AmbulanceStatus
import com.accidentguard.hospitalmodule.models.DispatchRecord
import com.accidentguard.hospitalmodule.models.DispatchStep
import com.accidentguard.hospitalmodule.models.EmergencyAlert
import com.accidentguard.hospitalmodule.models.EmergencySeverity
import com.accidentguard.hospitalmodule.models.EmergencyStatus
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class HospitalUiState(
    val hospitalProfile: HospitalProfile = defaultProfile(),
    val emergencies: List<EmergencyAlert> = defaultEmergencies(),
    val ambulances: List<Ambulance> = defaultAmbulances(),
    val dispatches: Map<String, DispatchRecord> = defaultDispatches(),
    val notifications: List<HospitalNotification> = defaultNotifications(),
    val admissions: List<PatientAdmission> = defaultAdmissions()
) {
    val pendingAlertsCount: Int
        get() = emergencies.count { it.status == EmergencyStatus.PENDING }

    val activeDispatchesCount: Int
        get() = dispatches.values.count { it.currentStep != DispatchStep.COMPLETED }

    val availableAmbulancesCount: Int
        get() = ambulances.count { it.status == AmbulanceStatus.AVAILABLE }

    val admittedPatientsCount: Int
        get() = admissions.count { it.admissionStatus == AdmissionStatus.ADMITTED }

    val unreadNotificationsCount: Int
        get() = notifications.count { !it.isRead }
}

class HospitalViewModel(application: Application) : AndroidViewModel(application) {

    private val tokenManager = TokenManager(application)
    private val repo = HospitalRepository()
    private val seenLiveEmergencyIds = mutableSetOf<String>()

    private val _uiState = MutableStateFlow(HospitalUiState())
    val uiState: StateFlow<HospitalUiState> = _uiState.asStateFlow()

    init {
        observeLiveSyncHub()
        startBackendAutoSync()
    }

    private fun observeLiveSyncHub() {
        viewModelScope.launch {
            LiveSyncHub.syncedEmergencies.collect { syncedList ->
                if (syncedList.isEmpty()) return@collect
                mergeSyncedEmergencies(syncedList)
            }
        }
    }

    private fun startBackendAutoSync() {
        viewModelScope.launch {
            while (isActive) {
                val token = tokenManager.getAuthToken()
                if (!token.isNullOrBlank() && tokenManager.isHospital()) {
                    val profile = _uiState.value.hospitalProfile
                    val hospLat = profile.latitude.toDoubleOrNull() ?: 23.2599
                    val hospLon = profile.longitude.toDoubleOrNull() ?: 77.4126

                    repo.getAlerts(token).onSuccess { alerts ->
                        LiveSyncHub.syncFromBackendHospitalAlerts(
                            alerts = alerts,
                            hospitalName = profile.name,
                            hospitalLat = hospLat,
                            hospitalLon = hospLon
                        )
                    }
                    repo.getStats(token).onSuccess { stats ->
                        tokenManager.saveHospitalFleet(
                            stats.totalAmbulances,
                            stats.availableAmbulances
                        )
                    }
                }
                delay(4000)
            }
        }
    }

    private fun mergeSyncedEmergencies(syncedList: List<SyncedEmergency>) {
        _uiState.update { state ->
            val currentMap = state.emergencies.associateBy { it.id }.toMutableMap()
            val newNotifications = mutableListOf<HospitalNotification>()
            val newDispatches = state.dispatches.toMutableMap()
            val hospLat = state.hospitalProfile.latitude.toDoubleOrNull() ?: 23.2599
            val hospLon = state.hospitalProfile.longitude.toDoubleOrNull() ?: 77.4126

            syncedList.forEach { synced ->
                val existing = currentMap[synced.emergencyId]
                val mappedStatus = when (synced.hospitalStatus.uppercase()) {
                    "PENDING" -> EmergencyStatus.PENDING
                    "ACCEPTED" -> EmergencyStatus.ACCEPTED
                    "DISPATCHED", "ON_THE_WAY", "ARRIVED_AT_SCENE", "ARRIVED_AT_HOSPITAL" -> EmergencyStatus.DISPATCHED
                    "REJECTED", "CANCELLED" -> EmergencyStatus.REJECTED
                    "ADMITTED", "DISCHARGED", "COMPLETED" -> EmergencyStatus.COMPLETED
                    else -> existing?.status ?: EmergencyStatus.PENDING
                }

                val severity = when {
                    synced.impactG >= 5.0f -> EmergencySeverity.HIGH
                    synced.impactG >= 2.5f -> EmergencySeverity.MEDIUM
                    else -> EmergencySeverity.LOW
                }

                val dist = LiveSyncHub.calculateDistanceKm(
                    synced.latitude,
                    synced.longitude,
                    hospLat,
                    hospLon
                )
                val eta = synced.etaMinutes ?: LiveSyncHub.estimateEtaMinutes(dist)

                val alert = EmergencyAlert(
                    id = synced.emergencyId,
                    dateTime = synced.dateTime.ifBlank { currentDateTimeString() },
                    location = synced.locationText,
                    landmark = "Victim: ${synced.victimName} (${synced.vehicleName} • ${synced.vehicleNumber})",
                    description = "Live crash telemetry detected (${synced.impactG}G impact). Vehicle: ${synced.vehicleName} (${synced.vehicleNumber}). Contact: ${synced.victimPhone}.",
                    victimsCount = existing?.victimsCount ?: 1,
                    vehiclesCount = existing?.vehiclesCount ?: 1,
                    severity = severity,
                    status = mappedStatus,
                    timeAgo = if (existing == null) "Just now" else existing.timeAgo,
                    latitude = synced.latitude,
                    longitude = synced.longitude,
                    distanceKm = dist,
                    etaMinutes = eta,
                    rejectionReason = synced.rejectionReason
                        ?: if (synced.hospitalStatus == "CANCELLED") "Cancelled by user" else existing?.rejectionReason,
                    rejectionRemarks = synced.rejectionRemarks ?: existing?.rejectionRemarks,
                    assignedAmbulanceId = existing?.assignedAmbulanceId,
                    backendAlertId = synced.backendAlertId ?: existing?.backendAlertId,
                    victimName = synced.victimName,
                    victimPhone = synced.victimPhone,
                    vehicleInfo = "${synced.vehicleName} (${synced.vehicleNumber})"
                )

                currentMap[synced.emergencyId] = alert

                if (existing == null && seenLiveEmergencyIds.add(synced.emergencyId) && mappedStatus == EmergencyStatus.PENDING) {
                    newNotifications.add(
                        HospitalNotification(
                            id = "NOTIF-LIVE-${synced.emergencyId}-${System.currentTimeMillis()}",
                            type = NotificationType.NEW_EMERGENCY,
                            title = "Live Emergency Alert",
                            subtitle = "${synced.emergencyId} • ${synced.victimName} (${synced.impactG}G)",
                            timestamp = "Just now",
                            isRead = false,
                            targetEmergencyId = synced.emergencyId
                        )
                    )
                }

                if (!synced.ambulanceNumber.isNullOrBlank() && !newDispatches.containsKey(synced.emergencyId)) {
                    newDispatches[synced.emergencyId] = DispatchRecord(
                        emergencyId = synced.emergencyId,
                        ambulanceId = "AMB-LIVE",
                        ambulanceReg = synced.ambulanceNumber,
                        driverName = synced.driverName ?: "Emergency Team",
                        driverPhone = synced.driverPhone ?: "108",
                        currentStep = DispatchStep.ON_THE_WAY,
                        stepTimestamps = mapOf(
                            DispatchStep.ACCEPTED to currentTimeString(),
                            DispatchStep.DISPATCHED to currentTimeString()
                        ),
                        etaMinutes = eta,
                        distanceKm = dist
                    )
                }
            }

            // Keep live synced emergencies ordered newest first above defaults
            val syncedIds = syncedList.map { it.emergencyId }.toSet()
            val liveFirst = syncedList.mapNotNull { currentMap[it.emergencyId] }
            val remaining = state.emergencies.filter { it.id !in syncedIds }

            state.copy(
                emergencies = liveFirst + remaining,
                dispatches = newDispatches,
                notifications = newNotifications + state.notifications
            )
        }
    }

    private fun currentTimeString(): String {
        return SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
    }

    private fun currentDateTimeString(): String {
        return SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date())
    }

    fun getLatestActiveDispatch(): DispatchRecord? =
        _uiState.value.dispatches.values.firstOrNull { it.currentStep != DispatchStep.COMPLETED }
            ?: _uiState.value.dispatches.values.firstOrNull()

    fun acceptEmergency(emergencyId: String) {
        val alert = _uiState.value.emergencies.find { it.id == emergencyId }
        val profile = _uiState.value.hospitalProfile

        _uiState.update { state ->
            val updated = state.emergencies.map { item ->
                if (item.id == emergencyId && item.status == EmergencyStatus.PENDING) {
                    item.copy(status = EmergencyStatus.ACCEPTED)
                } else {
                    item
                }
            }
            val newNotification = HospitalNotification(
                id = "NOTIF-${System.currentTimeMillis()}",
                type = NotificationType.EMERGENCY_ACCEPTED,
                title = "Emergency Accepted",
                subtitle = "$emergencyId accepted for response",
                timestamp = "Just now",
                isRead = false,
                targetEmergencyId = emergencyId
            )
            state.copy(
                emergencies = updated,
                notifications = listOf(newNotification) + state.notifications
            )
        }

        LiveSyncHub.upsertFromHospitalAction(
            emergencyId = emergencyId,
            status = "ACCEPTED",
            hospitalName = profile.name,
            hospitalLat = profile.latitude.toDoubleOrNull() ?: 23.2599,
            hospitalLon = profile.longitude.toDoubleOrNull() ?: 77.4126,
            etaMinutes = alert?.etaMinutes,
            latitude = alert?.latitude,
            longitude = alert?.longitude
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
            hospitalLat = profile.latitude.toDoubleOrNull() ?: 23.2599,
            hospitalLon = profile.longitude.toDoubleOrNull() ?: 77.4126,
            rejectionReason = reason,
            rejectionRemarks = remarks.ifBlank { null },
            latitude = alert?.latitude,
            longitude = alert?.longitude
        )
    }

    fun dispatchAmbulance(emergencyId: String, ambulanceId: String) {
        val currentState = _uiState.value
        val emergency = currentState.emergencies.find { it.id == emergencyId } ?: return
        val ambulance = currentState.ambulances.find { it.id == ambulanceId } ?: return
        val profile = currentState.hospitalProfile

        _uiState.update { state ->
            val now = currentTimeString()

            val updatedEmergencies = state.emergencies.map { alert ->
                if (alert.id == emergencyId) {
                    alert.copy(
                        status = EmergencyStatus.DISPATCHED,
                        assignedAmbulanceId = ambulance.id
                    )
                } else {
                    alert
                }
            }

            val updatedAmbulances = state.ambulances.map { amb ->
                if (amb.id == ambulanceId) amb.copy(status = AmbulanceStatus.DISPATCHED) else amb
            }

            val dispatchRecord = DispatchRecord(
                emergencyId = emergencyId,
                ambulanceId = ambulance.id,
                ambulanceReg = ambulance.registrationNumber,
                driverName = ambulance.driverName,
                driverPhone = ambulance.driverPhone,
                currentStep = DispatchStep.ON_THE_WAY,
                stepTimestamps = mapOf(
                    DispatchStep.ACCEPTED to now,
                    DispatchStep.DISPATCHED to now
                ),
                etaMinutes = emergency.etaMinutes,
                distanceKm = emergency.distanceKm
            )

            val newNotification = HospitalNotification(
                id = "NOTIF-${System.currentTimeMillis()}",
                type = NotificationType.AMBULANCE_DISPATCHED,
                title = "Ambulance Dispatched",
                subtitle = "${ambulance.registrationNumber} • $emergencyId",
                timestamp = "Just now",
                isRead = false,
                targetEmergencyId = emergencyId
            )

            state.copy(
                emergencies = updatedEmergencies,
                ambulances = updatedAmbulances,
                dispatches = state.dispatches + (emergencyId to dispatchRecord),
                notifications = listOf(newNotification) + state.notifications
            )
        }

        LiveSyncHub.upsertFromHospitalAction(
            emergencyId = emergencyId,
            status = "ON_THE_WAY",
            hospitalName = profile.name,
            hospitalLat = profile.latitude.toDoubleOrNull() ?: 23.2599,
            hospitalLon = profile.longitude.toDoubleOrNull() ?: 77.4126,
            ambulanceNumber = ambulance.registrationNumber,
            driverName = ambulance.driverName,
            driverPhone = ambulance.driverPhone,
            etaMinutes = emergency.etaMinutes,
            latitude = emergency.latitude,
            longitude = emergency.longitude
        )

        val token = tokenManager.getAuthToken()
        val backendAlertId = emergency.backendAlertId
        if (!token.isNullOrBlank() && backendAlertId != null) {
            viewModelScope.launch {
                repo.dispatchAmbulance(
                    token = token,
                    alertId = backendAlertId,
                    ambulanceNumber = ambulance.registrationNumber,
                    driverName = ambulance.driverName,
                    driverPhone = ambulance.driverPhone,
                    etaMinutes = emergency.etaMinutes,
                    notes = "Dispatched from Hospital Operations Center"
                )
            }
        }
    }

    fun updateDispatchStep(emergencyId: String, nextStep: DispatchStep) {
        val currentState = _uiState.value
        val currentDispatch = currentState.dispatches[emergencyId] ?: return
        val emergency = currentState.emergencies.find { it.id == emergencyId }
        val profile = currentState.hospitalProfile

        _uiState.update { state ->
            val current = state.dispatches[emergencyId] ?: return@update state
            val now = currentTimeString()
            val updatedTimestamps = current.stepTimestamps.toMutableMap()

            DispatchStep.entries.filter { it.order <= nextStep.order }.forEach { step ->
                if (!updatedTimestamps.containsKey(step)) {
                    updatedTimestamps[step] = now
                }
            }

            val updatedDispatch = current.copy(
                currentStep = nextStep,
                stepTimestamps = updatedTimestamps,
                etaMinutes = if (nextStep.order >= DispatchStep.ARRIVED_AT_SCENE.order) 0 else current.etaMinutes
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
                    if (it.id == current.ambulanceId) it.copy(status = AmbulanceStatus.AVAILABLE) else it
                }
            } else {
                state.ambulances
            }

            state.copy(
                dispatches = state.dispatches + (emergencyId to updatedDispatch),
                emergencies = updatedEmergencies,
                ambulances = updatedAmbulances
            )
        }

        val syncStatus = when (nextStep) {
            DispatchStep.ACCEPTED -> "ACCEPTED"
            DispatchStep.DISPATCHED -> "DISPATCHED"
            DispatchStep.ON_THE_WAY -> "ON_THE_WAY"
            DispatchStep.ARRIVED_AT_SCENE -> "ARRIVED_AT_SCENE"
            DispatchStep.ARRIVED_AT_HOSPITAL -> "ARRIVED_AT_HOSPITAL"
            DispatchStep.COMPLETED -> "COMPLETED"
        }

        LiveSyncHub.upsertFromHospitalAction(
            emergencyId = emergencyId,
            status = syncStatus,
            hospitalName = profile.name,
            hospitalLat = profile.latitude.toDoubleOrNull() ?: 23.2599,
            hospitalLon = profile.longitude.toDoubleOrNull() ?: 77.4126,
            ambulanceNumber = currentDispatch.ambulanceReg,
            driverName = currentDispatch.driverName,
            driverPhone = currentDispatch.driverPhone,
            etaMinutes = if (nextStep.order >= DispatchStep.ARRIVED_AT_SCENE.order) 0 else currentDispatch.etaMinutes,
            latitude = emergency?.latitude,
            longitude = emergency?.longitude
        )
    }

    fun addAmbulance(
        registrationNumber: String,
        vehicleType: String,
        driverName: String,
        driverPhone: String,
        initialStatus: AmbulanceStatus
    ) {
        _uiState.update { state ->
            val newAmbulance = Ambulance(
                id = "AMB-${System.currentTimeMillis()}",
                registrationNumber = registrationNumber.trim().uppercase(),
                vehicleType = vehicleType,
                driverName = driverName.trim(),
                driverPhone = driverPhone.trim(),
                status = initialStatus
            )
            val newList = listOf(newAmbulance) + state.ambulances
            syncFleetToBackend(newList)
            state.copy(ambulances = newList)
        }
    }

    fun updateAmbulanceStatus(ambulanceId: String, newStatus: AmbulanceStatus) {
        _uiState.update { state ->
            val updated = state.ambulances.map { amb ->
                if (amb.id == ambulanceId) amb.copy(status = newStatus) else amb
            }
            syncFleetToBackend(updated)
            state.copy(ambulances = updated)
        }
    }

    private fun syncFleetToBackend(ambulances: List<Ambulance>) {
        val token = tokenManager.getAuthToken() ?: return
        if (!tokenManager.isHospital()) return
        val total = ambulances.size
        val available = ambulances.count { it.status == AmbulanceStatus.AVAILABLE }
        viewModelScope.launch {
            repo.updateFleet(token, total, available)
        }
    }

    fun admitPatient(
        emergencyId: String,
        patientName: String,
        age: Int,
        gender: String,
        injuryInfo: String,
        admissionDateTime: String,
        admissionType: AdmissionType,
        admissionStatus: AdmissionStatus,
        notes: String
    ) {
        val emergency = _uiState.value.emergencies.find { it.id == emergencyId }
        val profile = _uiState.value.hospitalProfile

        _uiState.update { state ->
            val newAdmission = PatientAdmission(
                id = "PAT-${System.currentTimeMillis()}",
                emergencyId = emergencyId,
                patientName = patientName.trim(),
                age = age,
                gender = gender,
                injuryInfo = injuryInfo.trim(),
                admissionDateTime = admissionDateTime.ifBlank { currentDateTimeString() },
                admissionType = admissionType,
                admissionStatus = admissionStatus,
                notes = notes.trim()
            )
            val newNotification = HospitalNotification(
                id = "NOTIF-${System.currentTimeMillis()}",
                type = NotificationType.PATIENT_ADMITTED,
                title = "Patient Admitted",
                subtitle = "${newAdmission.patientName} • $emergencyId",
                timestamp = "Just now",
                isRead = false,
                targetEmergencyId = emergencyId,
                targetAdmissionId = newAdmission.id
            )
            state.copy(
                admissions = listOf(newAdmission) + state.admissions,
                notifications = listOf(newNotification) + state.notifications
            )
        }

        LiveSyncHub.upsertFromHospitalAction(
            emergencyId = emergencyId,
            status = if (admissionStatus == AdmissionStatus.ADMITTED) "ADMITTED" else "DISCHARGED",
            hospitalName = profile.name,
            hospitalLat = profile.latitude.toDoubleOrNull() ?: 23.2599,
            hospitalLon = profile.longitude.toDoubleOrNull() ?: 77.4126,
            admissionNotes = "${injuryInfo.trim()} • ${notes.trim()}".trim(' ', '•'),
            latitude = emergency?.latitude,
            longitude = emergency?.longitude
        )

        val token = tokenManager.getAuthToken()
        val backendAlertId = emergency?.backendAlertId
        if (!token.isNullOrBlank() && backendAlertId != null) {
            viewModelScope.launch {
                repo.admitPatient(
                    token = token,
                    alertId = backendAlertId,
                    notes = notes.ifBlank { injuryInfo }
                )
            }
        }
    }

    fun toggleAdmissionStatus(patientId: String) {
        var toggledEmergencyId: String? = null
        var nextStatusEnum: AdmissionStatus? = null

        _uiState.update { state ->
            val updated = state.admissions.map { patient ->
                if (patient.id == patientId) {
                    val nextStatus = if (patient.admissionStatus == AdmissionStatus.ADMITTED) {
                        AdmissionStatus.DISCHARGED
                    } else {
                        AdmissionStatus.ADMITTED
                    }
                    toggledEmergencyId = patient.emergencyId
                    nextStatusEnum = nextStatus
                    patient.copy(admissionStatus = nextStatus)
                } else {
                    patient
                }
            }
            state.copy(admissions = updated)
        }

        val emId = toggledEmergencyId
        val next = nextStatusEnum
        if (emId != null && next != null) {
            val profile = _uiState.value.hospitalProfile
            LiveSyncHub.upsertFromHospitalAction(
                emergencyId = emId,
                status = if (next == AdmissionStatus.ADMITTED) "ADMITTED" else "DISCHARGED",
                hospitalName = profile.name,
                hospitalLat = profile.latitude.toDoubleOrNull() ?: 23.2599,
                hospitalLon = profile.longitude.toDoubleOrNull() ?: 77.4126
            )
        }
    }

    fun markNotificationRead(notificationId: String) {
        _uiState.update { state ->
            val updated = state.notifications.map { notif ->
                if (notif.id == notificationId) notif.copy(isRead = true) else notif
            }
            state.copy(notifications = updated)
        }
    }

    fun markAllNotificationsRead() {
        _uiState.update { state ->
            state.copy(notifications = state.notifications.map { it.copy(isRead = true) })
        }
    }

    fun updateHospitalProfile(updatedProfile: HospitalProfile) {
        _uiState.update { state ->
            state.copy(hospitalProfile = updatedProfile)
        }
    }
}

private fun defaultProfile() = HospitalProfile(
    name = "City Care Hospital",
    isActive = true,
    email = "citycare@hospital.com",
    phone = "0755-1234567",
    address = "Hoshangabad Road, Bhopal, MP",
    city = "Bhopal",
    state = "Madhya Pradesh",
    latitude = "23.2599",
    longitude = "77.4126"
)

private fun defaultEmergencies() = listOf(
    EmergencyAlert(
        id = "ACC-2025-0342",
        dateTime = "12 Jan 2025, 10:24 AM",
        location = "Hoshangabad Road, Bhopal",
        landmark = "Near Habibganj Railway Crossing",
        description = "Two-wheeler and car collision, multiple injuries reported.",
        victimsCount = 2,
        vehiclesCount = 1,
        severity = EmergencySeverity.HIGH,
        status = EmergencyStatus.PENDING,
        timeAgo = "10 min ago",
        latitude = 23.2120,
        longitude = 77.4345,
        distanceKm = 6.4,
        etaMinutes = 12
    ),
    EmergencyAlert(
        id = "ACC-2025-0341",
        dateTime = "12 Jan 2025, 10:12 AM",
        location = "Airport Road, Bhopal",
        landmark = "Lalghati Square Junction",
        description = "Side-impact collision near Lalghati junction, moderate fractures.",
        victimsCount = 1,
        vehiclesCount = 2,
        severity = EmergencySeverity.MEDIUM,
        status = EmergencyStatus.PENDING,
        timeAgo = "22 min ago",
        latitude = 23.2810,
        longitude = 77.3620,
        distanceKm = 8.1,
        etaMinutes = 16
    ),
    EmergencyAlert(
        id = "ACC-2025-0340",
        dateTime = "12 Jan 2025, 09:59 AM",
        location = "MP Nagar, Bhopal",
        landmark = "Zone-2 Traffic Signal",
        description = "Multi-vehicle collision near Zone-2 signal, immediate trauma response required.",
        victimsCount = 3,
        vehiclesCount = 2,
        severity = EmergencySeverity.HIGH,
        status = EmergencyStatus.ACCEPTED,
        timeAgo = "35 min ago",
        latitude = 23.2332,
        longitude = 77.4343,
        distanceKm = 4.2,
        etaMinutes = 9
    ),
    EmergencyAlert(
        id = "ACC-2025-0339",
        dateTime = "12 Jan 2025, 09:44 AM",
        location = "Ayodhya Bypass, Bhopal",
        landmark = "Near Minal Residency Gate",
        description = "Two-wheeler skid incident on bypass service lane, patient conscious.",
        victimsCount = 1,
        vehiclesCount = 1,
        severity = EmergencySeverity.LOW,
        status = EmergencyStatus.REJECTED,
        timeAgo = "50 min ago",
        latitude = 23.2850,
        longitude = 77.4650,
        distanceKm = 11.5,
        etaMinutes = 22,
        rejectionReason = "Outside service capability",
        rejectionRemarks = "Referred to nearest trauma center on Ayodhya Bypass."
    ),
    EmergencyAlert(
        id = "ACC-2025-0338",
        dateTime = "12 Jan 2025, 09:15 AM",
        location = "Kolar Road, Bhopal",
        landmark = "Kolar Tiraha Circle",
        description = "Head-on collision near Kolar Tiraha, ambulance currently en route.",
        victimsCount = 2,
        vehiclesCount = 2,
        severity = EmergencySeverity.HIGH,
        status = EmergencyStatus.DISPATCHED,
        timeAgo = "1 hr ago",
        latitude = 23.1912,
        longitude = 77.4190,
        distanceKm = 5.8,
        etaMinutes = 11,
        assignedAmbulanceId = "AMB-02"
    ),
    EmergencyAlert(
        id = "ACC-2025-0337",
        dateTime = "12 Jan 2025, 08:40 AM",
        location = "BHEL Habibganj, Bhopal",
        landmark = "Habibganj Naka Chowk",
        description = "Auto-rickshaw overturn near Habibganj Naka, one passenger injured.",
        victimsCount = 1,
        vehiclesCount = 1,
        severity = EmergencySeverity.MEDIUM,
        status = EmergencyStatus.PENDING,
        timeAgo = "1 hr 30 min ago",
        latitude = 23.2290,
        longitude = 77.4385,
        distanceKm = 3.9,
        etaMinutes = 8
    ),
    EmergencyAlert(
        id = "ACC-2025-0336",
        dateTime = "12 Jan 2025, 08:10 AM",
        location = "Arera Colony, Bhopal",
        landmark = "E-4 Sector Crossing",
        description = "Intersection collision at E-4 Arera Colony with airbag deployment.",
        victimsCount = 2,
        vehiclesCount = 2,
        severity = EmergencySeverity.MEDIUM,
        status = EmergencyStatus.PENDING,
        timeAgo = "2 hrs ago",
        latitude = 23.2180,
        longitude = 77.4290,
        distanceKm = 3.4,
        etaMinutes = 7
    ),
    EmergencyAlert(
        id = "ACC-2025-0335",
        dateTime = "12 Jan 2025, 07:45 AM",
        location = "Shahpura Lake Road, Bhopal",
        landmark = "Near Shahpura Park",
        description = "Sedan hit road divider near Shahpura Lake, emergency medical check needed.",
        victimsCount = 1,
        vehiclesCount = 1,
        severity = EmergencySeverity.HIGH,
        status = EmergencyStatus.PENDING,
        timeAgo = "2 hrs 30 min ago",
        latitude = 23.2050,
        longitude = 77.4210,
        distanceKm = 4.7,
        etaMinutes = 10
    )
)

private fun defaultAmbulances() = listOf(
    Ambulance(
        id = "AMB-01",
        registrationNumber = "MP04 AB 1234",
        vehicleType = "ALS (Advanced Life Support)",
        driverName = "Suresh Yadav",
        driverPhone = "9876543210",
        status = AmbulanceStatus.AVAILABLE
    ),
    Ambulance(
        id = "AMB-02",
        registrationNumber = "MP04 CD 5678",
        vehicleType = "ALS (Advanced Life Support)",
        driverName = "Vikram Singh",
        driverPhone = "9826112233",
        status = AmbulanceStatus.DISPATCHED
    ),
    Ambulance(
        id = "AMB-03",
        registrationNumber = "MP04 EF 9012",
        vehicleType = "BLS (Basic Life Support)",
        driverName = "Ravi Gupta",
        driverPhone = "9893044556",
        status = AmbulanceStatus.AVAILABLE
    ),
    Ambulance(
        id = "AMB-04",
        registrationNumber = "MP04 GH 3456",
        vehicleType = "ICU Mobile Unit",
        driverName = "Deepak Singh",
        driverPhone = "9755667788",
        status = AmbulanceStatus.MAINTENANCE
    ),
    Ambulance(
        id = "AMB-05",
        registrationNumber = "MP04 KL 2468",
        vehicleType = "ALS (Advanced Life Support)",
        driverName = "Amit Sharma",
        driverPhone = "9827099887",
        status = AmbulanceStatus.AVAILABLE
    ),
    Ambulance(
        id = "AMB-06",
        registrationNumber = "MP04 MN 1357",
        vehicleType = "BLS (Basic Life Support)",
        driverName = "Rajesh Verma",
        driverPhone = "9981234567",
        status = AmbulanceStatus.AVAILABLE
    ),
    Ambulance(
        id = "AMB-07",
        registrationNumber = "MP04 PQ 7788",
        vehicleType = "First Responder Van",
        driverName = "Sunil Patel",
        driverPhone = "9425011223",
        status = AmbulanceStatus.AVAILABLE
    )
)

private fun defaultDispatches() = mapOf(
    "ACC-2025-0338" to DispatchRecord(
        emergencyId = "ACC-2025-0338",
        ambulanceId = "AMB-02",
        ambulanceReg = "MP04 CD 5678",
        driverName = "Vikram Singh",
        driverPhone = "9826112233",
        currentStep = DispatchStep.ON_THE_WAY,
        stepTimestamps = mapOf(
            DispatchStep.ACCEPTED to "09:17 AM",
            DispatchStep.DISPATCHED to "09:20 AM"
        ),
        etaMinutes = 11,
        distanceKm = 5.8
    )
)

private fun defaultNotifications() = listOf(
    HospitalNotification(
        id = "NOTIF-1",
        type = NotificationType.NEW_EMERGENCY,
        title = "New Emergency Alert",
        subtitle = "ACC-2025-0342 • 2 victims reported",
        timestamp = "2 min ago",
        isRead = false,
        targetEmergencyId = "ACC-2025-0342"
    ),
    HospitalNotification(
        id = "NOTIF-2",
        type = NotificationType.AMBULANCE_DISPATCHED,
        title = "Ambulance Dispatched",
        subtitle = "MP04 CD 5678 • ACC-2025-0338",
        timestamp = "5 min ago",
        isRead = false,
        targetEmergencyId = "ACC-2025-0338"
    ),
    HospitalNotification(
        id = "NOTIF-3",
        type = NotificationType.PATIENT_ADMITTED,
        title = "Patient Admitted",
        subtitle = "Rajesh Kumar • ACC-2025-0340",
        timestamp = "18 min ago",
        isRead = false,
        targetAdmissionId = "PAT-1"
    ),
    HospitalNotification(
        id = "NOTIF-4",
        type = NotificationType.EMERGENCY_ACCEPTED,
        title = "Emergency Accepted",
        subtitle = "ACC-2025-0340 accepted",
        timestamp = "25 min ago",
        isRead = true,
        targetEmergencyId = "ACC-2025-0340"
    )
)

private fun defaultAdmissions() = listOf(
    PatientAdmission(
        id = "PAT-1",
        emergencyId = "ACC-2025-0340",
        patientName = "Rajesh Kumar",
        age = 28,
        gender = "Male",
        injuryInfo = "Head injury",
        admissionDateTime = "12 Jan, 11:20 AM",
        admissionType = AdmissionType.EMERGENCY,
        admissionStatus = AdmissionStatus.ADMITTED,
        notes = "Under observation, CT scan advised."
    ),
    PatientAdmission(
        id = "PAT-2",
        emergencyId = "ACC-2025-0340",
        patientName = "Aman Verma",
        age = 24,
        gender = "Male",
        injuryInfo = "Right leg fracture",
        admissionDateTime = "12 Jan, 11:25 AM",
        admissionType = AdmissionType.TRAUMA_ICU,
        admissionStatus = AdmissionStatus.ADMITTED,
        notes = "Orthopedic evaluation and splint applied."
    ),
    PatientAdmission(
        id = "PAT-3",
        emergencyId = "ACC-2025-0340",
        patientName = "Pooja Singh",
        age = 32,
        gender = "Female",
        injuryInfo = "Minor lacerations & shock",
        admissionDateTime = "12 Jan, 10:40 AM",
        admissionType = AdmissionType.OBSERVATION,
        admissionStatus = AdmissionStatus.ADMITTED,
        notes = "Vitals stable, IV fluids started."
    ),
    PatientAdmission(
        id = "PAT-4",
        emergencyId = "ACC-2025-0338",
        patientName = "Vikram Das",
        age = 40,
        gender = "Male",
        injuryInfo = "Rib contusion",
        admissionDateTime = "11 Jan, 09:15 PM",
        admissionType = AdmissionType.EMERGENCY,
        admissionStatus = AdmissionStatus.ADMITTED,
        notes = "Chest X-ray clear, pain management ongoing."
    ),
    PatientAdmission(
        id = "PAT-5",
        emergencyId = "ACC-2025-0331",
        patientName = "Neha Joshi",
        age = 29,
        gender = "Female",
        injuryInfo = "Wrist sprain",
        admissionDateTime = "10 Jan, 04:10 PM",
        admissionType = AdmissionType.OBSERVATION,
        admissionStatus = AdmissionStatus.DISCHARGED,
        notes = "Discharged in stable condition with follow-up."
    )
)
