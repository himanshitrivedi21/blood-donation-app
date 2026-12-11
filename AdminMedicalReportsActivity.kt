package com.example.blooddonationapp


import android.content.Intent
import android.os.Bundle
import android.util.Base64
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.firebase.database.*
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AdminMedicalReportsActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var tvNoReports: TextView
    private val reportList = mutableListOf<MedicalReport>()
    private lateinit var adapter: AdminReportAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_medical_reports)

        recyclerView = findViewById(R.id.rvAdminReports)
        tvNoReports = findViewById(R.id.tvNoAdminReports)
        recyclerView.layoutManager = LinearLayoutManager(this)

        adapter = AdminReportAdapter(reportList) { report ->
            openReportPdf(report)
        }
        recyclerView.adapter = adapter

        loadAllReports()
    }

    private fun loadAllReports() {
        FirebaseDatabase.getInstance()
            .getReference("DonationRequests")
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    reportList.clear()

                    for (data in snapshot.children) {
                        val reportData = data.child("hospitalReport")

                        if (reportData.exists() && reportData.child("pdfGenerated").value == true) {

                            val donorId = data.child("donorId").value?.toString() ?: ""

                            val report = MedicalReport(
                                requestId = data.key ?: "",
                                donorId = donorId,
                                patientName = reportData.child("patientName").value?.toString() ?: "Unknown",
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
                    Toast.makeText(this@AdminMedicalReportsActivity, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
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