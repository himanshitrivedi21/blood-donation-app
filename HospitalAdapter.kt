package com.example.blooddonationapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class HospitalAdapter(
    private val hospitalList: MutableList<Hospital>,
    private val onApprove: (Hospital) -> Unit,
    private val onDeny: (Hospital) -> Unit
) : RecyclerView.Adapter<HospitalAdapter.HospitalViewHolder>() {

    inner class HospitalViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvHospitalName: TextView = itemView.findViewById(R.id.tvHospitalName)
        val tvHospitalEmail: TextView = itemView.findViewById(R.id.tvHospitalEmail)
        val tvHospitalAddress: TextView = itemView.findViewById(R.id.tvHospitalAddress)
        val tvHospitalLicense: TextView = itemView.findViewById(R.id.tvHospitalLicense)
        val btnApprove: Button = itemView.findViewById(R.id.btnApprove)
        val btnDeny: Button = itemView.findViewById(R.id.btnDeny)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HospitalViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_hospital_request, parent, false)
        return HospitalViewHolder(view)
    }

    override fun onBindViewHolder(holder: HospitalViewHolder, position: Int) {

        val hospital = hospitalList[position]

        holder.tvHospitalName.text = "Name: ${hospital.hospitalName}"
        holder.tvHospitalEmail.text = "Email: ${hospital.email}"
        holder.tvHospitalAddress.text = "Address: ${hospital.address}"
        holder.tvHospitalLicense.text = "License: ${hospital.licenseNumber}"

        holder.btnApprove.setOnClickListener {
            onApprove(hospital)
        }

        holder.btnDeny.setOnClickListener {
            onDeny(hospital)
        }
    }

    override fun getItemCount(): Int {
        return hospitalList.size
    }
}
