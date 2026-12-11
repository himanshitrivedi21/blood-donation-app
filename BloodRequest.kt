package com.example.blooddonationapp

data class BloodRequest(
    var id: String = "",
    var patientId: String = "",
    var patientName: String = "",
    var patientAge: String = "",
    var bloodGroupNeeded: String = "",
    var unitsNeeded: String = "",
    var hospitalName: String = "",
    var contactNumber: String = "",
    var address: String = "",
    var emergencyReason: String = "",
    var urgencyLevel: String = "",
    var status: String = "Pending",
    var timestamp: Long = 0L
)