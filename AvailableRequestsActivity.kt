package com.example.blooddonationapp

import android.app.AlertDialog
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class AvailableRequestsActivity : AppCompatActivity(),
    DonationRequestAdapter.OnDonationRequestListener {

    private lateinit var recyclerView: RecyclerView
    private lateinit var tvRequestCount: TextView
    private lateinit var llEmptyState: LinearLayout
    private lateinit var adapter: DonationRequestAdapter
    private val donationRequests = mutableListOf<DonationRequest>()
    private var valueEventListener: ValueEventListener? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_donation_requests)

        Log.d("AvailableRequests", "onCreate called")

        try {
            initializeViews()
            fetchDonationRequests()
        } catch (e: Exception) {
            Log.e("AvailableRequests", "Error in onCreate: ${e.message}", e)
            Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun initializeViews() {
        recyclerView = findViewById(R.id.rvDonationRequests)
        tvRequestCount = findViewById(R.id.tvRequestCount)
        llEmptyState = findViewById(R.id.llEmptyState)

        recyclerView.layoutManager = LinearLayoutManager(this)
        Log.d("AvailableRequests", "Views initialized")
    }

    private fun fetchDonationRequests() {
        Log.d("AvailableRequests", "Fetching donation requests")

        val database = FirebaseDatabase.getInstance().getReference("DonationRequests")

        valueEventListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                Log.d("AvailableRequests", "onDataChange: ${snapshot.childrenCount} requests")

                donationRequests.clear()

                if (snapshot.childrenCount == 0L) {
                    Log.w("AvailableRequests", "No requests found")
                    updateEmptyState()
                    return
                }

                for (requestSnapshot in snapshot.children) {
                    try {
                        val request = requestSnapshot.getValue(DonationRequest::class.java)
                        if (request != null) {
                            // Set the request ID from the key
                            if (request.id.isNullOrEmpty()) {
                                request.id = requestSnapshot.key ?: ""
                            }
                            donationRequests.add(request)
                            Log.d("AvailableRequests", "Added request: ${request.name}")
                        }
                    } catch (e: Exception) {
                        Log.e("AvailableRequests", "Error parsing request: ${e.message}")
                    }
                }

                setupAdapter()
                updateEmptyState()
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("AvailableRequests", "Error: ${error.message}")
                Toast.makeText(
                    this@AvailableRequestsActivity,
                    "Error: ${error.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        database.addValueEventListener(valueEventListener!!)
    }

    private fun setupAdapter() {
        Log.d("AvailableRequests", "Setting up adapter")

        adapter = DonationRequestAdapter(
            requestList = donationRequests,
            currentHospitalId = "",  // ✅ Empty for donor view
            currentHospitalName = "",
            listener = this   // ✅ Only listener parameter needed
        )
        recyclerView.adapter = adapter
        Log.d("AvailableRequests", "Adapter set successfully")
    }

    private fun updateEmptyState() {
        if (donationRequests.isEmpty()) {
            llEmptyState.visibility = View.VISIBLE
            recyclerView.visibility = View.GONE
            tvRequestCount.text = "No requests available"
        } else {
            llEmptyState.visibility = View.GONE
            recyclerView.visibility = View.VISIBLE
            tvRequestCount.text = "Available Requests: ${donationRequests.size}"
        }
    }

    // ✅ IMPLEMENT ALL REQUIRED INTERFACE METHODS

    override fun onInterestedClicked(request: DonationRequest) {
        Log.d("AvailableRequests", "Interested clicked for: ${request.name}")
        showInstructionsDialog(request)
    }

    override fun onUploadPdfClicked(request: DonationRequest) {
        Log.d("AvailableRequests", "onUploadPdfClicked - not used")
    }

    override fun onApproveClicked(request: DonationRequest) {
        Log.d("AvailableRequests", "onApproveClicked - not used")
    }

    override fun onDenyClicked(request: DonationRequest) {
        Log.d("AvailableRequests", "onDenyClicked - not used")
    }

    override fun onReportGenerated(request: DonationRequest, reportData: HospitalReportData) {
        Log.d("AvailableRequests", "onReportGenerated - not used")
    }

    override fun onPdfSelected(request: DonationRequest, pdfUri: Uri) {
        Log.d("AvailableRequests", "onPdfSelected - not used")
    }

    override fun onBloodDonated(request: DonationRequest) {
        Log.d("AvailableRequests", "onBloodDonated - not used")
    }

    override fun onBloodNotDonated(request: DonationRequest) {
        Log.d("AvailableRequests", "onBloodNotDonated - not used")
    }

    // ✅ SHOW INSTRUCTIONS DIALOG WITH REQUEST INFO

    private fun showInstructionsDialog(request: DonationRequest) {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Donation Instructions - ${request.hospitalName}")
        builder.setMessage("""
Hospital: ${request.hospitalName}
Blood Group Needed: ${request.bloodGroup}
Reason: ${request.reason}

Requirements:
• Age: 18–60 years
• Weight: Above 50kg
• Sleep: At least 6 hours
• Alcohol: None in last 24 hours
• Health: No recent illness
• Food: Light meal before donation

Proceed with donation?
""".trimIndent())

        builder.setPositiveButton("Yes, I'm interested") { dialog, _ ->
            dialog.dismiss()
            markDonorAsInterested(request)
        }

        builder.setNegativeButton("Cancel") { dialog, _ ->
            dialog.dismiss()
        }

        builder.show()
    }

    private fun markDonorAsInterested(request: DonationRequest) {
        Log.d("AvailableRequests", "Marking donor as interested for: ${request.name}")

        // You can optionally update Firebase to mark this donor as interested
        val database = FirebaseDatabase.getInstance()
            .getReference("DonationRequests")
            .child(request.id!!)

        // Optional: Add donor ID to interested donors list
        // database.child("interestedDonors").child(currentUserId).setValue(true)

        Toast.makeText(
            this,
            "Thank you! Hospital will contact you soon.",
            Toast.LENGTH_SHORT
        ).show()
    }

    override fun onDestroy() {
        super.onDestroy()
        valueEventListener?.let {
            FirebaseDatabase.getInstance()
                .getReference("DonationRequests")
                .removeEventListener(it)
        }
        Log.d("AvailableRequests", "onDestroy called")
    }
}