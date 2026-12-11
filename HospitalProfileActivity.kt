package com.example.blooddonationapp

import android.os.Bundle
import android.util.Log
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class HospitalProfileActivity : AppCompatActivity() {

    private lateinit var tvHospitalName: TextView
    private lateinit var tvEmail: TextView
    private lateinit var tvPhone: TextView
    private lateinit var tvAddress: TextView
    private lateinit var tvCity: TextView
    private lateinit var tvState: TextView
    private lateinit var tvPincode: TextView
    private lateinit var tvType: TextView
    private lateinit var tvLicense: TextView
    private lateinit var tvStatus: TextView
    private lateinit var tvTotalDonations: TextView
    private lateinit var tvTotalRequests: TextView
    private lateinit var tvBloodStockSummary: TextView
    private lateinit var btnEdit: MaterialButton
    private lateinit var btnLogout: MaterialButton
    private lateinit var ivProfile: ImageView

    private lateinit var hospitalRef: DatabaseReference
    private var currentHospitalId = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_hospital_profile)

        initViews()
        initFirebase()
        fetchProfile()
        fetchStats()
        fetchBloodStockSummary()
    }

    private fun initViews() {
        tvHospitalName = findViewById(R.id.tvProfileHospitalName)
        tvEmail = findViewById(R.id.tvProfileEmail)
        tvPhone = findViewById(R.id.tvProfilePhone)
        tvAddress = findViewById(R.id.tvProfileAddress)
        tvCity = findViewById(R.id.tvProfileCity)
        tvState = findViewById(R.id.tvProfileState)
        tvPincode = findViewById(R.id.tvProfilePincode)
        tvType = findViewById(R.id.tvProfileType)
        tvLicense = findViewById(R.id.tvProfileLicense)
        tvStatus = findViewById(R.id.tvProfileStatus)
        tvTotalDonations = findViewById(R.id.tvProfileTotalDonations)
        tvTotalRequests = findViewById(R.id.tvProfileTotalRequests)
        tvBloodStockSummary = findViewById(R.id.tvProfileBloodStock)
        btnEdit = findViewById(R.id.btnEditProfile)
        btnLogout = findViewById(R.id.btnLogout)
        ivProfile = findViewById(R.id.ivProfileImage)

        btnEdit.setOnClickListener { showEditDialog() }

        btnLogout.setOnClickListener {
            MaterialAlertDialogBuilder(this)
                .setTitle("Logout")
                .setMessage("Are you sure?")
                .setPositiveButton("Logout") { _, _ ->
                    FirebaseAuth.getInstance().signOut()
                    Toast.makeText(this, "Logged out", Toast.LENGTH_SHORT).show()
                    finish()
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }

    private fun initFirebase() {
        val user = FirebaseAuth.getInstance().currentUser
        if (user == null) {
            Toast.makeText(this, "Not authenticated", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        currentHospitalId = user.uid

        // Your data is under "Users" node
        hospitalRef = FirebaseDatabase.getInstance()
            .reference.child("Users").child(currentHospitalId)
    }

    private fun fetchProfile() {
        hospitalRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (!snapshot.exists()) {
                    Toast.makeText(
                        this@HospitalProfileActivity,
                        "Profile not found",
                        Toast.LENGTH_SHORT
                    ).show()
                    return
                }

                Log.d("HospitalProfile", "Keys: ${snapshot.children.map { it.key }}")

                val name = snapshot.child("hospitalName").value?.toString()
                    ?: snapshot.child("name").value?.toString()
                    ?: "N/A"

                val email = snapshot.child("email").value?.toString()
                    ?: FirebaseAuth.getInstance().currentUser?.email
                    ?: "N/A"

                val phone = snapshot.child("phone").value?.toString()
                    ?: snapshot.child("contact").value?.toString()
                    ?: snapshot.child("mobile").value?.toString()
                    ?: "N/A"

                val address = snapshot.child("address").value?.toString()
                    ?: "N/A"

                val city = snapshot.child("city").value?.toString()
                    ?: "N/A"

                val state = snapshot.child("state").value?.toString()
                    ?: "N/A"

                val pincode = snapshot.child("pincode").value?.toString()
                    ?: snapshot.child("zipcode").value?.toString()
                    ?: "N/A"

                val type = snapshot.child("type").value?.toString()
                    ?: snapshot.child("hospitalType").value?.toString()
                    ?: "N/A"

                val license = snapshot.child("licenseNumber").value?.toString()
                    ?: snapshot.child("license").value?.toString()
                    ?: "N/A"

                val status = snapshot.child("status").value?.toString() ?: "N/A"
                val statusMessage = snapshot.child("statusMessage").value?.toString() ?: ""

                tvHospitalName.text = name
                tvEmail.text = "Email: $email"
                tvPhone.text = "Phone: $phone"
                tvAddress.text = "Address: $address"
                tvCity.text = "City: $city"
                tvState.text = "State: $state"
                tvPincode.text = "Pincode: $pincode"
                tvType.text = "Type: $type"
                tvLicense.text = "License: $license"
                tvStatus.text = "Status: $status"

                if (statusMessage.isNotEmpty()) {
                    tvStatus.text = "Status: $status ($statusMessage)"
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(
                    this@HospitalProfileActivity,
                    "Error: ${error.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }

    private fun fetchStats() {
        FirebaseDatabase.getInstance()
            .reference.child("DonationRequests")
            .orderByChild("donationStatus")
            .equalTo("Donated")
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    tvTotalDonations.text =
                        "Total Donations: ${snapshot.childrenCount}"
                }

                override fun onCancelled(error: DatabaseError) {}
            })

        FirebaseDatabase.getInstance()
            .reference.child("DonationRequests")
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    tvTotalRequests.text =
                        "Total Requests: ${snapshot.childrenCount}"
                }

                override fun onCancelled(error: DatabaseError) {}
            })
    }

    private fun fetchBloodStockSummary() {
        FirebaseDatabase.getInstance()
            .reference.child("BloodStock")
            .child(currentHospitalId)
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val sb = StringBuilder("Blood Stock: ")
                    var totalUnits = 0

                    val bloodGroups = listOf(
                        "A+", "A-", "B+", "B-",
                        "AB+", "AB-", "O+", "O-"
                    )

                    for (bg in bloodGroups) {
                        val units = snapshot.child(bg)
                            .child("totalUnits")
                            .value?.toString()?.toIntOrNull() ?: 0
                        if (units > 0) {
                            sb.append("$bg=$units  ")
                            totalUnits += units
                        }
                    }

                    if (totalUnits == 0) {
                        sb.append("No stock available")
                    }

                    tvBloodStockSummary.text = sb.toString()
                }

                override fun onCancelled(error: DatabaseError) {}
            })
    }

    // ============= EDIT PROFILE =============

    private fun showEditDialog() {
        val dialogView = layoutInflater.inflate(
            R.layout.dialog_edit_hospital_profile, null
        )

        val etName = dialogView.findViewById<EditText>(R.id.etEditName)
        val etPhone = dialogView.findViewById<EditText>(R.id.etEditPhone)
        val etAddress = dialogView.findViewById<EditText>(R.id.etEditAddress)
        val etCity = dialogView.findViewById<EditText>(R.id.etEditCity)
        val etState = dialogView.findViewById<EditText>(R.id.etEditState)
        val etPincode = dialogView.findViewById<EditText>(R.id.etEditPincode)
        val etType = dialogView.findViewById<EditText>(R.id.etEditType)
        val etLicense = dialogView.findViewById<EditText>(R.id.etEditLicense)

        // Pre-fill
        hospitalRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                etName.setText(
                    snapshot.child("hospitalName").value?.toString()
                        ?: snapshot.child("name").value?.toString()
                        ?: ""
                )
                etPhone.setText(
                    snapshot.child("phone").value?.toString()
                        ?: snapshot.child("contact").value?.toString()
                        ?: ""
                )
                etAddress.setText(
                    snapshot.child("address").value?.toString() ?: ""
                )
                etCity.setText(
                    snapshot.child("city").value?.toString() ?: ""
                )
                etState.setText(
                    snapshot.child("state").value?.toString() ?: ""
                )
                etPincode.setText(
                    snapshot.child("pincode").value?.toString()
                        ?: snapshot.child("zipcode").value?.toString()
                        ?: ""
                )
                etType.setText(
                    snapshot.child("type").value?.toString()
                        ?: snapshot.child("hospitalType").value?.toString()
                        ?: ""
                )
                etLicense.setText(
                    snapshot.child("licenseNumber").value?.toString()
                        ?: snapshot.child("license").value?.toString()
                        ?: ""
                )
            }

            override fun onCancelled(error: DatabaseError) {}
        })

        MaterialAlertDialogBuilder(this)
            .setTitle("Edit Profile")
            .setView(dialogView)
            .setCancelable(false)
            .setPositiveButton("Save") { _, _ ->
                val name = etName.text.toString().trim()
                val phone = etPhone.text.toString().trim()
                val address = etAddress.text.toString().trim()
                val city = etCity.text.toString().trim()
                val state = etState.text.toString().trim()
                val pincode = etPincode.text.toString().trim()
                val type = etType.text.toString().trim()
                val license = etLicense.text.toString().trim()

                if (name.isEmpty()) {
                    Toast.makeText(
                        this, "Name is required",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setPositiveButton
                }

                val updates = hashMapOf<String, Any>(
                    "hospitalName" to name,
                    "phone" to phone,
                    "address" to address,
                    "city" to city,
                    "state" to state,
                    "pincode" to pincode,
                    "type" to type,
                    "licenseNumber" to license
                )

                hospitalRef.updateChildren(updates)
                    .addOnSuccessListener {
                        Toast.makeText(
                            this, "Profile Updated!",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    .addOnFailureListener { e ->
                        Toast.makeText(
                            this, "Error: ${e.message}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}