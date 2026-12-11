package com.example.blooddonationapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AdminReportAdapter(
    private val reports: List<MedicalReport>,
    private val onViewPdf: (MedicalReport) -> Unit
) : RecyclerView.Adapter<AdminReportAdapter.ViewHolder>() {

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvPatientName: TextView = itemView.findViewById(R.id.tvAdminPatientName)
        val tvHospital: TextView = itemView.findViewById(R.id.tvAdminHospital)
        val tvBloodGroup: TextView = itemView.findViewById(R.id.tvAdminBloodGroup)
        val tvAge: TextView = itemView.findViewById(R.id.tvAdminAge)
        val tvContact: TextView = itemView.findViewById(R.id.tvAdminContact)
        val tvBP: TextView = itemView.findViewById(R.id.tvAdminBP)
        val tvHemoglobin: TextView = itemView.findViewById(R.id.tvAdminHemoglobin)
        val tvPulse: TextView = itemView.findViewById(R.id.tvAdminPulse)
        val tvWeight: TextView = itemView.findViewById(R.id.tvAdminWeight)
        val tvTemp: TextView = itemView.findViewById(R.id.tvAdminTemp)
        val tvVolume: TextView = itemView.findViewById(R.id.tvAdminVolume)
        val tvNotes: TextView = itemView.findViewById(R.id.tvAdminNotes)
        val tvDate: TextView = itemView.findViewById(R.id.tvAdminDate)
        val tvReason: TextView = itemView.findViewById(R.id.tvAdminReason)
        val btnViewPdf: MaterialButton = itemView.findViewById(R.id.btnAdminViewPdf)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_admin_medical_report, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val report = reports[position]

        holder.tvPatientName.text = "Donor: ${report.patientName}"
        holder.tvHospital.text = "Hospital: ${report.hospitalName}"
        holder.tvBloodGroup.text = "Blood Group: ${report.patientBloodGroup}"
        holder.tvAge.text = "Age: ${report.patientAge}"
        holder.tvContact.text = "Contact: ${report.patientContact}"
        holder.tvBP.text = "BP: ${report.bloodPressure}"
        holder.tvHemoglobin.text = "Hemoglobin: ${report.hemoglobin} g/dL"
        holder.tvPulse.text = "Pulse: ${if (report.pulseRate.isEmpty()) "N/A" else "${report.pulseRate} bpm"}"
        holder.tvWeight.text = "Weight: ${if (report.weight.isEmpty()) "N/A" else "${report.weight} kg"}"
        holder.tvTemp.text = "Temp: ${if (report.temperature.isEmpty()) "N/A" else "${report.temperature} F"}"
        holder.tvVolume.text = "Blood Collected: ${if (report.bloodVolumeCollected.isEmpty()) "N/A" else "${report.bloodVolumeCollected} mL"}"

        if (report.notes.isEmpty()) {
            holder.tvNotes.visibility = View.GONE
        } else {
            holder.tvNotes.visibility = View.VISIBLE
            holder.tvNotes.text = "Notes: ${report.notes}"
        }

        if (report.reason.isEmpty()) {
            holder.tvReason.visibility = View.GONE
        } else {
            holder.tvReason.visibility = View.VISIBLE
            holder.tvReason.text = "Reason: ${report.reason}"
        }

        if (report.reportDate > 0) {
            val dateFormat = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
            holder.tvDate.text = "Date: ${dateFormat.format(Date(report.reportDate))}"
        } else {
            holder.tvDate.text = "Date: N/A"
        }

        holder.btnViewPdf.setOnClickListener {
            onViewPdf(report)
        }
    }

    override fun getItemCount(): Int = reports.size
}