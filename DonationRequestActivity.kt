package com.example.blooddonationapp

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Base64
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import java.io.File

class DonationRequestActivity : AppCompatActivity(),
    DonationRequestAdapter.OnDonationRequestListener {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: DonationRequestAdapter
    private val requestList = mutableListOf<DonationRequest>()
    private lateinit var dbRef: DatabaseReference
    private var currentHospitalId: String = ""
    private var currentHospitalName: String = ""
    private var valueEventListener: ValueEventListener? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_donation_requests)

        recyclerView = findViewById(R.id.rvDonationRequests)
        recyclerView.layoutManager = LinearLayoutManager(this)

        initializeFirebase()
        fetchHospitalDetails()
        fetchRequests()
    }

    private fun initializeFirebase() {
        val currentUser = FirebaseAuth.getInstance().currentUser
        if (currentUser == null) {
            Toast.makeText(this, "Not authenticated", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        currentHospitalId = currentUser.uid
        dbRef = FirebaseDatabase.getInstance().reference.child("DonationRequests")
    }

    private fun fetchHospitalDetails() {
        FirebaseDatabase.getInstance()
            .reference.child("Hospitals")
            .child(currentHospitalId)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    currentHospitalName = snapshot.child("name").getValue(String::class.java)
                        ?: "Hospital"
                    setupAdapter()
                }

                override fun onCancelled(error: DatabaseError) {
                    currentHospitalName = "Hospital"
                    setupAdapter()
                }
            })
    }

    private fun setupAdapter() {
        if (!::adapter.isInitialized) {
            adapter = DonationRequestAdapter(
                requestList,              // ✅ List<DonationRequest>
                currentHospitalId,        // String
                currentHospitalName,      // String
                this                      // OnDonationRequestListener
            )
            recyclerView.adapter = adapter
        }
    }

    private fun fetchRequests() {
        valueEventListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                requestList.clear()

                for (data in snapshot.children) {
                    try {
                        val donorId = data.child("donorId").value?.toString()
                        val status = data.child("status").value?.toString() ?: "Pending"
                        val timestamp = data.child("timestamp").value as? Long ?: 0
                        val requestId = data.key ?: ""
                        val reason = data.child("reason").value?.toString() ?: ""

                        if (!donorId.isNullOrEmpty()) {
                            fetchDonorDetails(donorId, requestId, status, timestamp, reason)
                        }
                    } catch (e: Exception) {
                        Log.e("FetchRequests", "Error: ${e.message}")
                    }
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(
                    this@DonationRequestActivity,
                    "Error: ${error.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        dbRef.addValueEventListener(valueEventListener!!)
    }

    private fun fetchDonorDetails(
        donorId: String,
        requestId: String,
        status: String,
        timestamp: Long,
        reason: String
    ) {
        FirebaseDatabase.getInstance()
            .reference.child("Users")
            .child(donorId)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(userSnapshot: DataSnapshot) {
                    try {
                        val name = userSnapshot.child("username").value?.toString()
                            ?: userSnapshot.child("name").value?.toString()
                            ?: "Unknown"

                        val bloodGroup = userSnapshot.child("bloodGroup").value?.toString()
                            ?: userSnapshot.child("bloodgroup").value?.toString()
                            ?: "N/A"

                        val age = when (val ageVal = userSnapshot.child("age").value) {
                            is Long -> ageVal.toString()
                            is Int -> ageVal.toString()
                            is Double -> ageVal.toInt().toString()
                            is String -> ageVal
                            else -> "N/A"
                        }

                        val contact = userSnapshot.child("emergencyContact").value?.toString()
                            ?: userSnapshot.child("contact").value?.toString()
                            ?: "N/A"

                        val address = userSnapshot.child("address").value?.toString() ?: "N/A"

                        val request = DonationRequest(
                            id = requestId,
                            donorId = donorId,
                            name = name,
                            bloodGroup = bloodGroup,
                            age = age,
                            contact = contact,
                            address = address,
                            status = status,
                            timestamp = timestamp,
                            hospitalId = currentHospitalId,
                            hospitalName = currentHospitalName,
                            reason = reason
                        )

                        // Check if request already exists to avoid duplicates
                        if (!requestList.any { it.id == requestId }) {
                            requestList.add(request)
                            if (::adapter.isInitialized) {
                                adapter.notifyDataSetChanged()
                            }
                        }
                    } catch (e: Exception) {
                        Log.e("DonorDetails", "Error: ${e.message}")
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    Log.e("DonorDetails", "Error: ${error.message}")
                }
            })
    }

    // ============= ✅ CALLBACK IMPLEMENTATIONS =============

    override fun onApproveClicked(request: DonationRequest) {
        Log.d("DonationRequestActivity", "onApproveClicked: ${request.name}")
        updateRequestStatus(request.id!!, "Approved")
    }

    override fun onDenyClicked(request: DonationRequest) {
        Log.d("DonationRequestActivity", "onDenyClicked: ${request.name}")
        updateRequestStatus(request.id!!, "Denied")
    }

    override fun onUploadPdfClicked(request: DonationRequest) {
        Log.d("DonationRequestActivity", "onUploadPdfClicked: ${request.name}")
        Toast.makeText(
            this,
            "Use Generate PDF button in approved request",
            Toast.LENGTH_SHORT
        ).show()
    }

    override fun onReportGenerated(
        request: DonationRequest,
        reportData: HospitalReportData
    ) {
        Log.d("DonationRequestActivity", "onReportGenerated: ${reportData.patientName}")
        generateAndUploadReport(request, reportData)
    }

    override fun onPdfSelected(request: DonationRequest, pdfUri: Uri) {
        Log.d("DonationRequestActivity", "onPdfSelected: ${request.name}")
        // Not used in this implementation as we generate PDFs
        Toast.makeText(
            this,
            "PDF selection not available",
            Toast.LENGTH_SHORT
        ).show()
    }

    override fun onInterestedClicked(request: DonationRequest) {
        Log.d("DonationRequestActivity", "onInterestedClicked: ${request.name}")
        // Hospital should not see "Interested" button, but handle it if called
        Toast.makeText(
            this,
            "Donor ${request.name} marked as interested",
            Toast.LENGTH_SHORT
        ).show()
    }

    override fun onBloodDonated(request: DonationRequest) {
        Log.d("DonationRequestActivity", "onBloodDonated: ${request.name}")
        updateRequestStatus(request.id!!, "Donated")
    }

    override fun onBloodNotDonated(request: DonationRequest) {
        Log.d("DonationRequestActivity", "onBloodNotDonated: ${request.name}")
        updateRequestStatus(request.id!!, "Not Donated")
    }

    // ============= REPORT GENERATION =============

    fun generateAndUploadReport(
        request: DonationRequest,
        reportData: HospitalReportData
    ) {
        Log.d("PDF_DEBUG", "Generating report for: ${reportData.patientName}")

        val dialog = MaterialAlertDialogBuilder(this)
            .setTitle("Generating Report...")
            .setMessage("Creating PDF and saving to database...")
            .setCancelable(false)
            .show()

        try {
            // Step 1: Generate PDF file
            val pdfFile = HospitalReportPdfGenerator.generatePdf(this, reportData)

            if (pdfFile != null && pdfFile.exists() && pdfFile.length() > 0) {
                Log.d("PDF_DEBUG", "PDF created, size: ${pdfFile.length()} bytes")

                // Step 2: Convert PDF to Base64
                val pdfBytes = pdfFile.readBytes()
                val pdfBase64 = Base64.encodeToString(pdfBytes, Base64.DEFAULT)

                Log.d("PDF_DEBUG", "Base64 encoded, length: ${pdfBase64.length}")

                // Step 3: Create report data
                val reportMap = hashMapOf<String, Any>(
                    "bloodPressure" to reportData.bloodPressure,
                    "hemoglobin" to reportData.hemoglobin,
                    "pulseRate" to reportData.pulseRate,
                    "weight" to reportData.weight,
                    "temperature" to reportData.temperature,
                    "bloodVolumeCollected" to reportData.bloodVolumeCollected,
                    "notes" to reportData.notes,
                    "reason" to reportData.reason,
                    "patientName" to reportData.patientName,
                    "patientAge" to reportData.patientAge,
                    "patientBloodGroup" to reportData.patientBloodGroup,
                    "patientContact" to reportData.patientContact,
                    "patientAddress" to reportData.patientAddress,
                    "hospitalName" to reportData.hospitalName,
                    "hospitalId" to reportData.hospitalId,
                    "reportGeneratedAt" to ServerValue.TIMESTAMP,
                    "pdfGenerated" to true,
                    "pdfBase64" to pdfBase64,
                    "donorId" to request.donorId
                )

                // Step 4: Save to Firebase
                dbRef.child(request.id!!)
                    .child("hospitalReport")
                    .setValue(reportMap)
                    .addOnSuccessListener {
                        dialog.dismiss()
                        Log.d("PDF_DEBUG", "Report successfully saved to Firebase!")
                        showSuccessDialog(pdfFile, request)
                    }
                    .addOnFailureListener { e ->
                        dialog.dismiss()
                        Log.e("PDF_DEBUG", "Save failed: ${e.message}")
                        Toast.makeText(
                            this,
                            "Error saving to database: ${e.message}",
                            Toast.LENGTH_LONG
                        ).show()
                        // Still offer to view locally
                        showSuccessDialog(pdfFile, request)
                    }

            } else {
                dialog.dismiss()
                Toast.makeText(this, "PDF generation failed!", Toast.LENGTH_LONG).show()
                Log.e("PDF_DEBUG", "PDF file is null or empty")
            }

        } catch (e: Exception) {
            dialog.dismiss()
            Log.e("PDF_DEBUG", "Exception: ${e.message}", e)
            Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun showSuccessDialog(pdfFile: File, request: DonationRequest) {
        MaterialAlertDialogBuilder(this)
            .setTitle("✅ Report Generated!")
            .setMessage("Medical report has been created and saved.\n\nDonor can view this in their Medical Reports section.")
            .setPositiveButton("View PDF") { _, _ -> openPdf(pdfFile) }
            .setNeutralButton("Share") { _, _ -> sharePdf(pdfFile) }
            .setNegativeButton("Close", null)
            .show()
    }

    private fun openPdf(file: File) {
        try {
            val uri = FileProvider.getUriForFile(this, "${packageName}.provider", file)
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/pdf")
                flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
            }
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(this, "No PDF viewer installed", Toast.LENGTH_SHORT).show()
            Log.e("OpenPDF", "Error: ${e.message}")
        }
    }

    private fun sharePdf(file: File) {
        try {
            val uri = FileProvider.getUriForFile(this, "${packageName}.provider", file)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
            }
            startActivity(Intent.createChooser(intent, "Share Medical Report"))
        } catch (e: Exception) {
            Toast.makeText(this, "Unable to share: ${e.message}", Toast.LENGTH_SHORT).show()
            Log.e("SharePDF", "Error: ${e.message}")
        }
    }

    // ============= STATUS UPDATES =============

    private fun updateRequestStatus(requestId: String, status: String) {
        dbRef.child(requestId).child("status").setValue(status)
            .addOnSuccessListener {
                Toast.makeText(this, "Status updated to $status", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    // ============= LIFECYCLE =============

    override fun onDestroy() {
        super.onDestroy()
        valueEventListener?.let {
            dbRef.removeEventListener(it)
        }
    }
}
