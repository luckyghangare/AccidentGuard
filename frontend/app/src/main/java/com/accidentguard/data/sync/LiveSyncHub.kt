package com.accidentguard.data.sync

import com.accidentguard.data.model.Accident
import com.accidentguard.data.model.EmergencyAlert
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

data class SyncedEmergency(
    val emergencyId: String,
    val backendAlertId: Long? = null,
    val backendAccidentId: Long? = null,
    val victimName: String = "Driver",
    val victimPhone: String = "N/A",
    val vehicleName: String = "Vehicle",
    val vehicleNumber: String = "N/A",
    val latitude: Double = 23.2120,
    val longitude: Double = 77.4345,
    val impactG: Float = 5.2f,
    val locationText: String = "Live GPS Location",
    val dateTime: String = "",
    val hospitalStatus: String = "PENDING",
    val hospitalName: String = "City Care Hospital",
    val hospitalLat: Double = 23.2599,
    val hospitalLon: Double = 77.4126,
    val ambulanceNumber: String? = null,
    val driverName: String? = null,
    val driverPhone: String? = null,
    val etaMinutes: Int? = null,
    val distanceKm: Double = 4.5,
    val rejectionReason: String? = null,
    val rejectionRemarks: String? = null,
    val admissionNotes: String? = null,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

object LiveSyncHub {

    private val _userLocation = MutableStateFlow(23.2332 to 77.4343)
    val userLocation: StateFlow<Pair<Double, Double>> = _userLocation.asStateFlow()

    private val _syncedEmergencies = MutableStateFlow<List<SyncedEmergency>>(emptyList())
    val syncedEmergencies: StateFlow<List<SyncedEmergency>> = _syncedEmergencies.asStateFlow()

    private val _lastSyncTimestamp = MutableStateFlow<Long>(0L)
    val lastSyncTimestamp: StateFlow<Long> = _lastSyncTimestamp.asStateFlow()

    fun updateUserLocation(latitude: Double, longitude: Double) {
        if (latitude != 0.0 && longitude != 0.0) {
            _userLocation.value = latitude to longitude
        }
    }

    fun reportUserEmergency(
        emergencyId: String,
        backendAccidentId: Long? = null,
        victimName: String,
        victimPhone: String,
        vehicleName: String,
        vehicleNumber: String,
        latitude: Double,
        longitude: Double,
        impactG: Float,
        status: String = "PENDING"
    ) {
        val nowStr = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date())
        val locText = String.format(Locale.US, "GPS %.4f, %.4f", latitude, longitude)

        _syncedEmergencies.update { current ->
            val existingIdx = current.indexOfFirst {
                it.emergencyId == emergencyId ||
                    (backendAccidentId != null && it.backendAccidentId == backendAccidentId)
            }
            val entry = SyncedEmergency(
                emergencyId = emergencyId,
                backendAccidentId = backendAccidentId,
                victimName = victimName.ifBlank { "Driver" },
                victimPhone = victimPhone.ifBlank { "N/A" },
                vehicleName = vehicleName.ifBlank { "Vehicle" },
                vehicleNumber = vehicleNumber.ifBlank { "N/A" },
                latitude = latitude,
                longitude = longitude,
                impactG = impactG,
                locationText = locText,
                dateTime = nowStr,
                hospitalStatus = status,
                distanceKm = calculateDistanceKm(latitude, longitude, 23.2599, 77.4126),
                etaMinutes = estimateEtaMinutes(calculateDistanceKm(latitude, longitude, 23.2599, 77.4126))
            )
            if (existingIdx >= 0) {
                current.toMutableList().apply { this[existingIdx] = entry }
            } else {
                listOf(entry) + current
            }
        }
        _lastSyncTimestamp.value = System.currentTimeMillis()
    }

    fun cancelUserEmergency(emergencyId: String? = null, backendAccidentId: Long? = null) {
        _syncedEmergencies.update { list ->
            list.map { item ->
                val matches = (emergencyId != null && item.emergencyId == emergencyId) ||
                    (backendAccidentId != null && item.backendAccidentId == backendAccidentId)
                if (matches) {
                    item.copy(
                        hospitalStatus = "CANCELLED",
                        updatedAtMillis = System.currentTimeMillis()
                    )
                } else {
                    item
                }
            }
        }
        _lastSyncTimestamp.value = System.currentTimeMillis()
    }

    fun upsertFromHospitalAction(
        emergencyId: String,
        status: String,
        hospitalName: String,
        hospitalLat: Double,
        hospitalLon: Double,
        ambulanceNumber: String? = null,
        driverName: String? = null,
        driverPhone: String? = null,
        etaMinutes: Int? = null,
        rejectionReason: String? = null,
        rejectionRemarks: String? = null,
        admissionNotes: String? = null,
        latitude: Double? = null,
        longitude: Double? = null
    ) {
        _syncedEmergencies.update { current ->
            val idx = current.indexOfFirst { it.emergencyId == emergencyId }
            val existing = if (idx >= 0) current[idx] else SyncedEmergency(
                emergencyId = emergencyId,
                latitude = latitude ?: _userLocation.value.first,
                longitude = longitude ?: _userLocation.value.second,
                dateTime = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date())
            )
            val dist = calculateDistanceKm(
                existing.latitude,
                existing.longitude,
                hospitalLat,
                hospitalLon
            )
            val updated = existing.copy(
                hospitalStatus = status,
                hospitalName = hospitalName,
                hospitalLat = hospitalLat,
                hospitalLon = hospitalLon,
                ambulanceNumber = ambulanceNumber ?: existing.ambulanceNumber,
                driverName = driverName ?: existing.driverName,
                driverPhone = driverPhone ?: existing.driverPhone,
                etaMinutes = etaMinutes ?: existing.etaMinutes ?: estimateEtaMinutes(dist),
                distanceKm = dist,
                rejectionReason = rejectionReason ?: existing.rejectionReason,
                rejectionRemarks = rejectionRemarks ?: existing.rejectionRemarks,
                admissionNotes = admissionNotes ?: existing.admissionNotes,
                updatedAtMillis = System.currentTimeMillis()
            )
            if (idx >= 0) {
                current.toMutableList().apply { this[idx] = updated }
            } else {
                listOf(updated) + current
            }
        }
        _lastSyncTimestamp.value = System.currentTimeMillis()
    }

    fun syncFromBackendHospitalAlerts(
        alerts: List<EmergencyAlert>,
        hospitalName: String,
        hospitalLat: Double,
        hospitalLon: Double
    ) {
        if (alerts.isEmpty()) return
        _syncedEmergencies.update { current ->
            val map = current.associateBy { it.emergencyId }.toMutableMap()
            alerts.forEach { alert ->
                val id = "ACC-LIVE-${alert.accidentId}"
                val dist = calculateDistanceKm(alert.latitude, alert.longitude, hospitalLat, hospitalLon)
                val existing = map[id]
                map[id] = SyncedEmergency(
                    emergencyId = id,
                    backendAlertId = alert.id,
                    backendAccidentId = alert.accidentId,
                    victimName = alert.victim.userName,
                    victimPhone = alert.victim.userPhone,
                    vehicleName = alert.victim.vehicleName,
                    vehicleNumber = alert.victim.vehicleNumber,
                    latitude = alert.latitude,
                    longitude = alert.longitude,
                    impactG = alert.impactG.toFloat(),
                    locationText = String.format(Locale.US, "GPS %.4f, %.4f", alert.latitude, alert.longitude),
                    dateTime = "${alert.dateStr}, ${alert.timeStr}",
                    hospitalStatus = alert.status.uppercase(),
                    hospitalName = hospitalName,
                    hospitalLat = hospitalLat,
                    hospitalLon = hospitalLon,
                    ambulanceNumber = alert.ambulanceNumber ?: existing?.ambulanceNumber,
                    driverName = alert.driverName ?: existing?.driverName,
                    driverPhone = alert.driverPhone ?: existing?.driverPhone,
                    etaMinutes = alert.etaMinutes ?: existing?.etaMinutes ?: estimateEtaMinutes(dist),
                    distanceKm = dist,
                    admissionNotes = alert.notes ?: existing?.admissionNotes,
                    updatedAtMillis = System.currentTimeMillis()
                )
            }
            map.values.sortedByDescending { it.updatedAtMillis }
        }
        _lastSyncTimestamp.value = System.currentTimeMillis()
    }

    fun syncFromBackendUserAccidents(accidents: List<Accident>) {
        val activeBackendAccidents = accidents.filter { it.source == "backend" }
        if (activeBackendAccidents.isEmpty()) return

        _syncedEmergencies.update { current ->
            val map = current.associateBy { it.emergencyId }.toMutableMap()
            activeBackendAccidents.forEach { acc ->
                val id = "ACC-LIVE-${acc.id}"
                val existing = map[id]
                val mappedStatus = when {
                    acc.status.contains("admitted", ignoreCase = true) -> "ADMITTED"
                    acc.status.contains("dispatched", ignoreCase = true) -> "DISPATCHED"
                    acc.status.contains("cancelled", ignoreCase = true) -> "CANCELLED"
                    else -> existing?.hospitalStatus ?: "PENDING"
                }
                val parsedAmb = if (acc.status.contains("(") && acc.status.contains(")")) {
                    acc.status.substringAfter("(").substringBefore(")").trim()
                } else {
                    existing?.ambulanceNumber
                }
                map[id] = (existing ?: SyncedEmergency(
                    emergencyId = id,
                    backendAccidentId = acc.id,
                    latitude = acc.latitude,
                    longitude = acc.longitude,
                    impactG = acc.impactG,
                    locationText = String.format(Locale.US, "GPS %.4f, %.4f", acc.latitude, acc.longitude),
                    dateTime = "${acc.dateStr}, ${acc.timeStr}"
                )).copy(
                    hospitalStatus = mappedStatus,
                    ambulanceNumber = parsedAmb,
                    updatedAtMillis = System.currentTimeMillis()
                )
            }
            map.values.sortedByDescending { it.updatedAtMillis }
        }
        _lastSyncTimestamp.value = System.currentTimeMillis()
    }

    fun latestActiveForUser(): SyncedEmergency? {
        return _syncedEmergencies.value.firstOrNull { it.hospitalStatus != "CANCELLED" }
            ?: _syncedEmergencies.value.firstOrNull()
    }

    fun calculateDistanceKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val earthRadiusKm = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return ((earthRadiusKm * c) * 10.0).roundToInt() / 10.0
    }

    fun estimateEtaMinutes(distanceKm: Double): Int {
        // Avg emergency response speed ~32 km/h in city traffic
        return (distanceKm / 32.0 * 60.0).roundToInt().coerceIn(3, 60)
    }
}
