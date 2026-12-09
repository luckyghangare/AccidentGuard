package com.accidentguard.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.accidentguard.data.local.TokenManager
import com.accidentguard.data.repository.GpsRepository
import com.accidentguard.data.repository.SensorRepository
import com.accidentguard.data.repository.VehicleRepository
import com.accidentguard.data.sync.LiveSyncHub
import com.accidentguard.ui.notification.NotificationHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class VehicleMonitoringState(
    val obstacleDistanceCm: Float = 0.0f,
    val obstacleStatus: String = "STANDBY", // SAFE, WARNING, DANGER, CRITICAL, STANDBY
    val vehicleSpeedKmh: Float = 0.0f,
    val accelerationG: Float = 0.0f,
    val gyroscopeRadS: Float = 0.0f,
    val mpuStatus: String = "Waiting",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val gpsStatus: String = "Not connected",
    val esp32Status: String = "Not connected",
    val vehicleName: String = "No vehicle linked",
    val vehicleNumber: String = "",
    val batteryPercent: Int = 0,
    val hasVehicle: Boolean = false,
    val hasTelemetry: Boolean = false,
    val lastUpdatedText: String = "Waiting",
    val isLoading: Boolean = false
)

class VehicleViewModel(application: Application) : AndroidViewModel(application) {
    private val tokenManager = TokenManager(application)
    private val vehicleRepo = VehicleRepository()
    private val sensorRepo = SensorRepository()
    private val gpsRepo = GpsRepository()
    private val notificationHelper = NotificationHelper(application)

    private val _uiState = MutableStateFlow(VehicleMonitoringState())
    val uiState: StateFlow<VehicleMonitoringState> = _uiState

    init {
        startRealtimeMonitoring()
    }

    fun refreshOnce() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            fetchSingleReading()
            _uiState.value = _uiState.value.copy(isLoading = false)
        }
    }

    private suspend fun fetchSingleReading() {
        val token = tokenManager.getAuthToken() ?: return
        val vehicleRes = vehicleRepo.getVehicles(token)
        val vehicle = vehicleRes.getOrNull()?.firstOrNull()
        val nowFormatted = SimpleDateFormat("hh:mm:ss a", Locale.getDefault()).format(Date())

        if (vehicle != null) {
            val gpsReading = gpsRepo.getLatestLocation(token, vehicle.id).getOrNull()
            val (hubLat, hubLon) = LiveSyncHub.userLocation.value
            val resolvedLat = gpsReading?.latitude ?: hubLat
            val resolvedLon = gpsReading?.longitude ?: hubLon

            val result = sensorRepo.getLatestSensorReading(token, vehicle.id)
            result.onSuccess { reading ->
                val dist = reading.obstacleDistance
                val statusText = when {
                    dist < 10 -> {
                        if (_uiState.value.obstacleStatus != "CRITICAL") {
                            notificationHelper.showNotification(
                                "CRITICAL WARNING",
                                "Obstacle detected very close (${dist.toInt()}cm)! Brake now.",
                                isCritical = true
                            )
                        }
                        "CRITICAL"
                    }
                    dist <= 20 -> "DANGER"
                    dist <= 50 -> "WARNING"
                    else -> "SAFE"
                }

                if (reading.accelerationG > 4.0f && _uiState.value.mpuStatus != "High Impact") {
                    notificationHelper.showNotification(
                        "High Impact Detected",
                        "Sudden deceleration of ${reading.accelerationG}G detected.",
                        isCritical = true
                    )
                }

                _uiState.value = _uiState.value.copy(
                    obstacleDistanceCm = dist,
                    obstacleStatus = statusText,
                    vehicleSpeedKmh = gpsReading?.speed ?: _uiState.value.vehicleSpeedKmh,
                    accelerationG = reading.accelerationG,
                    gyroscopeRadS = reading.gyroscopeRadS,
                    mpuStatus = if (reading.accelerationG > 3.5f) "High Impact" else "Normal",
                    latitude = resolvedLat,
                    longitude = resolvedLon,
                    gpsStatus = if (gpsReading != null) "Connected" else "Standby",
                    esp32Status = "Connected",
                    vehicleName = vehicle.name,
                    vehicleNumber = vehicle.vehicleNumber,
                    batteryPercent = vehicle.batteryLevel,
                    hasVehicle = true,
                    hasTelemetry = true,
                    lastUpdatedText = nowFormatted
                )
            }.onFailure {
                _uiState.value = _uiState.value.copy(
                    vehicleName = vehicle.name,
                    vehicleNumber = vehicle.vehicleNumber,
                    batteryPercent = vehicle.batteryLevel,
                    latitude = resolvedLat,
                    longitude = resolvedLon,
                    vehicleSpeedKmh = gpsReading?.speed ?: 0f,
                    gpsStatus = if (gpsReading != null) "Connected" else "Waiting GPS",
                    esp32Status = "Waiting for ESP32",
                    mpuStatus = "Waiting",
                    obstacleStatus = "STANDBY",
                    hasVehicle = true,
                    hasTelemetry = false,
                    lastUpdatedText = nowFormatted
                )
            }
        } else {
            _uiState.value = _uiState.value.copy(
                vehicleName = "No vehicle added",
                vehicleNumber = "",
                hasVehicle = false,
                hasTelemetry = false,
                obstacleStatus = "STANDBY",
                mpuStatus = "Offline",
                gpsStatus = "No vehicle added",
                esp32Status = "No vehicle added",
                lastUpdatedText = "No vehicle"
            )
        }
    }

    fun startRealtimeMonitoring() {
        viewModelScope.launch {
            while (true) {
                val token = tokenManager.getAuthToken() ?: break
                if (token.isNotBlank()) {
                    fetchSingleReading()
                }
                delay(2000)
            }
        }
    }
}
