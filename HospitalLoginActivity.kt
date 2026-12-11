package com.example.blooddonationapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class HospitalLoginActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_hospital_login)

        auth = FirebaseAuth.getInstance()

        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val tvSignUp = findViewById<TextView>(R.id.tvSignUp)

        btnLogin.setOnClickListener {

            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please enter all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        val userId = auth.currentUser?.uid
                        if (userId != null) {
                            val hospitalRef = FirebaseDatabase.getInstance().reference.child("Users").child(userId)
                            hospitalRef.get().addOnSuccessListener { snapshot ->
                                val status = snapshot.child("status").getValue(String::class.java)
                                when (status) {
                                    "approved" -> {
                                        Toast.makeText(this, "Login Successful", Toast.LENGTH_SHORT).show()
                                        startActivity(Intent(this, HospitalDashboardActivity::class.java))
                                        finish()
                                    }
                                    "pending" -> {
                                        // Go to PendingApprovalActivity with pending flag
                                        val intent = Intent(this, PendingApprovalActivity::class.java)
                                        intent.putExtra(
                                            "statusMessage",
                                            "Your hospital account is not approved yet.\nPlease wait for admin approval."
                                        )
                                        intent.putExtra("statusType", "pending")
                                        startActivity(intent)
                                        finish()
                                    }
                                    "denied" -> {
                                        // Go to PendingApprovalActivity with denied flag
                                        val msg = snapshot.child("statusMessage").getValue(String::class.java)
                                        val intent = Intent(this, PendingApprovalActivity::class.java)
                                        intent.putExtra(
                                            "statusMessage",
                                            "Your account has been denied.\nReason: $msg"
                                        )
                                        intent.putExtra("statusType", "denied")
                                        startActivity(intent)
                                        finish()
                                    }
                                    else -> Toast.makeText(this, "Unknown status", Toast.LENGTH_LONG).show()
                                }
                            }
                        }
                    } else {
                        Toast.makeText(
                            this,
                            "Login Failed: ${task.exception?.message}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
        }

        tvSignUp.setOnClickListener {
            startActivity(Intent(this, HospitalSignUpActivity::class.java))
            finish()
        }
    }
}
