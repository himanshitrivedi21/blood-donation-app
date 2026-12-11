package com.example.blooddonationapp

data class Patient(
    val id: String = "",
    val fullName: String = "",
    val email: String = "",
    val phone: String = "",
    val bloodGroup: String = "",
    val weight: String = "",
    val gender: String = "",
    val address: String = "",
    val role: String = "patient"
)