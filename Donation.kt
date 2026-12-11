package com.example.blooddonationapp

data class Donation(
    var id: String? = null,
    val donorName: String? = null,
    val date: String? = null,
    val bloodType: String? = null,
    val status: String? = null,
    val timestamp: Long? = null
)
