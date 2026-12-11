package com.example.blooddonationapp

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class DonorSignUpActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_donor_sign_up)

        auth = FirebaseAuth.getInstance()

        val etFullName = findViewById<EditText>(R.id.etFullName)
        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPhone = findViewById<EditText>(R.id.etPhone)
        val etBloodGroup = findViewById<EditText>(R.id.etBloodGroup)
        val etDob = findViewById<EditText>(R.id.etDob)
        val etWeight = findViewById<EditText>(R.id.etWeight)
        val etGender = findViewById<EditText>(R.id.etGender)
        val etAddress = findViewById<EditText>(R.id.etAddress)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val btnSignUp = findViewById<Button>(R.id.btnSignUp)
        val tvLogin = findViewById<TextView>(R.id.tvLogin)

        btnSignUp.setOnClickListener {

            val fullName = etFullName.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val phone = etPhone.text.toString().trim()
            val bloodGroup = etBloodGroup.text.toString().trim()
            val dob = etDob.text.toString().trim()
            val weight = etWeight.text.toString().trim()
            val gender = etGender.text.toString().trim()
            val address = etAddress.text.toString().trim()
            val password = etPassword.text.toString().trim()

            // 🔹 Empty field check
            if (fullName.isEmpty() || email.isEmpty() || phone.isEmpty() || bloodGroup.isEmpty() || dob.isEmpty() || weight.isEmpty() || gender.isEmpty() || address.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // 🔹 Email validation
            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                Toast.makeText(this, "Enter valid email address", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // 🔹 Password length check
            if (password.length < 6) {
                Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // 🔥 Create account in Firebase Authentication
            auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->

                    if (task.isSuccessful) {

                        val userId = auth.currentUser?.uid

                        if (userId != null) {

                            val database = FirebaseDatabase.getInstance().reference

                            val donor = Donor(userId, fullName, email, phone, bloodGroup, dob, weight, gender, address)

                            database.child("Users").child(userId).setValue(donor)
                                .addOnSuccessListener {

                                    Toast.makeText(
                                        this,
                                        "Registration Successful",
                                        Toast.LENGTH_SHORT
                                    ).show()

                                    // 🔥 Redirect to Login
                                    startActivity(Intent(this, DonorLoginActivity::class.java))
                                    finish()
                                }
                                .addOnFailureListener {
                                    Toast.makeText(
                                        this,
                                        "Database Error: ${it.message}",
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                        }

                    } else {

                        val errorMessage = task.exception?.message

                        if (errorMessage?.contains("already in use") == true) {
                            Toast.makeText(
                                this,
                                "Email already registered!",
                                Toast.LENGTH_LONG
                            ).show()
                        } else {
                            Toast.makeText(
                                this,
                                errorMessage,
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                }
        }

        // 🔹 Go to Login manually
        tvLogin.setOnClickListener {
            startActivity(Intent(this, DonorLoginActivity::class.java))
            finish()
        }
    }
}