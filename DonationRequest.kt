package com.example.blooddonationapp
// DonationRequest.kt


data class DonationRequest(
    var id: String? = "",
    var donorId: String = "",
    var name: String = "",
    var bloodGroup: String = "",
    var age: String = "",
    var contact: String = "",
    var address: String = "",
    var status: String = "Pending",
    var timestamp: Long = 0,
    var hospitalId: String = "",
    var hospitalName: String = "",
    var reason: String = "",
    var reportStatus: String = "None",
    var donationStatus: String = "None",
    var reportData: Map<String, Any>? = null
)

data class HospitalReportData(
    val donationRequestId: String = "",
    val bloodPressure: String = "",
    val hemoglobin: String = "",
    val pulseRate: String = "",
    val weight: String = "",
    val temperature: String = "",
    val bloodVolumeCollected: String = "",
    val notes: String = "",
    val reason: String = "",
    val patientName: String = "",
    val patientAge: String = "",
    val patientBloodGroup: String = "",
    val patientContact: String = "",
    val patientAddress: String = "",
    val hospitalName: String = "",
    val hospitalId: String = ""
)


data class MedicalReport(
    val requestId: String = "",
    val donorId: String = "",
    val hospitalId: String = "",
    val hospitalName: String = "",
    val patientName: String = "",
    val patientAge: String = "",
    val patientBloodGroup: String = "",
    val patientContact: String = "",
    val patientAddress: String = "",
    val bloodPressure: String = "",
    val hemoglobin: String = "",
    val pulseRate: String = "",
    val weight: String = "",
    val temperature: String = "",
    val bloodVolumeCollected: String = "",
    val notes: String = "",
    val reason: String = "",
    val reportDate: Long = 0,
    val pdfBase64: String = "",
    val pdfGenerated: Boolean = false
)

data class HospitalReport(
    val patientName: String? = null,
    val patientBloodGroup: String? = null,
    val bloodVolumeCollected: String? = null
)

data class DonationHistory(
    val requestId: String = "",
    val donorId: String = "",
    val donorName: String = "",
    val bloodGroup: String = "",
    val age: String = "",
    val contact: String = "",
    val address: String = "",
    val reason: String = "",
    val hospitalName: String = "",
    val requestTimestamp: Long = 0,
    val donatedTimestamp: Long = 0,
    val bloodPressure: String = "",
    val hemoglobin: String = "",
    val pulseRate: String = "",
    val weight: String = "",
    val temperature: String = "",
    val bloodVolume: String = "",
    val notes: String = ""
)

data class BloodStock(
    val bloodGroup: String = "",
    val totalUnits: Int = 0,
    val totalMl: Int = 0,
    val lastUpdated: Long = 0
)