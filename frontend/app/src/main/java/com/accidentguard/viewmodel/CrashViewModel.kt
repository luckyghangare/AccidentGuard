package com.accidentguard.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.accidentguard.data.local.TokenManager
import com.accidentguard.data.model.AccidentCreateRequest
import com.accidentguard.data.repository.AccidentRepository
import com.accidentguard.data.repository.CallRepository
import com.accidentguard.data.repository.VehicleRepository
import com.accidentguard.data.service.CallService
import com.accidentguard.data.sync.LiveSyncHub
import com.accidentguard.ui.notification.NotificationHelper
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class CrashAlertState(
    val isCrashDetected: Boolean = false,
    val vehicleName: String = "Vehicle",
    val crashTime: String = "Just now",
    val locationStr: String = "Live GPS Location",
    val impactG: Float = 4.8f,
    val countdownSeconds: Int = 10,
    val alertStatusMessage: String = "System monitoring vehicle",
    val isCancelled: Boolean = false,
    val isSending: Boolean = false,
    val isSent: Boolean = false,
    val errorMessage: String? = null,
    val reportedAccidentId: Long? = null,
    val activeCallSessionId: Int? = null,
    val livekitToken: String? = null,
    val livekitUrl: String? = null
)

class CrashViewModel(application: Application) : AndroidViewModel(application) {
    private val tokenManager = TokenManager(application)
    private val vehicleRepo = VehicleRepository()
    private val accidentRepo = AccidentRepository()
    private val callRepo = CallRepository(com.accidentguard.data.api.RetrofitClient.apiService)
    private val notificationHelper = NotificationHelper(application)
    private var timerJob: Job? = null

    private val _uiState = MutableStateFlow(CrashAlertState())
    val uiState: StateFlow<CrashAlertState> = _uiState

    fun triggerSimulatedCrash() {
        if (_uiState.value.isSending || _uiState.value.isSent) return
        timerJob?.cancel()
        val (lat, lon) = LiveSyncHub.userLocation.value
        val locFormatted = if (lat != 0.0 || lon != 0.0) {
            String.format(java.util.Locale.US, "%.4f, %.4f", lat, lon)
        } else {
            "GPS Coordinates Unavailable"
        }

        _uiState.value = CrashAlertState(
            isCrashDetected = true,
            vehicleName = "Active Vehicle",
            crashTime = "Just Now",
            locationStr = locFormatted,
            impactG = 5.2f,
            countdownSeconds = 10,
            alertStatusMessage = "SOS activated. Reporting emergency in 10s...",
            isCancelled = false,
            isSending = false,
            isSent = false,
            errorMessage = null
        )

        notificationHelper.showNotification(
            "EMERGENCY SOS COUNTDOWN",
            "Emergency alert will dispatch in 10 seconds unless cancelled.",
            isCritical = true
        )

        timerJob = viewModelScope.launch {
            for (sec in 9 downTo 0) {
                delay(1000)
                if (_uiState.value.isCancelled || _uiState.value.isSending || _uiState.value.isSent) return@launch
                _uiState.value = _uiState.value.copy(
                    countdownSeconds = sec,
                    alertStatusMessage = if (sec > 0) {
                        "Dispatching emergency alert in $sec seconds..."
                    } else {
                        "Transmitting emergency alert..."
                    }
                )
            }
            if (!_uiState.value.isCancelled && !_uiState.value.isSent) {
                dispatchEmergencyReport()
            }
        }
    }

    fun sendImmediateEmergencyAlert() {
        if (_uiState.value.isSending || _uiState.value.isSent) return
        timerJob?.cancel()
        if (!_uiState.value.isCrashDetected) {
            _uiState.value = _uiState.value.copy(
                isCrashDetected = true,
                isCancelled = false
            )
        }
        viewModelScope.launch {
            dispatchEmergencyReport()
        }
    }

    private suspend fun dispatchEmergencyReport() {
        if (_uiState.value.isSending || _uiState.value.isSent) return
        _uiState.value = _uiState.value.copy(
            isSending = true,
            errorMessage = null,
            alertStatusMessage = "Transmitting SOS to backend & hospitals..."
        )

        val token = tokenManager.getAuthToken() ?: ""
        if (token.isBlank()) {
            _uiState.value = _uiState.value.copy(
                isSending = false,
                isSent = false,
                errorMessage = "Authentication required. Please log in again.",
                alertStatusMessage = "Failed to send alert: not authenticated"
            )
            return
        }

        val (liveLat, liveLon) = LiveSyncHub.userLocation.value
        val activeVehicleRes = vehicleRepo.getVehicles(token)
        val firstVehicle = activeVehicleRes.getOrNull()?.firstOrNull()
        val activeVehicleId = firstVehicle?.id ?: 2L
        val vehicleName = firstVehicle?.name ?: _uiState.value.vehicleName
        val vehicleNum = firstVehicle?.vehicleNumber ?: "Registered Vehicle"

        val reportRequest = AccidentCreateRequest(
            vehicleId = activeVehicleId,
            latitude = liveLat,
            longitude = liveLon,
            impactG = _uiState.value.impactG
        )

        val reportResult = accidentRepo.reportAccident(token, reportRequest)
        reportResult.onSuccess { accident ->
            android.util.Log.d("CrashViewModel", "Accident reported successfully. ID: ${accident.id}")
            LiveSyncHub.reportUserEmergency(
                emergencyId = "ACC-LIVE-${accident.id}",
                backendAccidentId = accident.id,
                victimName = tokenManager.getUserName().ifBlank { "Driver" },
                victimPhone = tokenManager.getUserPhone().ifBlank { "N/A" },
                vehicleName = vehicleName,
                vehicleNumber = vehicleNum,
                latitude = accident.latitude,
                longitude = accident.longitude,
                impactG = accident.impactG
            )
            _uiState.value = _uiState.value.copy(
                isSending = false,
                isSent = true,
                errorMessage = null,
                vehicleName = vehicleName,
                alertStatusMessage = "Emergency confirmed by backend & synced with hospitals.",
                reportedAccidentId = accident.id,
                activeCallSessionId = accident.callSessionId,
                livekitToken = accident.livekitToken,
                livekitUrl = accident.livekitUrl
            )

            if (accident.callSessionId != null && accident.livekitToken != null && accident.livekitUrl != null) {
                CallService.startService(
                    getApplication<Application>().applicationContext,
                    sessionId = accident.callSessionId,
                    token = accident.livekitToken,
                    url = accident.livekitUrl,
                    victimName = "Emergency Call (You)"
                )
            } else {
                startCallPolling(token)
            }
        }.onFailure { err ->
            android.util.Log.e("CrashViewModel", "Failed to report accident", err)
            _uiState.value = _uiState.value.copy(
                isSending = false,
                isSent = false,
                errorMessage = err.message ?: "Unable to reach emergency server. Please retry.",
                alertStatusMessage = "Dispatch failed: ${err.message ?: "Network error"}"
            )
        }
    }

    fun cancelEmergencyAlert() {
        timerJob?.cancel()
        val token = tokenManager.getAuthToken() ?: ""
        val accidentId = _uiState.value.reportedAccidentId

        viewModelScope.launch {
            if (accidentId != null && token.isNotBlank()) {
                accidentRepo.cancelAlert(token, accidentId)
                LiveSyncHub.cancelUserEmergency(backendAccidentId = accidentId)
            } else {
                LiveSyncHub.cancelUserEmergency(emergencyId = LiveSyncHub.latestActiveForUser()?.emergencyId)
            }

            _uiState.value = _uiState.value.copy(
                isCancelled = true,
                isCrashDetected = false,
                isSending = false,
                errorMessage = null,
                alertStatusMessage = "Emergency alert cancelled."
            )
            notificationHelper.showNotification("Alert Cancelled", "Emergency SOS was cancelled by the user.")
        }
    }

    private fun startCallPolling(token: String) {
        viewModelScope.launch {
            val activeSession = callRepo.discoverActiveSession(
                authHeader = "Bearer $token",
                maxRetries = 10,
                initialDelay = 2000
            )

            if (activeSession != null && !_uiState.value.isCancelled) {
                _uiState.value = _uiState.value.copy(
                    activeCallSessionId = activeSession.id,
                    alertStatusMessage = "Emergency session active. Connecting..."
                )
                CallService.startService(
                    getApplication<Application>().applicationContext,
                    sessionId = activeSession.id,
                    token = "",
                    url = "",
                    victimName = "Emergency Call (You)"
                )
            }
        }
    }

    fun resetToNormal() {
        timerJob?.cancel()
        _uiState.value = CrashAlertState()
    }
}
