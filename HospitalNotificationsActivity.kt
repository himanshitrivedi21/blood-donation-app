package com.example.blooddonationapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.database.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HospitalNotificationsActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var tvNoRequests: TextView
    private val requestList = mutableListOf<BloodRequest>()
    private lateinit var adapter: BloodRequestAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_hospital_notifications)

        recyclerView = findViewById(R.id.rvBloodRequests)
        tvNoRequests = findViewById(R.id.tvNoBloodRequests)
        recyclerView.layoutManager = LinearLayoutManager(this)

        adapter = BloodRequestAdapter(
            requestList,
            { request, action -> updateRequestStatus(request, action) },
            { request -> giveFromInventory(request) },
            { request -> findDonor(request) }
        )
        recyclerView.adapter = adapter

        loadBloodRequests()
    }

    private fun loadBloodRequests() {
        FirebaseDatabase.getInstance()
            .getReference("BloodRequests")
            .orderByChild("timestamp")
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    requestList.clear()

                    for (data in snapshot.children) {
                        val request = BloodRequest(
                            id = data.key ?: "",
                            patientId = data.child("patientId").value?.toString() ?: "",
                            patientName = data.child("patientName").value?.toString() ?: "Unknown",
                            patientAge = data.child("patientAge").value?.toString() ?: "",
                            bloodGroupNeeded = data.child("bloodGroupNeeded").value?.toString() ?: "",
                            unitsNeeded = data.child("unitsNeeded").value?.toString() ?: "",
                            hospitalName = data.child("hospitalName").value?.toString() ?: "",
                            contactNumber = data.child("contactNumber").value?.toString() ?: "",
                            address = data.child("address").value?.toString() ?: "",
                            emergencyReason = data.child("emergencyReason").value?.toString() ?: "",
                            urgencyLevel = data.child("urgencyLevel").value?.toString() ?: "",
                            status = data.child("status").value?.toString() ?: "Pending",
                            timestamp = data.child("timestamp").value as? Long ?: 0L
                        )
                        requestList.add(request)
                    }

                    requestList.sortByDescending { it.timestamp }
                    adapter.notifyDataSetChanged()

                    if (requestList.isEmpty()) {
                        tvNoRequests.visibility = View.VISIBLE
                        recyclerView.visibility = View.GONE
                    } else {
                        tvNoRequests.visibility = View.GONE
                        recyclerView.visibility = View.VISIBLE
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    Toast.makeText(this@HospitalNotificationsActivity, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
                }
            })
    }

    private fun updateRequestStatus(request: BloodRequest, status: String) {
        FirebaseDatabase.getInstance()
            .getReference("BloodRequests")
            .child(request.id)
            .child("status")
            .setValue(status)
            .addOnSuccessListener {
                Toast.makeText(this, "Request $status!", Toast.LENGTH_SHORT).show()
            }
    }

    // ====== OPTION 1: Give from Blood Inventory ======
    private fun giveFromInventory(request: BloodRequest) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Give from Blood Inventory")
            .setMessage(
                "Patient: ${request.patientName}\n" +
                        "Blood Needed: ${request.bloodGroupNeeded}\n" +
                        "Units: ${request.unitsNeeded}\n\n" +
                        "Confirm giving ${request.unitsNeeded} units of ${request.bloodGroupNeeded} from hospital inventory?"
            )
            .setPositiveButton("Confirm") { _, _ ->
                val dbRef = FirebaseDatabase.getInstance().getReference("BloodRequests").child(request.id)

                val updates = hashMapOf<String, Any>(
                    "status" to "Fulfilled - Inventory",
                    "fulfilledBy" to "Hospital Blood Inventory",
                    "fulfilledAt" to ServerValue.TIMESTAMP
                )

                dbRef.updateChildren(updates)
                    .addOnSuccessListener {
                        // Reduce inventory count
                        reduceInventory(request.bloodGroupNeeded, request.unitsNeeded.toIntOrNull() ?: 1)
                        Toast.makeText(this, "Blood given from inventory!", Toast.LENGTH_SHORT).show()
                    }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun reduceInventory(bloodGroup: String, units: Int) {
        val inventoryRef = FirebaseDatabase.getInstance()
            .getReference("BloodInventory")
            .child(bloodGroup)

        inventoryRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val currentUnits = snapshot.child("units").value as? Long ?: 0
                val newUnits = (currentUnits - units).coerceAtLeast(0)

                inventoryRef.child("units").setValue(newUnits)
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }

    // ====== OPTION 2: Find Matching Donor ======
    private fun findDonor(request: BloodRequest) {
        val intent = Intent(this, FindDonorActivity::class.java)
        intent.putExtra("bloodGroup", request.bloodGroupNeeded)
        intent.putExtra("requestId", request.id)
        intent.putExtra("patientName", request.patientName)
        intent.putExtra("unitsNeeded", request.unitsNeeded)
        startActivity(intent)
    }
}