package com.example.blooddonationapp

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.firebase.auth.FirebaseAuth

class HospitalDashboardActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_hospital_dashboard)

        // Donation Requests (Donor requests)
        findViewById<MaterialButton>(R.id.btnDonationRequests).setOnClickListener {
            startActivity(Intent(this, DonationRequestsActivity::class.java))
        }

        // Blood Requests from Patients (Notifications)
        findViewById<MaterialButton>(R.id.btnNotifications).setOnClickListener {
            startActivity(Intent(this, HospitalNotificationsActivity::class.java))
        }

        // Donation History
        findViewById<MaterialButton>(R.id.btnDonationHistory).setOnClickListener {
            startActivity(Intent(this, DonationHistoryActivity::class.java))
        }

        // Blood Inventory
        findViewById<MaterialButton>(R.id.btnBloodInventory).setOnClickListener {
            // Handle blood inventory
            startActivity(Intent(this, BloodStockActivity::class.java))
        }

        // Profile
        findViewById<MaterialButton>(R.id.btnProfile).setOnClickListener {
            // Handle profile
            startActivity(Intent(this, HospitalProfileActivity::class.java))
        }

        // Logout
        findViewById<MaterialButton>(R.id.btnLogout).setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }
}