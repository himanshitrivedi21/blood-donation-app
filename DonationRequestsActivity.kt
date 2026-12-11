package com.example.blooddonationapp

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Base64
import android.util.Log
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import java.io.File

class DonationRequestsActivity : AppCompatActivity(),
    DonationRequestAdapter.OnDonationRequestListener {

    private lateinit var recyclerView: RecyclerView
    private lateinit var tvRequestCount: TextView
    private lateinit var llEmptyState: LinearLayout
    private lateinit var adapter: DonationRequestAdapter
    private val requestList = mutableListOf<DonationRequest>()
    private lateinit var dbRef: DatabaseReference
    private var currentHospitalId: String = ""
    private var currentHospitalName: String = ""
    private var valueEventListener: ValueEventListener? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_donation_requests)

        Log.d("DonationRequestsActivity", "onCreate STARTED")

        try {
            initializeViews()
            initializeFirebase()
            fetchHospitalDetails()
            fetchRequests()
        } catch (e: Exception) {
            Log.e("DonationRequestsActivity", "EXCEPTION: ${e.message}", e)
            Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun initializeViews() {
        recyclerView = findViewById(R.id.rvDonationRequests)
        tvRequestCount = findViewById(R.id.tvRequestCount)
        llEmptyState = findViewById(R.id.llEmptyState)
        recyclerView.layoutManager = LinearLayoutManager(this)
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
                    currentHospitalName = snapshot.child("name")
                        .getValue(String::class.java) ?: "Hospital"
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
                requestList, currentHospitalId, currentHospitalName, this
            )
            recyclerView.adapter = adapter
        }
    }

    // ============= FETCH REQUESTS =============

    private fun fetchRequests() {
        valueEventListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                requestList.clear()
                if (::adapter.isInitialized) adapter.notifyDataSetChanged()

                if (snapshot.childrenCount == 0L) {
                    updateEmptyState()
                    return
                }

                for (data in snapshot.children) {
                    try {
                        val donorId = data.child("donorId").value?.toString()
                        val status = data.child("status").value?.toString() ?: "Pending"
                        val timestamp = data.child("timestamp").value as? Long ?: 0
                        val requestId = data.key ?: ""
                        val reason = data.child("reason").value?.toString() ?: ""

                        val bloodGroup = data.child("bloodGroup").value?.toString()
                            ?: data.child("bloodgroup").value?.toString()
                            ?: data.child("blood_group").value?.toString()
                            ?: data.child("BloodGroup").value?.toString()
                            ?: ""

                        val reportStatus = data.child("reportStatus")
                            .value?.toString() ?: "None"
                        val donationStatus = data.child("donationStatus")
                            .value?.toString() ?: "None"

                        var reportData: Map<String, Any>? = null
                        if (data.hasChild("hospitalReport")) {
                            val map = mutableMapOf<String, Any>()
                            for (child in data.child("hospitalReport").children) {
                                child.value?.let { map[child.key!!] = it }
                            }
                            reportData = map
                        }

                        if (!donorId.isNullOrEmpty()) {
                            fetchDonorDetails(
                                donorId, requestId, status, timestamp,
                                reason, bloodGroup, reportStatus,
                                donationStatus, reportData
                            )
                        }
                    } catch (e: Exception) {
                        Log.e("DonationRequestsActivity", "Error: ${e.message}")
                    }
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(
                    this@DonationRequestsActivity,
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
        reason: String,
        bloodGroupFromRequest: String,
        reportStatus: String,
        donationStatus: String,
        reportData: Map<String, Any>?
    ) {
        FirebaseDatabase.getInstance()
            .reference.child("Users")
            .child(donorId)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(userSnapshot: DataSnapshot) {
                    try {
                        if (!userSnapshot.exists()) return

                        val name = userSnapshot.child("username").value?.toString()
                            ?: userSnapshot.child("name").value?.toString()
                            ?: userSnapshot.child("fullName").value?.toString()
                            ?: "Unknown"

                        val age = when (val ageVal = userSnapshot.child("age").value) {
                            is Long -> ageVal.toString()
                            is Int -> ageVal.toString()
                            is Double -> ageVal.toInt().toString()
                            is String -> ageVal
                            else -> "N/A"
                        }

                        val contact = userSnapshot.child("emergencyContact").value?.toString()
                            ?: userSnapshot.child("contact").value?.toString()
                            ?: userSnapshot.child("phone").value?.toString()
                            ?: userSnapshot.child("mobile").value?.toString()
                            ?: "N/A"

                        val address = userSnapshot.child("address").value?.toString()
                            ?: userSnapshot.child("location").value?.toString()
                            ?: "N/A"

                        val finalBloodGroup = if (bloodGroupFromRequest.isNotEmpty()
                            && bloodGroupFromRequest != "N/A"
                        ) {
                            bloodGroupFromRequest
                        } else {
                            userSnapshot.child("bloodGroup").value?.toString()
                                ?: userSnapshot.child("bloodgroup").value?.toString()
                                ?: userSnapshot.child("blood_group").value?.toString()
                                ?: userSnapshot.child("BloodGroup").value?.toString()
                                ?: "N/A"
                        }

                        val request = DonationRequest(
                            id = requestId,
                            donorId = donorId,
                            name = name,
                            bloodGroup = finalBloodGroup,
                            age = age,
                            contact = contact,
                            address = address,
                            status = status,
                            timestamp = timestamp,
                            hospitalId = currentHospitalId,
                            hospitalName = currentHospitalName,
                            reason = reason,
                            reportStatus = reportStatus,
                            donationStatus = donationStatus,
                            reportData = reportData
                        )

                        val idx = requestList.indexOfFirst { it.id == requestId }
                        if (idx >= 0) {
                            requestList[idx] = request
                            if (::adapter.isInitialized)
                                adapter.notifyItemChanged(idx)
                        } else {
                            requestList.add(request)
                            if (::adapter.isInitialized)
                                adapter.notifyItemInserted(requestList.size - 1)
                        }

                        updateEmptyState()

                    } catch (e: Exception) {
                        Log.e("DonationRequestsActivity", "Error: ${e.message}", e)
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    Log.e("DonationRequestsActivity", "Cancelled: ${error.message}")
                }
            })
    }

    private fun updateEmptyState() {
        if (requestList.isEmpty()) {
            llEmptyState.visibility = View.VISIBLE
            recyclerView.visibility = View.GONE
            tvRequestCount.text = "No requests"
        } else {
            llEmptyState.visibility = View.GONE
            recyclerView.visibility = View.VISIBLE
            tvRequestCount.text = "Requests: ${requestList.size}"
        }
    }

    // ============= STEP 1: APPROVE / DENY =============

    override fun onApproveClicked(request: DonationRequest) {
        Log.d("DonationRequestsActivity", "STEP 1: Approved ${request.name}")
        updateRequestStatus(request.id!!, "Approved")
    }

    override fun onDenyClicked(request: DonationRequest) {
        Log.d("DonationRequestsActivity", "STEP 1: Denied ${request.name}")
        updateRequestStatus(request.id!!, "Denied")
    }

    // ============= STEP 2: REPORT GENERATED =============

    override fun onReportGenerated(
        request: DonationRequest,
        reportData: HospitalReportData
    ) {
        Log.d("DonationRequestsActivity", "STEP 2: Report for ${request.name}")
        generateAndUploadReport(request, reportData)
    }

    // ============= STEP 3: DONATED / NOT DONATED =============

    override fun onBloodDonated(request: DonationRequest) {
        Log.d("DonationRequestsActivity", "STEP 3: Donated by ${request.name}")

        val updates = hashMapOf<String, Any>(
            "donationStatus" to "Donated",
            "donationConfirmedAt" to ServerValue.TIMESTAMP
        )

        dbRef.child(request.id!!).updateChildren(updates)
            .addOnSuccessListener {
                Toast.makeText(
                    this, "Blood Donation Confirmed!",
                    Toast.LENGTH_SHORT
                ).show()

                // AUTO ADD TO BLOOD STOCK
                addToBloodStock(request)
            }
            .addOnFailureListener { e ->
                Toast.makeText(
                    this, "Error: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }

    override fun onBloodNotDonated(request: DonationRequest) {
        Log.d("DonationRequestsActivity", "STEP 3: Not Donated by ${request.name}")

        val updates = hashMapOf<String, Any>(
            "donationStatus" to "NotDonated",
            "donationConfirmedAt" to ServerValue.TIMESTAMP
        )

        dbRef.child(request.id!!).updateChildren(updates)
            .addOnSuccessListener {
                Toast.makeText(
                    this, "Marked as Not Donated",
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

    // Unused but required by interface
    override fun onUploadPdfClicked(request: DonationRequest) {}
    override fun onPdfSelected(request: DonationRequest, pdfUri: Uri) {}
    override fun onInterestedClicked(request: DonationRequest) {}

    // ============= AUTO ADD TO BLOOD STOCK =============

    private fun addToBloodStock(request: DonationRequest) {
        val bloodGroup = request.bloodGroup
        if (bloodGroup.isEmpty() || bloodGroup == "N/A") {
            Log.e("BloodStock", "No blood group found")
            return
        }

        // Get volume from report data (default 450ml = 1 unit)
        val volumeMl = request.reportData?.get("bloodVolumeCollected")
            ?.toString()
            ?.replace(Regex("[^0-9]"), "")
            ?.toIntOrNull() ?: 450

        val stockRef = FirebaseDatabase.getInstance()
            .reference
            .child("BloodStock")
            .child(currentHospitalId)
            .child(bloodGroup)

        stockRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val currentMl = snapshot.child("totalMl")
                    .value?.toString()?.toIntOrNull() ?: 0

                val newMl = currentMl + volumeMl
                val newUnits = newMl / 450

                val updates = mapOf<String, Any>(
                    "bloodGroup" to bloodGroup,
                    "totalMl" to newMl,
                    "totalUnits" to newUnits,
                    "lastUpdated" to ServerValue.TIMESTAMP
                )

                stockRef.updateChildren(updates)
                    .addOnSuccessListener {
                        Log.d(
                            "BloodStock",
                            "Added ${volumeMl}ml of $bloodGroup. Total: $newMl ml ($newUnits units)"
                        )
                        Toast.makeText(
                            this@DonationRequestsActivity,
                            "$bloodGroup stock updated: $newUnits units",
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                // Save transaction log
                val transRef = FirebaseDatabase.getInstance()
                    .reference
                    .child("BloodStockTransactions")
                    .child(currentHospitalId)

                val transaction = mapOf<String, Any>(
                    "bloodGroup" to bloodGroup,
                    "volumeMl" to volumeMl,
                    "units" to (volumeMl / 450),
                    "type" to "ADD",
                    "donorName" to request.name,
                    "donorId" to request.donorId,
                    "requestId" to (request.id ?: ""),
                    "notes" to "Blood Donated by ${request.name}",
                    "timestamp" to ServerValue.TIMESTAMP,
                    "hospitalId" to currentHospitalId
                )

                transRef.push().setValue(transaction)
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("BloodStock", "Error: ${error.message}")
            }
        })
    }

    // ============= GENERATE & SAVE REPORT =============

    private fun generateAndUploadReport(
        request: DonationRequest,
        reportData: HospitalReportData
    ) {
        val dialog = MaterialAlertDialogBuilder(this)
            .setTitle("Generating Report...")
            .setMessage("Creating PDF and saving...")
            .setCancelable(false)
            .show()

        try {
            val pdfFile = HospitalReportPdfGenerator
                .generatePdf(this, reportData)

            if (pdfFile != null && pdfFile.exists()
                && pdfFile.length() > 0
            ) {
                val pdfBytes = pdfFile.readBytes()
                val pdfBase64 = Base64.encodeToString(
                    pdfBytes, Base64.DEFAULT
                )

                val reportMap = hashMapOf<String, Any>(
                    "bloodPressure" to reportData.bloodPressure,
                    "hemoglobin" to reportData.hemoglobin,
                    "pulseRate" to reportData.pulseRate,
                    "weight" to reportData.weight,
                    "temperature" to reportData.temperature,
                    "bloodVolumeCollected" to
                            reportData.bloodVolumeCollected,
                    "notes" to reportData.notes,
                    "reason" to reportData.reason,
                    "patientName" to reportData.patientName,
                    "patientAge" to reportData.patientAge,
                    "patientBloodGroup" to
                            reportData.patientBloodGroup,
                    "patientContact" to reportData.patientContact,
                    "patientAddress" to reportData.patientAddress,
                    "hospitalName" to reportData.hospitalName,
                    "hospitalId" to reportData.hospitalId,
                    "donorId" to request.donorId,
                    "reportGeneratedAt" to ServerValue.TIMESTAMP,
                    "pdfGenerated" to true,
                    "pdfBase64" to pdfBase64
                )

                val updates = hashMapOf<String, Any>(
                    "hospitalReport" to reportMap,
                    "reportStatus" to "Generated"
                )

                dbRef.child(request.id!!).updateChildren(updates)
                    .addOnSuccessListener {
                        dialog.dismiss()
                        showSuccessDialog(pdfFile)
                    }
                    .addOnFailureListener { e ->
                        dialog.dismiss()
                        Toast.makeText(
                            this, "Error: ${e.message}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
            } else {
                dialog.dismiss()
                Toast.makeText(
                    this, "PDF generation failed!",
                    Toast.LENGTH_LONG
                ).show()
            }
        } catch (e: Exception) {
            dialog.dismiss()
            Toast.makeText(
                this, "Error: ${e.message}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun showSuccessDialog(pdfFile: File) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Report Generated!")
            .setMessage("Now confirm if blood was donated or not.")
            .setPositiveButton("View PDF") { _, _ ->
                openPdf(pdfFile)
            }
            .setNeutralButton("Share") { _, _ ->
                sharePdf(pdfFile)
            }
            .setNegativeButton("Close", null)
            .show()
    }

    private fun openPdf(file: File) {
        try {
            val uri = FileProvider.getUriForFile(
                this, "${packageName}.provider", file
            )
            startActivity(Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/pdf")
                flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
            })
        } catch (e: Exception) {
            Toast.makeText(
                this, "No PDF viewer installed",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun sharePdf(file: File) {
        try {
            val uri = FileProvider.getUriForFile(
                this, "${packageName}.provider", file
            )
            startActivity(
                Intent.createChooser(
                    Intent(Intent.ACTION_SEND).apply {
                        type = "application/pdf"
                        putExtra(Intent.EXTRA_STREAM, uri)
                        flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
                    }, "Share Report"
                )
            )
        } catch (e: Exception) {
            Toast.makeText(
                this, "Cannot share",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    // ============= STATUS UPDATE =============

    private fun updateRequestStatus(requestId: String, status: String) {
        dbRef.child(requestId).child("status").setValue(status)
            .addOnSuccessListener {
                Toast.makeText(
                    this, "Status: $status",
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

    // ============= LIFECYCLE =============

    override fun onDestroy() {
        super.onDestroy()
        valueEventListener?.let {
            dbRef.removeEventListener(it)
        }
    }
}/*package com.example.blooddonationapp

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Base64
import android.util.Log
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import java.io.File

class DonationRequestsActivity : AppCompatActivity(),
    DonationRequestAdapter.OnDonationRequestListener {

    private lateinit var recyclerView: RecyclerView
    private lateinit var tvRequestCount: TextView
    private lateinit var llEmptyState: LinearLayout
    private lateinit var adapter: DonationRequestAdapter
    private val requestList = mutableListOf<DonationRequest>()
    private lateinit var dbRef: DatabaseReference
    private var currentHospitalId: String = ""
    private var currentHospitalName: String = ""
    private var valueEventListener: ValueEventListener? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_donation_requests)

        Log.d("DonationRequestsActivity", "onCreate STARTED")

        try {
            initializeViews()
            initializeFirebase()
            fetchHospitalDetails()
            fetchRequests()
        } catch (e: Exception) {
            Log.e("DonationRequestsActivity", "EXCEPTION: ${e.message}", e)
            Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun initializeViews() {
        recyclerView = findViewById(R.id.rvDonationRequests)
        tvRequestCount = findViewById(R.id.tvRequestCount)
        llEmptyState = findViewById(R.id.llEmptyState)
        recyclerView.layoutManager = LinearLayoutManager(this)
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
                    currentHospitalName = snapshot.child("name")
                        .getValue(String::class.java) ?: "Hospital"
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
                requestList, currentHospitalId, currentHospitalName, this
            )
            recyclerView.adapter = adapter
        }
    }

    // ============= FETCH REQUESTS =============

    private fun fetchRequests() {
        valueEventListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                requestList.clear()
                if (::adapter.isInitialized) adapter.notifyDataSetChanged()

                if (snapshot.childrenCount == 0L) {
                    updateEmptyState()
                    return
                }

                for (data in snapshot.children) {
                    try {
                        val donorId = data.child("donorId").value?.toString()
                        val status = data.child("status").value?.toString() ?: "Pending"
                        val timestamp = data.child("timestamp").value as? Long ?: 0
                        val requestId = data.key ?: ""
                        val reason = data.child("reason").value?.toString() ?: ""

                        val bloodGroup = data.child("bloodGroup").value?.toString()
                            ?: data.child("bloodgroup").value?.toString()
                            ?: data.child("blood_group").value?.toString()
                            ?: data.child("BloodGroup").value?.toString()
                            ?: ""

                        val reportStatus = data.child("reportStatus")
                            .value?.toString() ?: "None"
                        val donationStatus = data.child("donationStatus")
                            .value?.toString() ?: "None"

                        var reportData: Map<String, Any>? = null
                        if (data.hasChild("hospitalReport")) {
                            val map = mutableMapOf<String, Any>()
                            for (child in data.child("hospitalReport").children) {
                                child.value?.let { map[child.key!!] = it }
                            }
                            reportData = map
                        }

                        if (!donorId.isNullOrEmpty()) {
                            fetchDonorDetails(
                                donorId, requestId, status, timestamp,
                                reason, bloodGroup, reportStatus,
                                donationStatus, reportData
                            )
                        }
                    } catch (e: Exception) {
                        Log.e("DonationRequestsActivity", "Error: ${e.message}")
                    }
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(
                    this@DonationRequestsActivity,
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
        reason: String,
        bloodGroupFromRequest: String,
        reportStatus: String,
        donationStatus: String,
        reportData: Map<String, Any>?
    ) {
        FirebaseDatabase.getInstance()
            .reference.child("Users")
            .child(donorId)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(userSnapshot: DataSnapshot) {
                    try {
                        if (!userSnapshot.exists()) return

                        val name = userSnapshot.child("username").value?.toString()
                            ?: userSnapshot.child("name").value?.toString()
                            ?: userSnapshot.child("fullName").value?.toString()
                            ?: "Unknown"

                        val age = when (val ageVal = userSnapshot.child("age").value) {
                            is Long -> ageVal.toString()
                            is Int -> ageVal.toString()
                            is Double -> ageVal.toInt().toString()
                            is String -> ageVal
                            else -> "N/A"
                        }

                        val contact = userSnapshot.child("emergencyContact").value?.toString()
                            ?: userSnapshot.child("contact").value?.toString()
                            ?: userSnapshot.child("phone").value?.toString()
                            ?: userSnapshot.child("mobile").value?.toString()
                            ?: "N/A"

                        val address = userSnapshot.child("address").value?.toString()
                            ?: userSnapshot.child("location").value?.toString()
                            ?: "N/A"

                        // Get blood group from user profile if not in request
                        val finalBloodGroup = if (bloodGroupFromRequest.isNotEmpty()
                            && bloodGroupFromRequest != "N/A"
                        ) {
                            bloodGroupFromRequest
                        } else {
                            userSnapshot.child("bloodGroup").value?.toString()
                                ?: userSnapshot.child("bloodgroup").value?.toString()
                                ?: userSnapshot.child("blood_group").value?.toString()
                                ?: userSnapshot.child("BloodGroup").value?.toString()
                                ?: "N/A"
                        }

                        Log.d(
                            "DonationRequestsActivity",
                            "Donor: $name | BG: $finalBloodGroup | Age: $age"
                        )

                        val request = DonationRequest(
                            id = requestId,
                            donorId = donorId,
                            name = name,
                            bloodGroup = finalBloodGroup,
                            age = age,
                            contact = contact,
                            address = address,
                            status = status,
                            timestamp = timestamp,
                            hospitalId = currentHospitalId,
                            hospitalName = currentHospitalName,
                            reason = reason,
                            reportStatus = reportStatus,
                            donationStatus = donationStatus,
                            reportData = reportData
                        )

                        val idx = requestList.indexOfFirst { it.id == requestId }
                        if (idx >= 0) {
                            requestList[idx] = request
                            if (::adapter.isInitialized)
                                adapter.notifyItemChanged(idx)
                        } else {
                            requestList.add(request)
                            if (::adapter.isInitialized)
                                adapter.notifyItemInserted(requestList.size - 1)
                        }

                        updateEmptyState()

                    } catch (e: Exception) {
                        Log.e("DonationRequestsActivity", "Error: ${e.message}", e)
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    Log.e("DonationRequestsActivity", "Cancelled: ${error.message}")
                }
            })
    }

    private fun updateEmptyState() {
        if (requestList.isEmpty()) {
            llEmptyState.visibility = View.VISIBLE
            recyclerView.visibility = View.GONE
            tvRequestCount.text = "No requests"
        } else {
            llEmptyState.visibility = View.GONE
            recyclerView.visibility = View.VISIBLE
            tvRequestCount.text = "Requests: ${requestList.size}"
        }
    }

    // ============= STEP 1: APPROVE / DENY =============

    override fun onApproveClicked(request: DonationRequest) {
        Log.d("DonationRequestsActivity", "STEP 1: Approved ${request.name}")
        updateRequestStatus(request.id!!, "Approved")
    }

    override fun onDenyClicked(request: DonationRequest) {
        Log.d("DonationRequestsActivity", "STEP 1: Denied ${request.name}")
        updateRequestStatus(request.id!!, "Denied")
    }

    // ============= STEP 2: REPORT GENERATED =============

    override fun onReportGenerated(
        request: DonationRequest,
        reportData: HospitalReportData
    ) {
        Log.d("DonationRequestsActivity", "STEP 2: Report for ${request.name}")
        generateAndUploadReport(request, reportData)
    }

    // ============= STEP 3: DONATED / NOT DONATED =============

    override fun onBloodDonated(request: DonationRequest) {
        Log.d("DonationRequestsActivity", "STEP 3: Donated by ${request.name}")
        val updates = hashMapOf<String, Any>(
            "donationStatus" to "Donated",
            "donationConfirmedAt" to ServerValue.TIMESTAMP
        )
        dbRef.child(request.id!!).updateChildren(updates)
            .addOnSuccessListener {
                Toast.makeText(
                    this, "Blood Donation Confirmed!",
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

    override fun onBloodNotDonated(request: DonationRequest) {
        Log.d("DonationRequestsActivity", "STEP 3: Not Donated by ${request.name}")
        val updates = hashMapOf<String, Any>(
            "donationStatus" to "NotDonated",
            "donationConfirmedAt" to ServerValue.TIMESTAMP
        )
        dbRef.child(request.id!!).updateChildren(updates)
            .addOnSuccessListener {
                Toast.makeText(
                    this, "Marked as Not Donated",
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

    // Unused but required by interface
    override fun onUploadPdfClicked(request: DonationRequest) {}
    override fun onPdfSelected(request: DonationRequest, pdfUri: Uri) {}
    override fun onInterestedClicked(request: DonationRequest) {}

    // ============= GENERATE & SAVE REPORT =============

    private fun generateAndUploadReport(
        request: DonationRequest,
        reportData: HospitalReportData
    ) {
        val dialog = MaterialAlertDialogBuilder(this)
            .setTitle("Generating Report...")
            .setMessage("Creating PDF and saving...")
            .setCancelable(false)
            .show()

        try {
            val pdfFile = HospitalReportPdfGenerator
                .generatePdf(this, reportData)

            if (pdfFile != null && pdfFile.exists()
                && pdfFile.length() > 0
            ) {
                val pdfBytes = pdfFile.readBytes()
                val pdfBase64 = Base64.encodeToString(
                    pdfBytes, Base64.DEFAULT
                )

                val reportMap = hashMapOf<String, Any>(
                    "bloodPressure" to reportData.bloodPressure,
                    "hemoglobin" to reportData.hemoglobin,
                    "pulseRate" to reportData.pulseRate,
                    "weight" to reportData.weight,
                    "temperature" to reportData.temperature,
                    "bloodVolumeCollected" to
                            reportData.bloodVolumeCollected,
                    "notes" to reportData.notes,
                    "reason" to reportData.reason,
                    "patientName" to reportData.patientName,
                    "patientAge" to reportData.patientAge,
                    "patientBloodGroup" to
                            reportData.patientBloodGroup,
                    "patientContact" to reportData.patientContact,
                    "patientAddress" to reportData.patientAddress,
                    "hospitalName" to reportData.hospitalName,
                    "hospitalId" to reportData.hospitalId,
                    "donorId" to request.donorId,
                    "reportGeneratedAt" to ServerValue.TIMESTAMP,
                    "pdfGenerated" to true,
                    "pdfBase64" to pdfBase64
                )

                val updates = hashMapOf<String, Any>(
                    "hospitalReport" to reportMap,
                    "reportStatus" to "Generated"
                )

                dbRef.child(request.id!!).updateChildren(updates)
                    .addOnSuccessListener {
                        dialog.dismiss()
                        showSuccessDialog(pdfFile)
                    }
                    .addOnFailureListener { e ->
                        dialog.dismiss()
                        Toast.makeText(
                            this, "Error: ${e.message}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
            } else {
                dialog.dismiss()
                Toast.makeText(
                    this, "PDF generation failed!",
                    Toast.LENGTH_LONG
                ).show()
            }
        } catch (e: Exception) {
            dialog.dismiss()
            Toast.makeText(
                this, "Error: ${e.message}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun showSuccessDialog(pdfFile: File) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Report Generated!")
            .setMessage("Now confirm if blood was donated or not.")
            .setPositiveButton("View PDF") { _, _ ->
                openPdf(pdfFile)
            }
            .setNeutralButton("Share") { _, _ ->
                sharePdf(pdfFile)
            }
            .setNegativeButton("Close", null)
            .show()
    }

    private fun openPdf(file: File) {
        try {
            val uri = FileProvider.getUriForFile(
                this, "${packageName}.provider", file
            )
            startActivity(Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/pdf")
                flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
            })
        } catch (e: Exception) {
            Toast.makeText(
                this, "No PDF viewer installed",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun sharePdf(file: File) {
        try {
            val uri = FileProvider.getUriForFile(
                this, "${packageName}.provider", file
            )
            startActivity(
                Intent.createChooser(
                    Intent(Intent.ACTION_SEND).apply {
                        type = "application/pdf"
                        putExtra(Intent.EXTRA_STREAM, uri)
                        flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
                    }, "Share Report"
                )
            )
        } catch (e: Exception) {
            Toast.makeText(
                this, "Cannot share",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    // ============= STATUS UPDATE =============

    private fun updateRequestStatus(requestId: String, status: String) {
        dbRef.child(requestId).child("status").setValue(status)
            .addOnSuccessListener {
                Toast.makeText(
                    this, "Status: $status",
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

    // ============= LIFECYCLE =============

    override fun onDestroy() {
        super.onDestroy()
        valueEventListener?.let {
            dbRef.removeEventListener(it)
        }
    }
}// DonationRequestsActivity.kt
/*package com.example.blooddonationapp

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Base64
import android.util.Log
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import java.io.File

class DonationRequestsActivity : AppCompatActivity(),
    DonationRequestAdapter.OnDonationRequestListener {

    private lateinit var recyclerView: RecyclerView
    private lateinit var tvRequestCount: TextView
    private lateinit var llEmptyState: LinearLayout
    private lateinit var adapter: DonationRequestAdapter
    private val requestList = mutableListOf<DonationRequest>()
    private lateinit var dbRef: DatabaseReference
    private var currentHospitalId: String = ""
    private var currentHospitalName: String = ""
    private var valueEventListener: ValueEventListener? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_donation_requests)

        Log.d("DonationRequestsActivity", "========== onCreate STARTED ==========")

        try {
            initializeViews()
            initializeFirebase()
            fetchHospitalDetails()
            fetchRequests()
        } catch (e: Exception) {
            Log.e("DonationRequestsActivity", "EXCEPTION: ${e.message}", e)
            Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun initializeViews() {
        recyclerView = findViewById(R.id.rvDonationRequests)
        tvRequestCount = findViewById(R.id.tvRequestCount)
        llEmptyState = findViewById(R.id.llEmptyState)
        recyclerView.layoutManager = LinearLayoutManager(this)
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
                    currentHospitalName = snapshot.child("name")
                        .getValue(String::class.java) ?: "Hospital"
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
                requestList, currentHospitalId, currentHospitalName, this
            )
            recyclerView.adapter = adapter
        }
    }

    // ============= FETCH REQUESTS WITH REPORT DATA =============

    private fun fetchRequests() {
        valueEventListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                requestList.clear()
                if (::adapter.isInitialized) adapter.notifyDataSetChanged()

                if (snapshot.childrenCount == 0L) {
                    updateEmptyState()
                    return
                }

                for (data in snapshot.children) {
                    try {
                        val donorId = data.child("donorId").value?.toString()
                        val status = data.child("status").value?.toString() ?: "Pending"
                        val timestamp = data.child("timestamp").value as? Long ?: 0
                        val requestId = data.key ?: ""
                        val reason = data.child("reason").value?.toString() ?: ""
                        val bloodGroup = data.child("bloodGroup").value?.toString() ?: "N/A"

                        // NEW: Read report and donation status
                        val reportStatus = data.child("reportStatus")
                            .value?.toString() ?: "None"
                        val donationStatus = data.child("donationStatus")
                            .value?.toString() ?: "None"

                        // NEW: Read saved report data
                        var reportData: Map<String, Any>? = null
                        if (data.hasChild("hospitalReport")) {
                            val reportSnap = data.child("hospitalReport")
                            val map = mutableMapOf<String, Any>()
                            for (child in reportSnap.children) {
                                child.value?.let { map[child.key!!] = it }
                            }
                            reportData = map
                        }

                        if (!donorId.isNullOrEmpty()) {
                            fetchDonorDetails(
                                donorId, requestId, status, timestamp,
                                reason, bloodGroup, reportStatus,
                                donationStatus, reportData
                            )
                        }
                    } catch (e: Exception) {
                        Log.e("DonationRequestsActivity", "Error: ${e.message}")
                    }
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(
                    this@DonationRequestsActivity,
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
        reason: String,
        bloodGroup: String,
        reportStatus: String,
        donationStatus: String,
        reportData: Map<String, Any>?
    ) {
        FirebaseDatabase.getInstance()
            .reference.child("Users")
            .child(donorId)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(userSnapshot: DataSnapshot) {
                    try {
                        if (!userSnapshot.exists()) return

                        val name = userSnapshot.child("username").value?.toString()
                            ?: userSnapshot.child("name").value?.toString()
                            ?: "Unknown"

                        val age = when (val ageVal = userSnapshot.child("age").value) {
                            is Long -> ageVal.toString()
                            is Int -> ageVal.toString()
                            is Double -> ageVal.toInt().toString()
                            is String -> ageVal
                            else -> "N/A"
                        }

                        val contact = userSnapshot.child("emergencyContact")
                            .value?.toString()
                            ?: userSnapshot.child("contact").value?.toString()
                            ?: "N/A"

                        val address = userSnapshot.child("address")
                            .value?.toString() ?: "N/A"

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
                            reason = reason,
                            reportStatus = reportStatus,
                            donationStatus = donationStatus,
                            reportData = reportData
                        )

                        val existingIndex = requestList.indexOfFirst {
                            it.id == requestId
                        }
                        if (existingIndex >= 0) {
                            requestList[existingIndex] = request
                            if (::adapter.isInitialized)
                                adapter.notifyItemChanged(existingIndex)
                        } else {
                            requestList.add(request)
                            if (::adapter.isInitialized)
                                adapter.notifyItemInserted(requestList.size - 1)
                        }

                        updateEmptyState()

                    } catch (e: Exception) {
                        Log.e("DonationRequestsActivity", "Error: ${e.message}", e)
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    Log.e("DonationRequestsActivity", "Cancelled: ${error.message}")
                }
            })
    }

    private fun updateEmptyState() {
        if (requestList.isEmpty()) {
            llEmptyState.visibility = View.VISIBLE
            recyclerView.visibility = View.GONE
            tvRequestCount.text = "No requests"
        } else {
            llEmptyState.visibility = View.GONE
            recyclerView.visibility = View.VISIBLE
            tvRequestCount.text = "Requests: ${requestList.size}"
        }
    }

    // ============= STEP 1: APPROVE / DENY =============

    override fun onApproveClicked(request: DonationRequest) {
        Log.d("DonationRequestsActivity", "STEP 1: Approved ${request.name}")
        updateRequestStatus(request.id!!, "Approved")
    }

    override fun onDenyClicked(request: DonationRequest) {
        Log.d("DonationRequestsActivity", "STEP 1: Denied ${request.name}")
        updateRequestStatus(request.id!!, "Denied")
    }

    // ============= STEP 2: REPORT GENERATED =============

    override fun onReportGenerated(
        request: DonationRequest,
        reportData: HospitalReportData
    ) {
        Log.d("DonationRequestsActivity", "STEP 2: Report for ${request.name}")
        generateAndUploadReport(request, reportData)
    }

    // ============= STEP 3: BLOOD DONATED / NOT DONATED =============

    override fun onBloodDonated(request: DonationRequest) {
        Log.d("DonationRequestsActivity", "STEP 3: Blood Donated by ${request.name}")

        val updates = hashMapOf<String, Any>(
            "donationStatus" to "Donated",
            "donationConfirmedAt" to ServerValue.TIMESTAMP
        )

        dbRef.child(request.id!!).updateChildren(updates)
            .addOnSuccessListener {
                Toast.makeText(
                    this,
                    "✅ Blood Donation Confirmed!",
                    Toast.LENGTH_SHORT
                ).show()
            }
            .addOnFailureListener { e ->
                Toast.makeText(
                    this,
                    "❌ Error: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }

    override fun onBloodNotDonated(request: DonationRequest) {
        Log.d("DonationRequestsActivity", "STEP 3: Not Donated by ${request.name}")

        val updates = hashMapOf<String, Any>(
            "donationStatus" to "NotDonated",
            "donationConfirmedAt" to ServerValue.TIMESTAMP
        )

        dbRef.child(request.id!!).updateChildren(updates)
            .addOnSuccessListener {
                Toast.makeText(
                    this,
                    "❌ Marked as Not Donated",
                    Toast.LENGTH_SHORT
                ).show()
            }
            .addOnFailureListener { e ->
                Toast.makeText(
                    this,
                    "❌ Error: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }

    // Unused but required by interface
    override fun onUploadPdfClicked(request: DonationRequest) {}
    override fun onPdfSelected(request: DonationRequest, pdfUri: Uri) {}
    override fun onInterestedClicked(request: DonationRequest) {}

    // ============= GENERATE & SAVE REPORT =============

    private fun generateAndUploadReport(
        request: DonationRequest,
        reportData: HospitalReportData
    ) {
        val dialog = MaterialAlertDialogBuilder(this)
            .setTitle("Generating Report...")
            .setMessage("Creating PDF and saving...")
            .setCancelable(false)
            .show()

        try {
            val pdfFile = HospitalReportPdfGenerator.generatePdf(this, reportData)

            if (pdfFile != null && pdfFile.exists() && pdfFile.length() > 0) {
                val pdfBytes = pdfFile.readBytes()
                val pdfBase64 = Base64.encodeToString(pdfBytes, Base64.DEFAULT)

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

                // Save report AND update reportStatus together
                val updates = hashMapOf<String, Any>(
                    "hospitalReport" to reportMap,
                    "reportStatus" to "Generated"
                )

                dbRef.child(request.id!!).updateChildren(updates)
                    .addOnSuccessListener {
                        dialog.dismiss()
                        Log.d("PDF_DEBUG", "✅ Report saved!")
                        showSuccessDialog(pdfFile)
                    }
                    .addOnFailureListener { e ->
                        dialog.dismiss()
                        Toast.makeText(
                            this,
                            "❌ Error: ${e.message}",
                            Toast.LENGTH_LONG
                        ).show()
                    }

            } else {
                dialog.dismiss()
                Toast.makeText(this, "❌ PDF generation failed!", Toast.LENGTH_LONG).show()
            }

        } catch (e: Exception) {
            dialog.dismiss()
            Toast.makeText(this, "❌ Error: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun showSuccessDialog(pdfFile: File) {
        MaterialAlertDialogBuilder(this)
            .setTitle("✅ Report Generated!")
            .setMessage(
                "Medical report saved.\n\n" +
                        "Now confirm if blood was donated or not."
            )
            .setPositiveButton("View PDF") { _, _ -> openPdf(pdfFile) }
            .setNeutralButton("Share") { _, _ -> sharePdf(pdfFile) }
            .setNegativeButton("Close", null)
            .show()
    }

    private fun openPdf(file: File) {
        try {
            val uri = FileProvider.getUriForFile(
                this, "${packageName}.provider", file
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/pdf")
                flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
            }
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(this, "No PDF viewer installed", Toast.LENGTH_SHORT).show()
        }
    }

    private fun sharePdf(file: File) {
        try {
            val uri = FileProvider.getUriForFile(
                this, "${packageName}.provider", file
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
            }
            startActivity(Intent.createChooser(intent, "Share Report"))
        } catch (e: Exception) {
            Toast.makeText(this, "Unable to share", Toast.LENGTH_SHORT).show()
        }
    }

    // ============= STATUS UPDATE =============

    private fun updateRequestStatus(requestId: String, status: String) {
        dbRef.child(requestId).child("status").setValue(status)
            .addOnSuccessListener {
                Toast.makeText(
                    this,
                    "Status: $status",
                    Toast.LENGTH_SHORT
                ).show()
            }
            .addOnFailureListener { e ->
                Toast.makeText(
                    this,
                    "❌ Error: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }

    // ============= LIFECYCLE =============

    override fun onDestroy() {
        super.onDestroy()
        valueEventListener?.let { dbRef.removeEventListener(it) }
    }
}/*package com.example.blooddonationapp

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Base64
import android.util.Log
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import java.io.File

class DonationRequestsActivity : AppCompatActivity(),
    DonationRequestAdapter.OnDonationRequestListener {

    private lateinit var recyclerView: RecyclerView
    private lateinit var tvRequestCount: TextView
    private lateinit var llEmptyState: LinearLayout
    private lateinit var adapter: DonationRequestAdapter
    private val requestList = mutableListOf<DonationRequest>()
    private lateinit var dbRef: DatabaseReference
    private var currentHospitalId: String = ""
    private var currentHospitalName: String = ""
    private var valueEventListener: ValueEventListener? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_donation_requests)

        Log.d("DonationRequestsActivity", "========== onCreate STARTED ==========")

        try {
            initializeViews()
            initializeFirebase()
            fetchHospitalDetails()
            fetchRequests()
            Log.d("DonationRequestsActivity", "========== onCreate COMPLETED ==========")
        } catch (e: Exception) {
            Log.e("DonationRequestsActivity", "EXCEPTION in onCreate: ${e.message}", e)
            Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun initializeViews() {
        recyclerView = findViewById(R.id.rvDonationRequests)
        tvRequestCount = findViewById(R.id.tvRequestCount)
        llEmptyState = findViewById(R.id.llEmptyState)

        recyclerView.layoutManager = LinearLayoutManager(this)
        Log.d("DonationRequestsActivity", "Views initialized")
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
        Log.d("DonationRequestsActivity", "Firebase initialized with ID: $currentHospitalId")
    }

    private fun fetchHospitalDetails() {
        FirebaseDatabase.getInstance()
            .reference.child("Hospitals")
            .child(currentHospitalId)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    currentHospitalName = snapshot.child("name").getValue(String::class.java)
                        ?: "Hospital"
                    Log.d("DonationRequestsActivity", "Hospital name: $currentHospitalName")
                    setupAdapter()
                }

                override fun onCancelled(error: DatabaseError) {
                    Log.e("DonationRequestsActivity", "Hospital fetch error: ${error.message}")
                    currentHospitalName = "Hospital"
                    setupAdapter()
                }
            })
    }

    private fun setupAdapter() {
        if (!::adapter.isInitialized) {
            adapter = DonationRequestAdapter(
                requestList,
                currentHospitalId,
                currentHospitalName,
                this
            )
            recyclerView.adapter = adapter
            Log.d("DonationRequestsActivity", "Adapter set to RecyclerView")
        }
    }

    private fun fetchRequests() {
        Log.d("DonationRequestsActivity", "====== FETCHING REQUESTS ======")

        valueEventListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                Log.d("DonationRequestsActivity", "onDataChange called, children: ${snapshot.childrenCount}")

                requestList.clear()
                if (::adapter.isInitialized) {
                    adapter.notifyDataSetChanged()
                }

                if (snapshot.childrenCount == 0L) {
                    Log.w("DonationRequestsActivity", "No requests found")
                    updateEmptyState()
                    return
                }

                for (data in snapshot.children) {
                    try {
                        val donorId = data.child("donorId").value?.toString()
                        val status = data.child("status").value?.toString() ?: "Pending"
                        val timestamp = data.child("timestamp").value as? Long ?: 0
                        val requestId = data.key ?: ""
                        val reason = data.child("reason").value?.toString() ?: ""
                        val bloodGroup = data.child("bloodGroup").value?.toString() ?: "N/A"

                        Log.d("DonationRequestsActivity", "Found request: $requestId | Donor: $donorId | BG: $bloodGroup")

                        if (!donorId.isNullOrEmpty()) {
                            fetchDonorDetails(donorId, requestId, status, timestamp, reason, bloodGroup)
                        }
                    } catch (e: Exception) {
                        Log.e("DonationRequestsActivity", "Error: ${e.message}")
                    }
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("DonationRequestsActivity", "Fetch cancelled: ${error.message}")
                Toast.makeText(
                    this@DonationRequestsActivity,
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
        reason: String,
        bloodGroup: String
    ) {
        FirebaseDatabase.getInstance()
            .reference.child("Users")
            .child(donorId)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(userSnapshot: DataSnapshot) {
                    try {
                        if (!userSnapshot.exists()) {
                            Log.w("DonationRequestsActivity", "User not found: $donorId")
                            return
                        }

                        val name = userSnapshot.child("username").value?.toString()
                            ?: userSnapshot.child("name").value?.toString()
                            ?: "Unknown"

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

                        val existingIndex = requestList.indexOfFirst { it.id == requestId }
                        if (existingIndex >= 0) {
                            requestList[existingIndex] = request
                            if (::adapter.isInitialized) {
                                adapter.notifyItemChanged(existingIndex)
                            }
                            Log.d("DonationRequestsActivity", "Updated request at index: $existingIndex")
                        } else {
                            requestList.add(request)
                            if (::adapter.isInitialized) {
                                adapter.notifyItemInserted(requestList.size - 1)
                            }
                            Log.d("DonationRequestsActivity", "Added new request at index: ${requestList.size - 1}")
                        }

                        updateEmptyState()

                    } catch (e: Exception) {
                        Log.e("DonationRequestsActivity", "Error: ${e.message}", e)
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    Log.e("DonationRequestsActivity", "Cancelled: ${error.message}")
                }
            })
    }

    private fun updateEmptyState() {
        if (requestList.isEmpty()) {
            llEmptyState.visibility = View.VISIBLE
            recyclerView.visibility = View.GONE
            tvRequestCount.text = "No requests"
            Log.d("DonationRequestsActivity", "Showing empty state")
        } else {
            llEmptyState.visibility = View.GONE
            recyclerView.visibility = View.VISIBLE
            tvRequestCount.text = "Requests: ${requestList.size}"
            Log.d("DonationRequestsActivity", "Showing ${requestList.size} requests")
        }
    }

    // ============= INTERFACE IMPLEMENTATIONS =============

    override fun onApproveClicked(request: DonationRequest) {
        Log.d("DonationRequestsActivity", "✅ APPROVE CLICKED: ${request.name}")
        updateRequestStatus(request.id!!, "Approved")
    }

    override fun onDenyClicked(request: DonationRequest) {
        Log.d("DonationRequestsActivity", "❌ DENY CLICKED: ${request.name}")
        updateRequestStatus(request.id!!, "Denied")
    }

    override fun onUploadPdfClicked(request: DonationRequest) {
        Log.d("DonationRequestsActivity", "onUploadPdfClicked: ${request.name}")
    }

    override fun onReportGenerated(
        request: DonationRequest,
        reportData: HospitalReportData
    ) {
        Log.d("DonationRequestsActivity", "📄 REPORT GENERATED: ${reportData.patientName}")
        generateAndUploadReport(request, reportData)
    }

    override fun onPdfSelected(request: DonationRequest, pdfUri: Uri) {
        Log.d("DonationRequestsActivity", "onPdfSelected: ${request.name}")
    }

    override fun onInterestedClicked(request: DonationRequest) {
        Log.d("DonationRequestsActivity", "onInterestedClicked: ${request.name}")
    }

    // ============= GENERATE & SAVE REPORT =============

    private fun generateAndUploadReport(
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
            val pdfFile = HospitalReportPdfGenerator.generatePdf(this, reportData)

            if (pdfFile != null && pdfFile.exists() && pdfFile.length() > 0) {
                Log.d("PDF_DEBUG", "✅ PDF created, size: ${pdfFile.length()} bytes")

                val pdfBytes = pdfFile.readBytes()
                val pdfBase64 = Base64.encodeToString(pdfBytes, Base64.DEFAULT)

                Log.d("PDF_DEBUG", "✅ Base64 encoded, length: ${pdfBase64.length}")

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

                dbRef.child(request.id!!)
                    .child("hospitalReport")
                    .setValue(reportMap)
                    .addOnSuccessListener {
                        dialog.dismiss()
                        Log.d("PDF_DEBUG", "✅ Report successfully saved to Firebase!")
                        showSuccessDialog(pdfFile)
                    }
                    .addOnFailureListener { e ->
                        dialog.dismiss()
                        Log.e("PDF_DEBUG", "❌ Save failed: ${e.message}")
                        Toast.makeText(
                            this,
                            "❌ Error saving to database: ${e.message}",
                            Toast.LENGTH_LONG
                        ).show()
                    }

            } else {
                dialog.dismiss()
                Toast.makeText(this, "❌ PDF generation failed!", Toast.LENGTH_LONG).show()
                Log.e("PDF_DEBUG", "PDF file is null or empty")
            }

        } catch (e: Exception) {
            dialog.dismiss()
            Log.e("PDF_DEBUG", "❌ Exception: ${e.message}", e)
            Toast.makeText(this, "❌ Error: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun showSuccessDialog(pdfFile: File) {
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

    // ============= UPDATE STATUS =============

    private fun updateRequestStatus(requestId: String, status: String) {
        dbRef.child(requestId).child("status").setValue(status)
            .addOnSuccessListener {
                Toast.makeText(this, "✅ Status updated to $status", Toast.LENGTH_SHORT).show()
                Log.d("DonationRequestsActivity", "Status updated: $status")
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "❌ Error: ${e.message}", Toast.LENGTH_SHORT).show()
                Log.e("DonationRequestsActivity", "Error updating status: ${e.message}")
            }
    }

    // ============= LIFECYCLE =============

    override fun onDestroy() {
        super.onDestroy()
        valueEventListener?.let {
            dbRef.removeEventListener(it)
            Log.d("DonationRequestsActivity", "Listener removed")
        }
    }
}/*package com.example.blooddonationapp

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Base64
import android.util.Log
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import java.io.File

class DonationRequestsActivity : AppCompatActivity(),
    DonationRequestAdapter.OnDonationRequestListener {

    private lateinit var recyclerView: RecyclerView
    private lateinit var tvRequestCount: TextView
    private lateinit var llEmptyState: LinearLayout
    private lateinit var adapter: DonationRequestAdapter
    private val requestList = mutableListOf<DonationRequest>()
    private lateinit var dbRef: DatabaseReference
    private var currentHospitalId: String = ""
    private var currentHospitalName: String = ""
    private var valueEventListener: ValueEventListener? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_donation_requests)

        Log.d("DonationRequestActivity", "========== onCreate STARTED ==========")

        try {
            initializeViews()
            initializeFirebase()
            fetchHospitalDetails()
            fetchRequests()
            Log.d("DonationRequestActivity", "========== onCreate COMPLETED ==========")
        } catch (e: Exception) {
            Log.e("DonationRequestActivity", "EXCEPTION in onCreate: ${e.message}", e)
            Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun initializeViews() {
        recyclerView = findViewById(R.id.rvDonationRequests)
        tvRequestCount = findViewById(R.id.tvRequestCount)
        llEmptyState = findViewById(R.id.llEmptyState)

        recyclerView.layoutManager = LinearLayoutManager(this)
        Log.d("DonationRequestActivity", "Views initialized")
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
        Log.d("DonationRequestActivity", "Firebase initialized with ID: $currentHospitalId")
    }

    private fun fetchHospitalDetails() {
        FirebaseDatabase.getInstance()
            .reference.child("Hospitals")
            .child(currentHospitalId)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    currentHospitalName = snapshot.child("name").getValue(String::class.java)
                        ?: "Hospital"
                    Log.d("DonationRequestActivity", "Hospital name: $currentHospitalName")
                    setupAdapter()
                }

                override fun onCancelled(error: DatabaseError) {
                    Log.e("DonationRequestActivity", "Hospital fetch error: ${error.message}")
                    currentHospitalName = "Hospital"
                    setupAdapter()
                }
            })
    }

    private fun setupAdapter() {
        if (!::adapter.isInitialized) {
            adapter = DonationRequestAdapter(
                requestList,
                currentHospitalId,
                currentHospitalName,
                this
            )
            recyclerView.adapter = adapter
            Log.d("DonationRequestActivity", "Adapter set to RecyclerView")
        }
    }

    private fun fetchRequests() {
        Log.d("DonationRequestActivity", "====== FETCHING REQUESTS ======")

        valueEventListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                Log.d("DonationRequestActivity", "onDataChange called, children: ${snapshot.childrenCount}")

                requestList.clear()
                if (::adapter.isInitialized) {
                    adapter.notifyDataSetChanged()
                }

                if (snapshot.childrenCount == 0L) {
                    Log.w("DonationRequestActivity", "No requests found")
                    updateEmptyState()
                    return
                }

                for (data in snapshot.children) {
                    try {
                        val donorId = data.child("donorId").value?.toString()
                        val status = data.child("status").value?.toString() ?: "Pending"
                        val timestamp = data.child("timestamp").value as? Long ?: 0
                        val requestId = data.key ?: ""
                        val reason = data.child("reason").value?.toString() ?: ""
                        val bloodGroup = data.child("bloodGroup").value?.toString() ?: "N/A"

                        Log.d("DonationRequestActivity", "Found request: $requestId | Donor: $donorId | BG: $bloodGroup")

                        if (!donorId.isNullOrEmpty()) {
                            fetchDonorDetails(donorId, requestId, status, timestamp, reason, bloodGroup)
                        }
                    } catch (e: Exception) {
                        Log.e("DonationRequestActivity", "Error: ${e.message}")
                    }
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("DonationRequestActivity", "Fetch cancelled: ${error.message}")
                Toast.makeText(
                    this@DonationRequestsActivity,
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
        reason: String,
        bloodGroup: String
    ) {
        FirebaseDatabase.getInstance()
            .reference.child("Users")
            .child(donorId)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(userSnapshot: DataSnapshot) {
                    try {
                        if (!userSnapshot.exists()) {
                            Log.w("DonationRequestActivity", "User not found: $donorId")
                            return
                        }

                        val name = userSnapshot.child("username").value?.toString()
                            ?: userSnapshot.child("name").value?.toString()
                            ?: "Unknown"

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

                        val existingIndex = requestList.indexOfFirst { it.id == requestId }
                        if (existingIndex >= 0) {
                            requestList[existingIndex] = request
                            if (::adapter.isInitialized) {
                                adapter.notifyItemChanged(existingIndex)
                            }
                            Log.d("DonationRequestActivity", "Updated request at index: $existingIndex")
                        } else {
                            requestList.add(request)
                            if (::adapter.isInitialized) {
                                adapter.notifyItemInserted(requestList.size - 1)
                            }
                            Log.d("DonationRequestActivity", "Added new request at index: ${requestList.size - 1}")
                        }

                        updateEmptyState()

                    } catch (e: Exception) {
                        Log.e("DonationRequestActivity", "Error: ${e.message}", e)
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    Log.e("DonationRequestActivity", "Cancelled: ${error.message}")
                }
            })
    }

    private fun updateEmptyState() {
        if (requestList.isEmpty()) {
            llEmptyState.visibility = View.VISIBLE
            recyclerView.visibility = View.GONE
            tvRequestCount.text = "No requests"
            Log.d("DonationRequestActivity", "Showing empty state")
        } else {
            llEmptyState.visibility = View.GONE
            recyclerView.visibility = View.VISIBLE
            tvRequestCount.text = "Requests: ${requestList.size}"
            Log.d("DonationRequestActivity", "Showing ${requestList.size} requests")
        }
    }

    // ✅ IMPLEMENT ALL INTERFACE METHODS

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
        Toast.makeText(this, "Use Generate PDF button", Toast.LENGTH_SHORT).show()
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
    }

    override fun onInterestedClicked(request: DonationRequest) {
        Log.d("DonationRequestActivity", "onInterestedClicked: ${request.name}")
        Toast.makeText(this, "Donor ${request.name} is interested", Toast.LENGTH_SHORT).show()
    }

    // ✅ REPORT GENERATION

    private fun generateAndUploadReport(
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
            val pdfFile = HospitalReportPdfGenerator.generatePdf(this, reportData)

            if (pdfFile != null && pdfFile.exists() && pdfFile.length() > 0) {
                Log.d("PDF_DEBUG", "PDF created, size: ${pdfFile.length()} bytes")

                val pdfBytes = pdfFile.readBytes()
                val pdfBase64 = Base64.encodeToString(pdfBytes, Base64.DEFAULT)

                Log.d("PDF_DEBUG", "Base64 encoded, length: ${pdfBase64.length}")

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

                dbRef.child(request.id!!)
                    .child("hospitalReport")
                    .setValue(reportMap)
                    .addOnSuccessListener {
                        dialog.dismiss()
                        Log.d("PDF_DEBUG", "Report successfully saved!")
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

    private fun updateRequestStatus(requestId: String, status: String) {
        dbRef.child(requestId).child("status").setValue(status)
            .addOnSuccessListener {
                Toast.makeText(this, "✅ Status updated to $status", Toast.LENGTH_SHORT).show()
                Log.d("DonationRequestActivity", "Status updated: $status")
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                Log.e("DonationRequestActivity", "Error updating status: ${e.message}")
            }
    }

    override fun onDestroy() {
        super.onDestroy()
        valueEventListener?.let {
            dbRef.removeEventListener(it)
            Log.d("DonationRequestActivity", "Listener removed")
        }
    }
}*/