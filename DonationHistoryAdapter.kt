package com.example.blooddonationapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.*

class DonationHistoryAdapter(
    private val historyList: MutableList<DonationHistory>
) : RecyclerView.Adapter<DonationHistoryAdapter.ViewHolder>() {

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val cardView: CardView = itemView.findViewById(R.id.cardHistory)
        val tvName: TextView = itemView.findViewById(R.id.tvHistoryName)
        val tvBloodGroup: TextView = itemView.findViewById(R.id.tvHistoryBloodGroup)
        val tvAge: TextView = itemView.findViewById(R.id.tvHistoryAge)
        val tvContact: TextView = itemView.findViewById(R.id.tvHistoryContact)
        val tvAddress: TextView = itemView.findViewById(R.id.tvHistoryAddress)
        val tvReason: TextView = itemView.findViewById(R.id.tvHistoryReason)
        val tvHospital: TextView = itemView.findViewById(R.id.tvHistoryHospital)
        val tvDate: TextView = itemView.findViewById(R.id.tvHistoryDate)
        val tvStatus: TextView = itemView.findViewById(R.id.tvHistoryStatus)

        // Medical details
        val llMedicalDetails: LinearLayout = itemView.findViewById(R.id.llMedicalDetails)
        val tvBP: TextView = itemView.findViewById(R.id.tvHistoryBP)
        val tvHemoglobin: TextView = itemView.findViewById(R.id.tvHistoryHemoglobin)
        val tvPulse: TextView = itemView.findViewById(R.id.tvHistoryPulse)
        val tvWeight: TextView = itemView.findViewById(R.id.tvHistoryWeight)
        val tvTemp: TextView = itemView.findViewById(R.id.tvHistoryTemp)
        val tvVolume: TextView = itemView.findViewById(R.id.tvHistoryVolume)
        val tvNotes: TextView = itemView.findViewById(R.id.tvHistoryNotes)
        val tvToggle: TextView = itemView.findViewById(R.id.tvToggleDetails)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_donation_history, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount(): Int = historyList.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val history = historyList[position]
        val dateFormat = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())

        // Basic Info
        holder.tvName.text = "Donor: ${history.donorName}"
        holder.tvBloodGroup.text = "Blood Group: ${history.bloodGroup}"
        holder.tvAge.text = "Age: ${history.age}"
        holder.tvContact.text = "Contact: ${history.contact}"
        holder.tvAddress.text = "Address: ${history.address}"
        holder.tvReason.text = "Reason: ${history.reason}"
        holder.tvHospital.text = "Hospital: ${history.hospitalName}"
        holder.tvStatus.text = "Blood Donated"

        // Date
        if (history.donatedTimestamp > 0) {
            holder.tvDate.text = "Donated on: ${dateFormat.format(Date(history.donatedTimestamp))}"
        } else if (history.requestTimestamp > 0) {
            holder.tvDate.text = "Requested on: ${dateFormat.format(Date(history.requestTimestamp))}"
        } else {
            holder.tvDate.text = "Date: N/A"
        }

        // Medical Details
        holder.tvBP.text = "BP: ${history.bloodPressure.ifEmpty { "N/A" }}"
        holder.tvHemoglobin.text = "Hemoglobin: ${history.hemoglobin.ifEmpty { "N/A" }}"
        holder.tvPulse.text = "Pulse: ${history.pulseRate.ifEmpty { "N/A" }}"
        holder.tvWeight.text = "Weight: ${history.weight.ifEmpty { "N/A" }}"
        holder.tvTemp.text = "Temperature: ${history.temperature.ifEmpty { "N/A" }}"
        holder.tvVolume.text = "Blood Volume: ${history.bloodVolume.ifEmpty { "N/A" }}"

        if (history.notes.isNotEmpty()) {
            holder.tvNotes.text = "Notes: ${history.notes}"
            holder.tvNotes.visibility = View.VISIBLE
        } else {
            holder.tvNotes.visibility = View.GONE
        }

        // Toggle medical details
        holder.llMedicalDetails.visibility = View.GONE
        holder.tvToggle.text = "Show Medical Details"

        holder.tvToggle.setOnClickListener {
            if (holder.llMedicalDetails.visibility == View.GONE) {
                holder.llMedicalDetails.visibility = View.VISIBLE
                holder.tvToggle.text = "Hide Medical Details"
            } else {
                holder.llMedicalDetails.visibility = View.GONE
                holder.tvToggle.text = "Show Medical Details"
            }
        }
    }
}