package com.example.blooddonationapp

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.*

class ViewPatientsActivity : AppCompatActivity() {

    private lateinit var rvPatients: RecyclerView
    private lateinit var patientAdapter: PatientAdapter
    private val patientList = mutableListOf<Patient>()
    private val bloodRequestMap = mutableMapOf<String, List<BloodRequest>>()
    private lateinit var usersDatabase: DatabaseReference
    private lateinit var requestsDatabase: DatabaseReference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_view_patients)

        rvPatients = findViewById(R.id.rvPatients)
        rvPatients.layoutManager = LinearLayoutManager(this)

        usersDatabase = FirebaseDatabase.getInstance().getReference("Users")

        // FIX: "BloodRequests" not "blood_requests"
        requestsDatabase = FirebaseDatabase.getInstance().getReference("BloodRequests")

        patientAdapter = PatientAdapter(
            patientList,
            bloodRequestMap,
            ::approveBloodRequest,
            ::denyBloodRequest,
            ::giveFromInventory,
            ::findDonor
        )
        rvPatients.adapter = patientAdapter

        fetchData()
    }

    private fun approveBloodRequest(request: BloodRequest) {
        requestsDatabase.child(request.id).child("status")
            .setValue("Approved")
            .addOnSuccessListener {
                Toast.makeText(this, "Approved", Toast.LENGTH_SHORT).show()
            }
    }

    private fun denyBloodRequest(request: BloodRequest) {
        requestsDatabase.child(request.id).child("status")
            .setValue("Denied")
            .addOnSuccessListener {
                Toast.makeText(this, "Denied", Toast.LENGTH_SHORT).show()
            }
    }

    private fun giveFromInventory(request: BloodRequest) {
        Toast.makeText(
            this,
            "Give from stock: ${request.bloodGroupNeeded}",
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun findDonor(request: BloodRequest) {
        Toast.makeText(
            this,
            "Find donor: ${request.bloodGroupNeeded}",
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun fetchData() {
        usersDatabase.orderByChild("role").equalTo("patient")
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(userSnapshot: DataSnapshot) {
                    patientList.clear()

                    for (snap in userSnapshot.children) {
                        val patient = snap.getValue(Patient::class.java)
                            ?.copy(id = snap.key ?: "")
                        patient?.let {
                            patientList.add(it)
                            Log.d("PATIENTS", "ID: ${it.id} | Name: ${it.fullName}")
                        }
                    }

                    fetchBloodRequests()
                }

                override fun onCancelled(error: DatabaseError) {
                    Toast.makeText(
                        this@ViewPatientsActivity,
                        "Error: ${error.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }

    private fun fetchBloodRequests() {
        requestsDatabase.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(requestSnapshot: DataSnapshot) {
                bloodRequestMap.clear()
                val tempMap = mutableMapOf<String, MutableList<BloodRequest>>()

                for (snap in requestSnapshot.children) {
                    val patientId = snap.child("patientId").value?.toString() ?: ""

                    val request = BloodRequest(
                        id = snap.key ?: "",
                        patientId = patientId,
                        patientName = snap.child("patientName").value?.toString() ?: "",
                        patientAge = snap.child("patientAge").value?.toString() ?: "",
                        bloodGroupNeeded = snap.child("bloodGroupNeeded").value?.toString() ?: "",
                        unitsNeeded = snap.child("unitsNeeded").value?.toString() ?: "",
                        hospitalName = snap.child("hospitalName").value?.toString() ?: "",
                        contactNumber = snap.child("contactNumber").value?.toString() ?: "",
                        address = snap.child("address").value?.toString() ?: "",
                        emergencyReason = snap.child("emergencyReason").value?.toString() ?: "",
                        urgencyLevel = snap.child("urgencyLevel").value?.toString() ?: "",
                        status = snap.child("status").value?.toString() ?: "Pending",
                        timestamp = snap.child("timestamp").value as? Long ?: 0L
                    )

                    if (patientId.isNotEmpty()) {
                        val list = tempMap.getOrPut(patientId) { mutableListOf() }
                        list.add(request)
                    }
                }

                bloodRequestMap.putAll(tempMap)
                patientAdapter.notifyDataSetChanged()
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(
                    this@ViewPatientsActivity,
                    "Error: ${error.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }
}