package com.example.blooddonationapp

data class Hospital(
    val id: String = "",
    val hospitalName: String = "",
    val email: String = "",
    val address: String = "",
    val licenseNumber: String = "",
    val status: String = "pending",
    val statusMessage: String = ""
)
