package com.example.blooddonationapp

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ServerValue

class PatientDashboardActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    private lateinit var etPatientName: EditText
    private lateinit var etPatientAge: EditText
    private lateinit var spinnerBloodGroup: Spinner
    private lateinit var etUnitsNeeded: EditText
    private lateinit var etHospitalName: EditText
    private lateinit var etPatientContact: EditText
    private lateinit var etPatientAddress: EditText
    private lateinit var etEmergencyReason: EditText
    private lateinit var spinnerUrgency: Spinner

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_patient_dashboard)

        auth = FirebaseAuth.getInstance()

        etPatientName = findViewById(R.id.etPatientName)
        etPatientAge = findViewById(R.id.etPatientAge)
        spinnerBloodGroup = findViewById(R.id.spinnerBloodGroup)
        etUnitsNeeded = findViewById(R.id.etUnitsNeeded)
        etHospitalName = findViewById(R.id.etHospitalName)
        etPatientContact = findViewById(R.id.etPatientContact)
        etPatientAddress = findViewById(R.id.etPatientAddress)
        etEmergencyReason = findViewById(R.id.etEmergencyReason)
        spinnerUrgency = findViewById(R.id.spinnerUrgency)

        // Blood group spinner
        val bloodGroups = arrayOf("Select Blood Group", "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-")
        spinnerBloodGroup.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, bloodGroups)

        // Urgency spinner
        val urgencyLevels = arrayOf("Select Urgency", "Normal", "Urgent", "Critical - Life Threatening")
        spinnerUrgency.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, urgencyLevels)

        // Submit
        findViewById<Button>(R.id.btnSubmitRequest).setOnClickListener {
            submitBloodRequest()
        }

        // My Requests
        findViewById<Button>(R.id.btnMyRequests).setOnClickListener {
            startActivity(Intent(this, PatientRequestsActivity::class.java))
        }

        // Profile
        findViewById<Button>(R.id.btnProfile).setOnClickListener {
            startActivity(Intent(this, PatientProfileActivity::class.java))
        }

        // Logout
        findViewById<Button>(R.id.btnLogout).setOnClickListener {
            auth.signOut()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    private fun submitBloodRequest() {
        val name = etPatientName.text.toString().trim()
        val age = etPatientAge.text.toString().trim()
        val bloodGroup = spinnerBloodGroup.selectedItem.toString()
        val units = etUnitsNeeded.text.toString().trim()
        val hospital = etHospitalName.text.toString().trim()
        val contact = etPatientContact.text.toString().trim()
        val address = etPatientAddress.text.toString().trim()
        val reason = etEmergencyReason.text.toString().trim()
        val urgency = spinnerUrgency.selectedItem.toString()

        if (name.isEmpty()) { etPatientName.error = "Required"; return }
        if (age.isEmpty()) { etPatientAge.error = "Required"; return }
        if (bloodGroup == "Select Blood Group") {
            Toast.makeText(this, "Select blood group", Toast.LENGTH_SHORT).show(); return
        }
        if (units.isEmpty()) { etUnitsNeeded.error = "Required"; return }
        if (hospital.isEmpty()) { etHospitalName.error = "Required"; return }
        if (contact.isEmpty()) { etPatientContact.error = "Required"; return }
        if (address.isEmpty()) { etPatientAddress.error = "Required"; return }
        if (reason.isEmpty()) { etEmergencyReason.error = "Required"; return }
        if (urgency == "Select Urgency") {
            Toast.makeText(this, "Select urgency", Toast.LENGTH_SHORT).show(); return
        }

        val currentUserId = auth.currentUser?.uid ?: return

        val dbRef = FirebaseDatabase.getInstance().getReference("BloodRequests")
        val requestId = dbRef.push().key ?: return

        val bloodRequest = hashMapOf<String, Any>(
            "patientId" to currentUserId,
            "patientName" to name,
            "patientAge" to age,
            "bloodGroupNeeded" to bloodGroup,
            "unitsNeeded" to units,
            "hospitalName" to hospital,
            "contactNumber" to contact,
            "address" to address,
            "emergencyReason" to reason,
            "urgencyLevel" to urgency,
            "status" to "Pending",
            "timestamp" to ServerValue.TIMESTAMP
        )

        dbRef.child(requestId).setValue(bloodRequest)
            .addOnSuccessListener {
                Toast.makeText(this, "Blood request submitted!", Toast.LENGTH_SHORT).show()
                clearForm()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Failed: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun clearForm() {
        etPatientName.text.clear()
        etPatientAge.text.clear()
        spinnerBloodGroup.setSelection(0)
        etUnitsNeeded.text.clear()
        etHospitalName.text.clear()
        etPatientContact.text.clear()
        etPatientAddress.text.clear()
        etEmergencyReason.text.clear()
        spinnerUrgency.setSelection(0)
    }
}