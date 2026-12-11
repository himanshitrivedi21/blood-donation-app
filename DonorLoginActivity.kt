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

class DonorLoginActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_donor_login)

        auth = FirebaseAuth.getInstance()

        val etInput = findViewById<EditText>(R.id.etEmail)   // Email or Username
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val tvSignUp = findViewById<TextView>(R.id.tvSignUp)

        btnLogin.setOnClickListener {

            val input = etInput.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (input.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please enter all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (input.contains("@")) {
                // Login with Email
                loginWithEmail(input, password)
            } else {
                // Login with Username
                loginWithUsername(input, password)
            }
        }

        tvSignUp.setOnClickListener {
            startActivity(Intent(this, DonorSignUpActivity::class.java))
        }
    }

    // ---------------------------
    // 🔹 EMAIL LOGIN
    // ---------------------------
    private fun loginWithEmail(email: String, password: String) {

        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->

                if (task.isSuccessful) {

                    Toast.makeText(this, "Login Successful", Toast.LENGTH_SHORT).show()
                    startActivity(Intent(this, DonorDashboardActivity::class.java))
                    finish()

                } else {

                    Toast.makeText(
                        this,
                        "Login Failed: ${task.exception?.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
    }

    // ---------------------------
    // 🔹 USERNAME LOGIN
    // ---------------------------
    private fun loginWithUsername(username: String, password: String) {

        val database = FirebaseDatabase.getInstance().reference

        database.child("Users")
            .get()
            .addOnSuccessListener { snapshot ->

                var userFound = false

                for (userSnapshot in snapshot.children) {

                    val dbUsername = userSnapshot.child("username").value?.toString()
                    val dbEmail = userSnapshot.child("email").value?.toString()

                    if (dbUsername != null &&
                        dbUsername.equals(username, ignoreCase = true)
                    ) {

                        userFound = true

                        if (dbEmail != null) {
                            loginWithEmail(dbEmail, password)
                        }
                        break
                    }
                }

                if (!userFound) {
                    Toast.makeText(this, "Username not found", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Database Error", Toast.LENGTH_SHORT).show()
            }
    }
}

