package com.example.blooddonationapp


import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import java.text.SimpleDateFormat
import java.util.*

class DonorDetailsActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_donor_details)

        auth = FirebaseAuth.getInstance()

        // --------------------------
        // Views
        // --------------------------
        val etName = findViewById<TextInputEditText>(R.id.etName)
        val etBirthday = findViewById<TextInputEditText>(R.id.etBirthday)
        val rgGender = findViewById<RadioGroup>(R.id.rgGender)
        val etBloodGroup = findViewById<TextInputEditText>(R.id.etBloodGroup)
        val etWeight = findViewById<TextInputEditText>(R.id.etWeight)
        val etMedical = findViewById<TextInputEditText>(R.id.etMedicalConditions)
        val etLastDonation = findViewById<TextInputEditText>(R.id.etLastDonation)
        val etAddress = findViewById<TextInputEditText>(R.id.etAddress)
        val etEmergency = findViewById<TextInputEditText>(R.id.etEmergencyContact)
        val cbConsent = findViewById<CheckBox>(R.id.cbConsent)
        val btnSubmit = findViewById<Button>(R.id.btnSubmit)

        val today = Calendar.getInstance()

        // --------------------------
        // Birthday Picker
        // --------------------------
        etBirthday.setOnClickListener {
            val calendar = Calendar.getInstance()
            val datePicker = DatePickerDialog(
                this,
                { _, y, m, d ->
                    val selected = Calendar.getInstance()
                    selected.set(y, m, d)
                    etBirthday.setText(sdf.format(selected.time))
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            )
            datePicker.show()
        }

        // --------------------------
        // Last Donation Picker
        // --------------------------
        etLastDonation.setOnClickListener {
            val calendar = Calendar.getInstance()
            val datePicker = DatePickerDialog(
                this,
                { _, y, m, d ->
                    val selected = Calendar.getInstance()
                    selected.set(y, m, d)
                    etLastDonation.setText(sdf.format(selected.time))
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            )
            datePicker.show()
        }

        // --------------------------
        // Submit Button
        // --------------------------
        btnSubmit.setOnClickListener {

            // Get input
            val name = etName.text.toString().trim()
            val birthdayStr = etBirthday.text.toString().trim()
            val selectedGenderId = rgGender.checkedRadioButtonId
            val gender = if (selectedGenderId != -1) {
                findViewById<RadioButton>(selectedGenderId).text.toString()
            } else ""
            val bloodGroup = etBloodGroup.text.toString().trim().uppercase(Locale.getDefault())
            val weightStr = etWeight.text.toString().trim()
            val medical = etMedical.text.toString().trim()
            val lastDonationStr = etLastDonation.text.toString().trim()
            val address = etAddress.text.toString().trim()
            val emergency = etEmergency.text.toString().trim()

            // --------------------------
            // Validation
            // --------------------------
            if (name.isEmpty() || birthdayStr.isEmpty() || gender.isEmpty() ||
                bloodGroup.isEmpty() || weightStr.isEmpty() ||
                address.isEmpty() || !cbConsent.isChecked
            ) {
                Toast.makeText(this, "Please fill all required fields and check consent", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val birthDate = try { sdf.parse(birthdayStr) } catch (e: Exception) { null }
            if (birthDate == null) {
                Toast.makeText(this, "Invalid birthday format", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Calculate age
            val dob = Calendar.getInstance()
            dob.time = birthDate
            var age = today.get(Calendar.YEAR) - dob.get(Calendar.YEAR)
            if (today.get(Calendar.DAY_OF_YEAR) < dob.get(Calendar.DAY_OF_YEAR)) age--

            if (age < 18 || age > 60) {
                Toast.makeText(this, "Age must be between 18 and 60 to donate", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val weight = try { weightStr.toFloat() } catch (e: Exception) {
                Toast.makeText(this, "Invalid weight", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (weight < 50f) {
                Toast.makeText(this, "Weight must be at least 50 kg to donate", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // --------------------------
            // Last Donation Check
            // --------------------------
            var eligibleForDonation = true
            if (lastDonationStr.isNotEmpty()) {
                val lastDate = try { sdf.parse(lastDonationStr) } catch (e: Exception) { null }
                if (lastDate == null) {
                    Toast.makeText(this, "Invalid last donation date", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                val diff = today.time.time - lastDate.time
                val days = diff / (1000 * 60 * 60 * 24)
                if (days < 90) {
                    Toast.makeText(this, "Next donation available in ${90 - days} days", Toast.LENGTH_LONG).show()
                    eligibleForDonation = false
                    return@setOnClickListener
                }
            }

            // --------------------------
            // Save to Firebase
            // --------------------------
            val userId = auth.currentUser?.uid
            if (userId != null) {
                val database = FirebaseDatabase.getInstance().reference.child("Users").child(userId)
                val donorMap = HashMap<String, Any>()
                donorMap["username"] = name
                donorMap["birthday"] = birthdayStr
                donorMap["age"] = age
                donorMap["gender"] = gender
                donorMap["bloodGroup"] = bloodGroup
                donorMap["weight"] = weight
                donorMap["medicalConditions"] = medical
                donorMap["lastDonationDate"] = lastDonationStr
                donorMap["eligibleForDonation"] = eligibleForDonation
                donorMap["address"] = address
                donorMap["emergencyContact"] = emergency
                donorMap["role"] = "donor"
                donorMap["status"] = "pending"
                donorMap["statusMessage"] = "Waiting for hospital approval"

                database.setValue(donorMap)
                    .addOnSuccessListener {
                        Toast.makeText(this, "Details submitted successfully!", Toast.LENGTH_LONG).show()
                        startActivity(Intent(this, DonorDashboardActivity::class.java))
                        finish()
                    }
                    .addOnFailureListener {
                        Toast.makeText(this, "Failed to submit: ${it.message}", Toast.LENGTH_LONG).show()
                    }
            }
        }
    }
}

