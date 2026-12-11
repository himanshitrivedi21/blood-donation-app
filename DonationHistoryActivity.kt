package com.example.blooddonationapp

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class DonationHistoryActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var tvCount: TextView
    private lateinit var llEmpty: LinearLayout
    private lateinit var adapter: DonationHistoryAdapter
    private val historyList = mutableListOf<DonationHistory>()
    private lateinit var dbRef: DatabaseReference
    private var currentHospitalId = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_donation_history)

        initViews()
        initFirebase()
        fetchDonatedRecords()
    }

    private fun initViews() {
        recyclerView = findViewById(R.id.rvDonationHistory)
        tvCount = findViewById(R.id.tvHistoryCount)
        llEmpty = findViewById(R.id.llEmptyHistory)
        recyclerView.layoutManager = LinearLayoutManager(this)

        adapter = DonationHistoryAdapter(historyList)
        recyclerView.adapter = adapter
    }

    private fun initFirebase() {
        val user = FirebaseAuth.getInstance().currentUser
        if (user == null) {
            Toast.makeText(this, "Not authenticated", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        currentHospitalId = user.uid
        dbRef = FirebaseDatabase.getInstance()
            .reference.child("DonationRequests")
    }

    private fun fetchDonatedRecords() {
        dbRef.orderByChild("donationStatus")
            .equalTo("Donated")
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    historyList.clear()

                    if (snapshot.childrenCount == 0L) {
                        updateEmpty()
                        return
                    }

                    for (data in snapshot.children) {
                        try {
                            val donorId = data.child("donorId")
                                .value?.toString() ?: ""
                            val requestId = data.key ?: ""
                            val reason = data.child("reason")
                                .value?.toString() ?: ""
                            val status = data.child("status")
                                .value?.toString() ?: ""
                            val donationStatus = data.child("donationStatus")
                                .value?.toString() ?: ""
                            val timestamp = data.child("timestamp")
                                .value as? Long ?: 0
                            val donationConfirmedAt =
                                data.child("donationConfirmedAt")
                                    .value as? Long ?: 0

                            // Get blood group from request or report
                            val bloodGroup =
                                data.child("bloodGroup").value?.toString()
                                    ?: data.child("hospitalReport")
                                        .child("patientBloodGroup")
                                        .value?.toString()
                                    ?: ""

                            // Get report data
                            var patientName = ""
                            var patientAge = ""
                            var patientContact = ""
                            var patientAddress = ""
                            var hospitalName = ""
                            var bloodPressure = ""
                            var hemoglobin = ""
                            var pulseRate = ""
                            var weight = ""
                            var temperature = ""
                            var bloodVolume = ""
                            var notes = ""

                            if (data.hasChild("hospitalReport")) {
                                val report = data.child("hospitalReport")
                                patientName = report.child("patientName")
                                    .value?.toString() ?: ""
                                patientAge = report.child("patientAge")
                                    .value?.toString() ?: ""
                                patientContact = report.child("patientContact")
                                    .value?.toString() ?: ""
                                patientAddress = report.child("patientAddress")
                                    .value?.toString() ?: ""
                                hospitalName = report.child("hospitalName")
                                    .value?.toString() ?: ""
                                bloodPressure = report.child("bloodPressure")
                                    .value?.toString() ?: ""
                                hemoglobin = report.child("hemoglobin")
                                    .value?.toString() ?: ""
                                pulseRate = report.child("pulseRate")
                                    .value?.toString() ?: ""
                                weight = report.child("weight")
                                    .value?.toString() ?: ""
                                temperature = report.child("temperature")
                                    .value?.toString() ?: ""
                                bloodVolume = report.child("bloodVolumeCollected")
                                    .value?.toString() ?: ""
                                notes = report.child("notes")
                                    .value?.toString() ?: ""
                            }

                            if (donorId.isNotEmpty()) {
                                fetchDonorName(
                                    donorId, requestId, bloodGroup,
                                    reason, timestamp, donationConfirmedAt,
                                    patientName, patientAge, patientContact,
                                    patientAddress, hospitalName,
                                    bloodPressure, hemoglobin, pulseRate,
                                    weight, temperature, bloodVolume, notes
                                )
                            }

                        } catch (e: Exception) {
                            Log.e("DonationHistory", "Error: ${e.message}")
                        }
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    Toast.makeText(
                        this@DonationHistoryActivity,
                        "Error: ${error.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }

    private fun fetchDonorName(
        donorId: String,
        requestId: String,
        bloodGroupFromRequest: String,
        reason: String,
        timestamp: Long,
        donationConfirmedAt: Long,
        patientName: String,
        patientAge: String,
        patientContact: String,
        patientAddress: String,
        hospitalName: String,
        bloodPressure: String,
        hemoglobin: String,
        pulseRate: String,
        weight: String,
        temperature: String,
        bloodVolume: String,
        notes: String
    ) {
        FirebaseDatabase.getInstance()
            .reference.child("Users").child(donorId)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snap: DataSnapshot) {
                    if (!snap.exists()) return

                    val name = if (patientName.isNotEmpty()) {
                        patientName
                    } else {
                        snap.child("username").value?.toString()
                            ?: snap.child("name").value?.toString()
                            ?: "Unknown"
                    }

                    val age = if (patientAge.isNotEmpty()) {
                        patientAge
                    } else {
                        when (val v = snap.child("age").value) {
                            is Long -> v.toString()
                            is Int -> v.toString()
                            is Double -> v.toInt().toString()
                            is String -> v
                            else -> "N/A"
                        }
                    }

                    val contact = if (patientContact.isNotEmpty()) {
                        patientContact
                    } else {
                        snap.child("emergencyContact").value?.toString()
                            ?: snap.child("contact").value?.toString()
                            ?: "N/A"
                    }

                    val address = if (patientAddress.isNotEmpty()) {
                        patientAddress
                    } else {
                        snap.child("address").value?.toString() ?: "N/A"
                    }

                    val finalBloodGroup = if (bloodGroupFromRequest.isNotEmpty()
                        && bloodGroupFromRequest != "N/A"
                    ) {
                        bloodGroupFromRequest
                    } else {
                        snap.child("bloodGroup").value?.toString()
                            ?: snap.child("bloodgroup").value?.toString()
                            ?: "N/A"
                    }

                    val history = DonationHistory(
                        requestId = requestId,
                        donorId = donorId,
                        donorName = name,
                        bloodGroup = finalBloodGroup,
                        age = age,
                        contact = contact,
                        address = address,
                        reason = reason,
                        hospitalName = hospitalName,
                        requestTimestamp = timestamp,
                        donatedTimestamp = donationConfirmedAt,
                        bloodPressure = bloodPressure,
                        hemoglobin = hemoglobin,
                        pulseRate = pulseRate,
                        weight = weight,
                        temperature = temperature,
                        bloodVolume = bloodVolume,
                        notes = notes
                    )

                    val idx = historyList.indexOfFirst {
                        it.requestId == requestId
                    }
                    if (idx >= 0) {
                        historyList[idx] = history
                        adapter.notifyItemChanged(idx)
                    } else {
                        historyList.add(history)
                        adapter.notifyItemInserted(
                            historyList.size - 1
                        )
                    }

                    updateEmpty()
                }

                override fun onCancelled(e: DatabaseError) {}
            })
    }

    private fun updateEmpty() {
        if (historyList.isEmpty()) {
            llEmpty.visibility = View.VISIBLE
            recyclerView.visibility = View.GONE
            tvCount.text = "No donation history"
        } else {
            llEmpty.visibility = View.GONE
            recyclerView.visibility = View.VISIBLE
            tvCount.text = "Total Donations: ${historyList.size}"
        }
    }
}