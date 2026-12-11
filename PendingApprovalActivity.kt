package com.example.blooddonationapp

import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class PendingApprovalActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pending_approval)

        auth = FirebaseAuth.getInstance()

        val ivStatus = findViewById<ImageView>(R.id.ivPending)
        val tvMessage = findViewById<TextView>(R.id.tvMessage)
        val btnLogout = findViewById<Button>(R.id.btnLogout)

        // Get data from intent
        val statusMessage = intent.getStringExtra("statusMessage")
        val statusType = intent.getStringExtra("statusType")

        // Set dynamic message
        tvMessage.text = statusMessage

        // Set static icon based on status
        if (statusType == "pending") {
            ivStatus.setImageResource(R.drawable.ic_hourglass) // your hourglass image
        } else if (statusType == "denied") {
            ivStatus.setImageResource(R.drawable.ic_denied) // your red cross image
        }

        // Logout button
        btnLogout.setOnClickListener {
            auth.signOut()
            finish() // go back to login
        }
    }
}
