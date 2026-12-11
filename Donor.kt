package com.example.blooddonationapp


data class Donor(
    var id: String = "",
    var fullName: String = "",
    var username: String = "",
    var email: String = "",
    var bloodGroup: String = "",
    var age: Any? = null,
    var gender: String = "",
    var address: String = "",
    var emergencyContact: String = "",
    var role: String = "",
    var status: String = "",
    var statusMessage: String = "",
    var birthday: String = "",
    var lastDonationDate: String = "",
    var medicalConditions: String = "",
    var eligibleForDonation: Boolean = false
) {
    // Get display name from whatever field exists
    fun getDisplayName(): String {
        return when {
            fullName.isNotEmpty() -> fullName
            username.isNotEmpty() -> username
            else -> "Unknown Donor"
        }
    }

    // Get age as string safely
    fun getAgeString(): String {
        return when (age) {
            is Long -> (age as Long).toString()
            is Int -> (age as Int).toString()
            is Double -> (age as Double).toInt().toString()
            is String -> age as String
            else -> "N/A"
        }
    }
}