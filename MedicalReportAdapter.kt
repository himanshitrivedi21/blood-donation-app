package com.example.blooddonationapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import java.text.SimpleDateFormat
import java.util.*

class MedicalReportAdapter(
    private val reports: List<MedicalReport>,
    private val onViewPdf: (MedicalReport) -> Unit
) : RecyclerView.Adapter<MedicalReportAdapter.ReportViewHolder>() {

    inner class ReportViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvHospitalName: TextView = itemView.findViewById(R.id.tvReportHospital)
        val tvPatientName: TextView = itemView.findViewById(R.id.tvReportPatientName)
        val tvPatientAge: TextView = itemView.findViewById(R.id.tvReportPatientAge)
        val tvBloodGroup: TextView = itemView.findViewById(R.id.tvReportBloodGroup)
        val tvContact: TextView = itemView.findViewById(R.id.tvReportContact)
        val tvAddress: TextView = itemView.findViewById(R.id.tvReportAddress)
        val tvBP: TextView = itemView.findViewById(R.id.tvReportBP)
        val tvHemoglobin: TextView = itemView.findViewById(R.id.tvReportHemoglobin)
        val tvPulse: TextView = itemView.findViewById(R.id.tvReportPulse)
        val tvWeight: TextView = itemView.findViewById(R.id.tvReportWeight)
        val tvTemp: TextView = itemView.findViewById(R.id.tvReportTemp)
        val tvBloodVolume: TextView = itemView.findViewById(R.id.tvReportBloodVolume)
        val tvDate: TextView = itemView.findViewById(R.id.tvReportDate)
        val tvNotes: TextView = itemView.findViewById(R.id.tvReportNotes)
        val btnViewPdf: MaterialButton = itemView.findViewById(R.id.btnViewReportPdf)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReportViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_medical_report, parent, false)
        return ReportViewHolder(view)
    }

    override fun onBindViewHolder(holder: ReportViewHolder, position: Int) {
        val report = reports[position]

        holder.tvHospitalName.text = "🏥 ${report.hospitalName}"
        holder.tvPatientName.text = "👤 Patient: ${report.patientName}"
        holder.tvPatientAge.text = "📅 Age: ${report.patientAge}"
        holder.tvBloodGroup.text = "🩸 Blood Group: ${report.patientBloodGroup}"
        holder.tvContact.text = "📱 Contact: ${report.patientContact}"
        holder.tvAddress.text = "📍 Address: ${report.patientAddress}"
        holder.tvBP.text = "💓 BP: ${report.bloodPressure} mmHg"
        holder.tvHemoglobin.text = "🧬 Hemoglobin: ${report.hemoglobin} g/dL"
        holder.tvPulse.text = "💗 Pulse: ${report.pulseRate} bpm"
        holder.tvWeight.text = "⚖️ Weight: ${report.weight} kg"
        holder.tvTemp.text = "🌡️ Temperature: ${report.temperature}°F"
        holder.tvBloodVolume.text = "🩸 Volume: ${report.bloodVolumeCollected} ml"

        if (report.reportDate > 0) {
            val dateFormat = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
            holder.tvDate.text = "📅 Date: ${dateFormat.format(Date(report.reportDate))}"
        } else {
            holder.tvDate.text = "📅 Date: N/A"
        }

        if (report.notes.isNotEmpty()) {
            holder.tvNotes.visibility = View.VISIBLE
            holder.tvNotes.text = "📝 Notes: ${report.notes}"
        } else {
            holder.tvNotes.visibility = View.GONE
        }

        holder.btnViewPdf.setOnClickListener {
            onViewPdf(report)
        }
    }

    override fun getItemCount(): Int = reports.size
}