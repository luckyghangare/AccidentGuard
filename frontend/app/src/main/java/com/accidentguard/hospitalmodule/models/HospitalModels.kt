package com.accidentguard.hospitalmodule.models

enum class EmergencySeverity(val label: String) {
    HIGH("High"),
    MEDIUM("Medium"),
    LOW("Low")
}

enum class EmergencyStatus(val label: String) {
    PENDING("Pending"),
    ACCEPTED("Accepted"),
    DISPATCHED("Dispatched"),
    REJECTED("Rejected"),
    COMPLETED("Completed")
}

data class EmergencyAlert(
    val id: String,
    val dateTime: String,
    val location: String,
    val landmark: String,
    val description: String,
    val victimsCount: Int,
    val vehiclesCount: Int,
    val severity: EmergencySeverity,
    val status: EmergencyStatus,
    val timeAgo: String,
    val latitude: Double,
    val longitude: Double,
    val distanceKm: Double,
    val etaMinutes: Int,
    val rejectionReason: String? = null,
    val rejectionRemarks: String? = null,
    val assignedAmbulanceId: String? = null,
    val backendAlertId: Long? = null,
    val victimName: String? = null,
    val victimPhone: String? = null,
    val vehicleInfo: String? = null
)

enum class AmbulanceStatus(val label: String) {
    AVAILABLE("Available"),
    DISPATCHED("Dispatched"),
    MAINTENANCE("Maintenance")
}

data class Ambulance(
    val id: String,
    val registrationNumber: String,
    val vehicleType: String,
    val driverName: String,
    val driverPhone: String,
    val status: AmbulanceStatus
)

enum class DispatchStep(val label: String, val order: Int) {
    ACCEPTED("Accepted", 0),
    DISPATCHED("Dispatched", 1),
    ON_THE_WAY("On the way", 2),
    ARRIVED_AT_SCENE("Arrived at scene", 3),
    ARRIVED_AT_HOSPITAL("Arrived at hospital", 4),
    COMPLETED("Completed", 5)
}

data class DispatchRecord(
    val emergencyId: String,
    val ambulanceId: String,
    val ambulanceReg: String,
    val driverName: String,
    val driverPhone: String,
    val currentStep: DispatchStep,
    val stepTimestamps: Map<DispatchStep, String>,
    val etaMinutes: Int,
    val distanceKm: Double
)

enum class NotificationType {
    NEW_EMERGENCY,
    AMBULANCE_DISPATCHED,
    PATIENT_ADMITTED,
    EMERGENCY_ACCEPTED
}

data class HospitalNotification(
    val id: String,
    val type: NotificationType,
    val title: String,
    val subtitle: String,
    val timestamp: String,
    val isRead: Boolean,
    val targetEmergencyId: String? = null,
    val targetAdmissionId: String? = null
)

enum class AdmissionType(val label: String) {
    EMERGENCY("Emergency"),
    TRAUMA_ICU("Trauma ICU"),
    SURGICAL("Surgical"),
    OBSERVATION("Observation")
}

enum class AdmissionStatus(val label: String) {
    ADMITTED("Admitted"),
    DISCHARGED("Discharged")
}

data class PatientAdmission(
    val id: String,
    val emergencyId: String,
    val patientName: String,
    val age: Int,
    val gender: String,
    val injuryInfo: String,
    val admissionDateTime: String,
    val admissionType: AdmissionType,
    val admissionStatus: AdmissionStatus,
    val notes: String
)

data class HospitalProfile(
    val name: String,
    val isActive: Boolean,
    val email: String,
    val phone: String,
    val address: String,
    val city: String,
    val state: String,
    val latitude: String,
    val longitude: String
)
