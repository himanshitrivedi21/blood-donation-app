package com.example.blooddonationapp

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import com.google.android.material.button.MaterialButton
import com.google.firebase.auth.FirebaseAuth

class AdminDashboardActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_dashboard)

        auth = FirebaseAuth.getInstance()

        findViewById<MaterialButton>(R.id.btnManageHospitals).setOnClickListener {
            startActivity(Intent(this, ManageHospitalsActivity::class.java))
        }

        findViewById<MaterialButton>(R.id.btnViewDonors).setOnClickListener {
            startActivity(Intent(this, ViewDonorsActivity::class.java))
        }

        findViewById<MaterialButton>(R.id.btnViewPatients).setOnClickListener {
            startActivity(Intent(this, ViewPatientsActivity::class.java))
        }

        findViewById<MaterialButton>(R.id.btnViewDonationReports).setOnClickListener {
            // TODO: Navigate to View Donation Requests Activity
            startActivity(Intent(this, AdminMedicalReportsActivity::class.java))
        }

        findViewById<MaterialButton>(R.id.btnLogout).setOnClickListener {
            auth.signOut()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }

    }
}
