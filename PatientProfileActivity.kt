package com.example.blooddonationapp

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class PatientProfileActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var dbRef: DatabaseReference

    // Display
    private lateinit var tvProfileName: TextView
    private lateinit var tvProfileEmail: TextView
    private lateinit var tvProfilePhone: TextView
    private lateinit var tvProfileBlood: TextView
    private lateinit var tvProfileAge: TextView
    private lateinit var tvProfileGender: TextView
    private lateinit var tvProfileAddress: TextView

    // Edit
    private lateinit var etEditName: EditText
    private lateinit var etEditPhone: EditText
    private lateinit var etEditAge: EditText
    private lateinit var spinnerEditGender: Spinner
    private lateinit var spinnerEditBlood: Spinner
    private lateinit var etEditAddress: EditText
    private lateinit var etEditMedical: EditText
    private lateinit var etEditEmergencyContact: EditText
    private lateinit var etNewPassword: EditText
    private lateinit var etConfirmPassword: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_patient_profile)

        auth = FirebaseAuth.getInstance()
        val userId = auth.currentUser?.uid ?: return
        dbRef = FirebaseDatabase.getInstance().getReference("Users").child(userId)

        // Init display views
        tvProfileName = findViewById(R.id.tvProfileName)
        tvProfileEmail = findViewById(R.id.tvProfileEmail)
        tvProfilePhone = findViewById(R.id.tvProfilePhone)
        tvProfileBlood = findViewById(R.id.tvProfileBlood)
        tvProfileAge = findViewById(R.id.tvProfileAge)
        tvProfileGender = findViewById(R.id.tvProfileGender)
        tvProfileAddress = findViewById(R.id.tvProfileAddress)

        // Init edit views
        etEditName = findViewById(R.id.etEditName)
        etEditPhone = findViewById(R.id.etEditPhone)
        etEditAge = findViewById(R.id.etEditAge)
        spinnerEditGender = findViewById(R.id.spinnerEditGender)
        spinnerEditBlood = findViewById(R.id.spinnerEditBlood)
        etEditAddress = findViewById(R.id.etEditAddress)
        etEditMedical = findViewById(R.id.etEditMedical)
        etEditEmergencyContact = findViewById(R.id.etEditEmergencyContact)
        etNewPassword = findViewById(R.id.etNewPassword)
        etConfirmPassword = findViewById(R.id.etConfirmPassword)

        // Setup spinners
        val genders = arrayOf("Select Gender", "Male", "Female", "Other")
        spinnerEditGender.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, genders)

        val bloodGroups = arrayOf("Select Blood Group", "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-")
        spinnerEditBlood.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, bloodGroups)

        // Load profile
        loadProfile()

        // Save profile
        findViewById<Button>(R.id.btnSaveProfile).setOnClickListener {
            saveProfile()
        }

        // Change password
        findViewById<Button>(R.id.btnChangePassword).setOnClickListener {
            changePassword()
        }
    }

    private fun loadProfile() {
        dbRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val name = snapshot.child("username").value?.toString()
                    ?: snapshot.child("name").value?.toString()
                    ?: snapshot.child("fullName").value?.toString()
                    ?: "N/A"
                val email = snapshot.child("email").value?.toString() ?: "N/A"
                val phone = snapshot.child("emergencyContact").value?.toString()
                    ?: snapshot.child("phone").value?.toString()
                    ?: "N/A"
                val blood = snapshot.child("bloodGroup").value?.toString() ?: "N/A"
                val age = snapshot.child("age").value?.toString() ?: "N/A"
                val gender = snapshot.child("gender").value?.toString() ?: "N/A"
                val address = snapshot.child("address").value?.toString() ?: "N/A"
                val medical = snapshot.child("medicalConditions").value?.toString() ?: ""

                // Show in display
                tvProfileName.text = "Name: $name"
                tvProfileEmail.text = "Email: $email"
                tvProfilePhone.text = "Phone: $phone"
                tvProfileBlood.text = "Blood Group: $blood"
                tvProfileAge.text = "Age: $age"
                tvProfileGender.text = "Gender: $gender"
                tvProfileAddress.text = "Address: $address"

                // Pre-fill edit fields
                if (name != "N/A") etEditName.setText(name)
                if (phone != "N/A") etEditPhone.setText(phone)
                if (age != "N/A") etEditAge.setText(age)
                if (address != "N/A") etEditAddress.setText(address)
                if (medical.isNotEmpty()) etEditMedical.setText(medical)
                if (phone != "N/A") etEditEmergencyContact.setText(phone)

                // Set spinner selections
                val genderPos = when (gender) {
                    "Male" -> 1
                    "Female" -> 2
                    "Other" -> 3
                    else -> 0
                }
                spinnerEditGender.setSelection(genderPos)

                val bloodGroups = arrayOf("Select Blood Group", "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-")
                val bloodPos = bloodGroups.indexOf(blood)
                if (bloodPos >= 0) spinnerEditBlood.setSelection(bloodPos)
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@PatientProfileActivity, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun saveProfile() {
        val name = etEditName.text.toString().trim()
        val phone = etEditPhone.text.toString().trim()
        val age = etEditAge.text.toString().trim()
        val gender = spinnerEditGender.selectedItem.toString()
        val blood = spinnerEditBlood.selectedItem.toString()
        val address = etEditAddress.text.toString().trim()
        val medical = etEditMedical.text.toString().trim()
        val emergency = etEditEmergencyContact.text.toString().trim()

        if (name.isEmpty()) {
            etEditName.error = "Required"
            return
        }

        val updates = hashMapOf<String, Any>()
        if (name.isNotEmpty()) updates["username"] = name
        if (phone.isNotEmpty()) updates["phone"] = phone
        if (age.isNotEmpty()) updates["age"] = age
        if (gender != "Select Gender") updates["gender"] = gender
        if (blood != "Select Blood Group") updates["bloodGroup"] = blood
        if (address.isNotEmpty()) updates["address"] = address
        if (medical.isNotEmpty()) updates["medicalConditions"] = medical
        if (emergency.isNotEmpty()) updates["emergencyContact"] = emergency

        dbRef.updateChildren(updates)
            .addOnSuccessListener {
                Toast.makeText(this, "Profile updated!", Toast.LENGTH_SHORT).show()
                loadProfile()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Failed: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun changePassword() {
        val newPass = etNewPassword.text.toString().trim()
        val confirmPass = etConfirmPassword.text.toString().trim()

        if (newPass.isEmpty()) {
            etNewPassword.error = "Enter new password"
            return
        }
        if (newPass.length < 6) {
            etNewPassword.error = "Minimum 6 characters"
            return
        }
        if (newPass != confirmPass) {
            etConfirmPassword.error = "Passwords don't match"
            return
        }

        auth.currentUser?.updatePassword(newPass)
            ?.addOnSuccessListener {
                Toast.makeText(this, "Password updated!", Toast.LENGTH_SHORT).show()
                etNewPassword.text.clear()
                etConfirmPassword.text.clear()
            }
            ?.addOnFailureListener { e ->
                Toast.makeText(this, "Failed: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
}