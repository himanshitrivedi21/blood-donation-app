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

class HospitalSignUpActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_hospital_sign_up)

        auth = FirebaseAuth.getInstance()

        val etHospitalName = findViewById<EditText>(R.id.etHospitalName)
        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val etAddress = findViewById<EditText>(R.id.etAddress)
        val etLicense = findViewById<EditText>(R.id.etLicense)
        val btnSignUp = findViewById<Button>(R.id.btnSignUp)
        val tvLogin = findViewById<TextView>(R.id.tvLogin)

        btnSignUp.setOnClickListener {

            val hospitalName = etHospitalName.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()
            val address = etAddress.text.toString().trim()
            val license = etLicense.text.toString().trim()

            if (hospitalName.isEmpty() || email.isEmpty() || password.isEmpty() ||
                address.isEmpty() || license.isEmpty()
            ) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                Toast.makeText(this, "Enter valid email", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (password.length < 6) {
                Toast.makeText(this, "Password must be 6+ characters", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Create hospital account
            auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        val userId = auth.currentUser?.uid
                        if (userId != null) {
                            val database = FirebaseDatabase.getInstance().reference
                            val hospitalMap = HashMap<String, String>()
                            hospitalMap["hospitalName"] = hospitalName
                            hospitalMap["email"] = email
                            hospitalMap["password"] = password       // Optional
                            hospitalMap["address"] = address
                            hospitalMap["licenseNumber"] = license
                            hospitalMap["role"] = "hospital"
                            hospitalMap["status"] = "pending"       // 🔥 Pending approval
                            hospitalMap["statusMessage"] = "Waiting for admin approval"

                            database.child("Users")
                                .child(userId)
                                .setValue(hospitalMap)
                                .addOnSuccessListener {
                                    Toast.makeText(
                                        this,
                                        "Registration Submitted. Wait for Admin Approval.",
                                        Toast.LENGTH_LONG
                                    ).show()
                                    startActivity(Intent(this, HospitalLoginActivity::class.java))
                                    finish()
                                }
                        }
                    } else {
                        Toast.makeText(this, task.exception?.message, Toast.LENGTH_LONG).show()
                    }
                }
        }

        tvLogin.setOnClickListener {
            startActivity(Intent(this, HospitalLoginActivity::class.java))
            finish()
        }
    }
}

