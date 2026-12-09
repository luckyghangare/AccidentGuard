package com.accidentguard.hospitalmodule.models

enum class EmergencySeverity(val label: String, val priorityWeight: Int) {
    CRITICAL("Critical", 4),
    HIGH("High", 3),
    MEDIUM("Medium", 2),
    LOW("Low", 1)
}

enum class EmergencyStatus(val label: String) {
    PENDING("Pending"),
    ACCEPTED("Accepted"),
    DISPATCHED("Dispatched"),
    ADMITTED("Admitted"),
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
    val impactG: Double = 0.0,
    val mapsUrl: String? = null,
    val rejectionReason: String? = null,
    val rejectionRemarks: String? = null,
    val assignedAmbulanceId: String? = null,
    val assignedAmbulanceNumber: String? = null,
    val assignedDriverName: String? = null,
    val assignedDriverPhone: String? = null,
    val notes: String? = null,
    val createdAt: String? = null,
    val dispatchedAt: String? = null,
    val admittedAt: String? = null,
    val backendAlertId: Long? = null,
    val backendAccidentId: Long? = null,
    val victimName: String? = null,
    val victimPhone: String? = null,
    val victimEmail: String? = null,
    val vehicleName: String? = null,
    val vehicleNumber: String? = null
) {
    val hasValidCoordinates: Boolean
        get() = latitude != 0.0 || longitude != 0.0
}

enum class AmbulanceStatus(val label: String) {
    AVAILABLE("Available"),
    DISPATCHED("Dispatched"),
    ON_THE_WAY("On The Way"),
    BUSY("Busy"),
    OFFLINE("Offline")
}

data class Ambulance(
    val id: String,
    val registrationNumber: String,
    val vehicleType: String,
    val driverName: String,
    val driverPhone: String,
    val status: AmbulanceStatus,
    val assignedEmergencyId: String? = null,
    val currentLocation: String? = null
)

enum class DispatchStep(val label: String, val order: Int) {
    REPORTED("Emergency Reported", 0),
    NOTIFIED("Hospital Notified", 1),
    ACCEPTED("Emergency Accepted", 2),
    ASSIGNED("Ambulance Assigned", 3),
    DISPATCHED("Ambulance Dispatched", 4),
    ARRIVED("Ambulance Arrived", 5),
    ADMITTED("Patient Admitted", 6),
    COMPLETED("Emergency Completed", 7)
}

data class DispatchRecord(
    val emergencyId: String,
    val backendAlertId: Long? = null,
    val ambulanceId: String,
    val ambulanceReg: String,
    val driverName: String,
    val driverPhone: String,
    val currentStep: DispatchStep,
    val stepTimestamps: Map<DispatchStep, String>,
    val etaMinutes: Int?,
    val distanceKm: Double?,
    val accidentLat: Double,
    val accidentLon: Double,
    val lastUpdatedLabel: String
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
    val targetEmergencyId: String? = null
)

data class HospitalActivityEvent(
    val id: String,
    val title: String,
    val subtitle: String,
    val timestamp: String,
    val type: NotificationType,
    val emergencyId: String? = null
)

enum class AdmissionPriority(val label: String) {
    CRITICAL("Critical / ICU"),
    URGENT("Urgent Trauma"),
    STANDARD("Standard Observation")
}

enum class AdmissionStatus(val label: String) {
    ADMITTED("Admitted"),
    DISCHARGED("Discharged")
}

data class PatientAdmission(
    val id: String,
    val backendAlertId: Long? = null,
    val emergencyId: String,
    val patientName: String,
    val contactPhone: String,
    val contactEmail: String,
    val vehicleInfo: String,
    val injuryDescription: String,
    val medicalCondition: String,
    val admissionPriority: AdmissionPriority,
    val admissionDateTime: String,
    val admissionStatus: AdmissionStatus,
    val notes: String
)

data class HospitalProfile(
    val id: Long = 0L,
    val name: String,
    val isActive: Boolean,
    val email: String,
    val phone: String,
    val address: String,
    val city: String,
    val latitude: String,
    val longitude: String,
    val totalAmbulances: Int = 5,
    val availableAmbulances: Int = 5
)
