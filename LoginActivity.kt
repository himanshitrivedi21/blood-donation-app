package com.example.blooddonationapp

import android.content.Intent
import android.os.Bundle
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity

class LoginActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login) // make sure this is the correct layout

        findViewById<LinearLayout>(R.id.btnDonor).setOnClickListener {
            startActivity(Intent(this, DonorLoginActivity::class.java))
        }

        findViewById<LinearLayout>(R.id.btnPatient).setOnClickListener {
            startActivity(Intent(this, PatientLoginActivity::class.java))
        }

        findViewById<LinearLayout>(R.id.btnHospital).setOnClickListener {
            startActivity(Intent(this, HospitalLoginActivity::class.java))
        }

        findViewById<LinearLayout>(R.id.btnAdmin).setOnClickListener {
            startActivity(Intent(this, AdminLoginActivity::class.java))
        }
    }
}

