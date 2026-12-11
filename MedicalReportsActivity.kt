package com.example.blooddonationapp


import android.content.Intent
import android.os.Bundle
import android.util.Base64
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import java.io.File
import java.io.FileOutputStream

class MedicalReportsActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private val reportList = mutableListOf<MedicalReport>()
    private lateinit var adapter: MedicalReportAdapter
    private lateinit var tvNoReports: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_medical_reports)

        recyclerView = findViewById(R.id.rvMedicalReports)
        tvNoReports = findViewById(R.id.tvNoReports)
        recyclerView.layoutManager = LinearLayoutManager(this)

        adapter = MedicalReportAdapter(reportList) { report ->
            openReportPdf(report)
        }
        recyclerView.adapter = adapter

        loadReports()
    }

    private fun loadReports() {
        val currentUserId = FirebaseAuth.getInstance().currentUser?.uid

        if (currentUserId == null) {
            Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show()
            return
        }

        FirebaseDatabase.getInstance()
            .getReference("DonationRequests")
            .orderByChild("donorId")
            .equalTo(currentUserId)
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    reportList.clear()

                    for (data in snapshot.children) {
                        val reportData = data.child("hospitalReport")

                        if (reportData.exists() && reportData.child("pdfGenerated").value == true) {
                            val report = MedicalReport(
                                requestId = data.key ?: "",
                                donorId = currentUserId,
                                patientName = reportData.child("patientName").value?.toString() ?: "",
                                patientAge = reportData.child("patientAge").value?.toString() ?: "",
                                patientBloodGroup = reportData.child("patientBloodGroup").value?.toString() ?: "",
                                patientContact = reportData.child("patientContact").value?.toString() ?: "",
                                patientAddress = reportData.child("patientAddress").value?.toString() ?: "",
                                hospitalName = reportData.child("hospitalName").value?.toString() ?: "",
                                bloodPressure = reportData.child("bloodPressure").value?.toString() ?: "",
                                hemoglobin = reportData.child("hemoglobin").value?.toString() ?: "",
                                pulseRate = reportData.child("pulseRate").value?.toString() ?: "",
                                weight = reportData.child("weight").value?.toString() ?: "",
                                temperature = reportData.child("temperature").value?.toString() ?: "",
                                bloodVolumeCollected = reportData.child("bloodVolumeCollected").value?.toString() ?: "",
                                notes = reportData.child("notes").value?.toString() ?: "",
                                reason = reportData.child("reason").value?.toString() ?: "",
                                pdfBase64 = reportData.child("pdfBase64").value?.toString() ?: "",
                                reportDate = reportData.child("reportGeneratedAt").value as? Long ?: 0L
                            )
                            reportList.add(report)
                        }
                    }

                    adapter.notifyDataSetChanged()

                    if (reportList.isEmpty()) {
                        tvNoReports.visibility = View.VISIBLE
                        recyclerView.visibility = View.GONE
                    } else {
                        tvNoReports.visibility = View.GONE
                        recyclerView.visibility = View.VISIBLE
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    Toast.makeText(this@MedicalReportsActivity, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
                }
            })
    }

    private fun openReportPdf(report: MedicalReport) {
        if (report.pdfBase64.isEmpty()) {
            Toast.makeText(this, "PDF not available", Toast.LENGTH_SHORT).show()
            return
        }

        try {
            val pdfBytes = Base64.decode(report.pdfBase64, Base64.DEFAULT)
            val pdfFile = File(cacheDir, "report_${report.requestId}.pdf")
            FileOutputStream(pdfFile).use { it.write(pdfBytes) }

            val uri = FileProvider.getUriForFile(this, "${packageName}.provider", pdfFile)
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/pdf")
                flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
            }
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(this, "Cannot open PDF: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
}