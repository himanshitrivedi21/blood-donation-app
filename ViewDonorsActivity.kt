package com.example.blooddonationapp

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.*

class ViewDonorsActivity : AppCompatActivity() {

    private lateinit var rvDonors: RecyclerView
    private lateinit var donorAdapter: DonorAdapter
    private val donorList = mutableListOf<Donor>()
    private lateinit var database: DatabaseReference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_view_donors)

        rvDonors = findViewById(R.id.rvDonors)
        rvDonors.layoutManager = LinearLayoutManager(this)

        database = FirebaseDatabase.getInstance().getReference("Users")

        donorAdapter = DonorAdapter(donorList, { donor ->
            // View Medical Reports for this donor
            val intent = Intent(this, AdminMedicalReportsActivity::class.java)
            intent.putExtra("donorId", donor.id)
            intent.putExtra("donorName", donor.getDisplayName())
            startActivity(intent)
        }, { donor ->
            deleteDonor(donor)
        })
        rvDonors.adapter = donorAdapter

        fetchDonors()
    }

    private fun fetchDonors() {
        database.orderByChild("role").equalTo("donor")
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    donorList.clear()

                    Log.d("DONOR_DEBUG", "Total donors found: ${snapshot.childrenCount}")

                    for (donorSnapshot in snapshot.children) {
                        try {
                            Log.d("DONOR_DEBUG", "Donor data: ${donorSnapshot.value}")

                            val id = donorSnapshot.key ?: ""

                            val fullName = donorSnapshot.child("fullName").value?.toString() ?: ""
                            val username = donorSnapshot.child("username").value?.toString() ?: ""
                            val email = donorSnapshot.child("email").value?.toString() ?: ""
                            val bloodGroup = donorSnapshot.child("bloodGroup").value?.toString() ?: ""
                            val age = donorSnapshot.child("age").value
                            val gender = donorSnapshot.child("gender").value?.toString() ?: ""
                            val address = donorSnapshot.child("address").value?.toString() ?: ""
                            val emergencyContact = donorSnapshot.child("emergencyContact").value?.toString() ?: ""
                            val role = donorSnapshot.child("role").value?.toString() ?: ""
                            val status = donorSnapshot.child("status").value?.toString() ?: ""
                            val statusMessage = donorSnapshot.child("statusMessage").value?.toString() ?: ""
                            val birthday = donorSnapshot.child("birthday").value?.toString() ?: ""
                            val lastDonationDate = donorSnapshot.child("lastDonationDate").value?.toString() ?: ""
                            val medicalConditions = donorSnapshot.child("medicalConditions").value?.toString() ?: ""
                            val eligibleForDonation = donorSnapshot.child("eligibleForDonation").value as? Boolean ?: false

                            val donor = Donor(
                                id = id,
                                fullName = fullName,
                                username = username,
                                email = email,
                                bloodGroup = bloodGroup,
                                age = age,
                                gender = gender,
                                address = address,
                                emergencyContact = emergencyContact,
                                role = role,
                                status = status,
                                statusMessage = statusMessage,
                                birthday = birthday,
                                lastDonationDate = lastDonationDate,
                                medicalConditions = medicalConditions,
                                eligibleForDonation = eligibleForDonation
                            )

                            donorList.add(donor)
                            Log.d("DONOR_DEBUG", "Added: ${donor.getDisplayName()}")

                        } catch (e: Exception) {
                            Log.e("DONOR_DEBUG", "Error parsing donor: ${e.message}")
                        }
                    }

                    donorAdapter.notifyDataSetChanged()
                    Log.d("DONOR_DEBUG", "Total in list: ${donorList.size}")
                }

                override fun onCancelled(error: DatabaseError) {
                    Toast.makeText(this@ViewDonorsActivity, "Failed: ${error.message}", Toast.LENGTH_SHORT).show()
                }
            })
    }

    private fun deleteDonor(donor: Donor) {
        database.child(donor.id).removeValue()
            .addOnSuccessListener {
                Toast.makeText(this, "${donor.getDisplayName()} deleted", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to delete", Toast.LENGTH_SHORT).show()
            }
    }
}