package com.example.blooddonationapp


import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton

class DonorAdapter(
    private val donors: List<Donor>,
    private val onViewReports: (Donor) -> Unit,
    private val onDelete: (Donor) -> Unit
) : RecyclerView.Adapter<DonorAdapter.DonorViewHolder>() {

    inner class DonorViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvName: TextView = itemView.findViewById(R.id.tvDonorName)
        val tvBlood: TextView = itemView.findViewById(R.id.tvDonorBlood)
        val tvAge: TextView = itemView.findViewById(R.id.tvDonorAge)
        val tvContact: TextView = itemView.findViewById(R.id.tvDonorContact)
        val tvStatus: TextView = itemView.findViewById(R.id.tvDonorStatus)
        val btnViewReports: MaterialButton = itemView.findViewById(R.id.btnViewReports)
        val btnDelete: MaterialButton = itemView.findViewById(R.id.btnDeleteDonor)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DonorViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_donor, parent, false)
        return DonorViewHolder(view)
    }

    override fun onBindViewHolder(holder: DonorViewHolder, position: Int) {
        val donor = donors[position]

        holder.tvName.text = donor.getDisplayName()
        holder.tvBlood.text = "Blood: ${donor.bloodGroup}"
        holder.tvAge.text = "Age: ${donor.getAgeString()}"
        holder.tvContact.text = "Contact: ${donor.emergencyContact}"
        holder.tvStatus.text = "Status: ${donor.status}"

        holder.btnViewReports.setOnClickListener { onViewReports(donor) }
        holder.btnDelete.setOnClickListener { onDelete(donor) }
    }

    override fun getItemCount(): Int = donors.size
}