package com.example.blooddonationapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class PatientAdapter(
    private val patientList: MutableList<Patient>,
    private val bloodRequestMap: Map<String, List<BloodRequest>>,
    private val onApproveRequest: (BloodRequest) -> Unit,
    private val onDenyRequest: (BloodRequest) -> Unit,
    private val onGiveFromInventory: (BloodRequest) -> Unit,
    private val onFindDonor: (BloodRequest) -> Unit
) : RecyclerView.Adapter<PatientAdapter.PatientViewHolder>() {

    inner class PatientViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvFullName: TextView = itemView.findViewById(R.id.tvPatientFullName)
        val tvEmail: TextView = itemView.findViewById(R.id.tvPatientEmail)
        val tvPhone: TextView = itemView.findViewById(R.id.tvPatientPhone)
        val tvBloodGroup: TextView = itemView.findViewById(R.id.tvPatientBloodGroup)
        val tvWeight: TextView = itemView.findViewById(R.id.tvPatientWeight)
        val tvGender: TextView = itemView.findViewById(R.id.tvPatientGender)
        val tvAddress: TextView = itemView.findViewById(R.id.tvPatientAddress)
        val tvRole: TextView = itemView.findViewById(R.id.tvPatientRole)
        val rvBloodRequests: RecyclerView = itemView.findViewById(R.id.rvBloodRequests)
        val tvNoRequests: TextView = itemView.findViewById(R.id.tvNoRequests)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PatientViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_patient, parent, false)
        return PatientViewHolder(view)
    }

    override fun onBindViewHolder(holder: PatientViewHolder, position: Int) {
        val patient = patientList[position]

        holder.tvFullName.text = "Name: ${patient.fullName}"
        holder.tvEmail.text = "Email: ${patient.email}"
        holder.tvPhone.text = "Phone: ${patient.phone}"
        holder.tvBloodGroup.text = "Blood Group: ${patient.bloodGroup}"
        holder.tvWeight.text = "Weight: ${patient.weight} kg"
        holder.tvGender.text = "Gender: ${patient.gender}"
        holder.tvAddress.text = "Address: ${patient.address}"
        holder.tvRole.text = "Role: ${patient.role}"

        // Blood requests
        val requests = bloodRequestMap[patient.id] ?: emptyList()

        if (requests.isEmpty()) {
            holder.tvNoRequests.visibility = View.VISIBLE
            holder.rvBloodRequests.visibility = View.GONE
        } else {
            holder.tvNoRequests.visibility = View.GONE
            holder.rvBloodRequests.visibility = View.VISIBLE

            val adapter = BloodRequestAdapter(
                requests.toMutableList(),
                { request, status ->
                    if (status == "Approved") {
                        onApproveRequest(request)
                    } else {
                        onDenyRequest(request)
                    }
                },
                onGiveFromInventory,
                onFindDonor
            )
            holder.rvBloodRequests.layoutManager =
                LinearLayoutManager(holder.itemView.context)
            holder.rvBloodRequests.adapter = adapter
        }
    }

    override fun getItemCount() = patientList.size
}