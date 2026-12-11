package com.example.blooddonationapp


import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class BloodRequestAdapter(
    private val requests: List<BloodRequest>,
    private val onAction: (BloodRequest, String) -> Unit,
    private val onGiveFromInventory: (BloodRequest) -> Unit,
    private val onFindDonor: (BloodRequest) -> Unit
) : RecyclerView.Adapter<BloodRequestAdapter.ViewHolder>() {

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvPatientName: TextView = itemView.findViewById(R.id.tvBrPatientName)
        val tvBloodGroup: TextView = itemView.findViewById(R.id.tvBrBloodGroup)
        val tvUnits: TextView = itemView.findViewById(R.id.tvBrUnits)
        val tvHospital: TextView = itemView.findViewById(R.id.tvBrHospital)
        val tvContact: TextView = itemView.findViewById(R.id.tvBrContact)
        val tvAddress: TextView = itemView.findViewById(R.id.tvBrAddress)
        val tvReason: TextView = itemView.findViewById(R.id.tvBrReason)
        val tvUrgency: TextView = itemView.findViewById(R.id.tvBrUrgency)
        val tvStatus: TextView = itemView.findViewById(R.id.tvBrStatus)
        val tvDate: TextView = itemView.findViewById(R.id.tvBrDate)
        val tvAge: TextView = itemView.findViewById(R.id.tvBrAge)
        val tvFulfilledBy: TextView = itemView.findViewById(R.id.tvFulfilledBy)
        val llActions: LinearLayout = itemView.findViewById(R.id.llBrActions)
        val btnApprove: MaterialButton = itemView.findViewById(R.id.btnBrApprove)
        val btnDeny: MaterialButton = itemView.findViewById(R.id.btnBrDeny)
        val btnGiveFromInventory: MaterialButton = itemView.findViewById(R.id.btnGiveFromInventory)
        val btnFindDonor: MaterialButton = itemView.findViewById(R.id.btnFindDonor)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_blood_request_admin, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val request = requests[position]

        holder.tvPatientName.text = "Patient: ${request.patientName}"
        holder.tvBloodGroup.text = "Blood Needed: ${request.bloodGroupNeeded}"
        holder.tvUnits.text = "Units: ${request.unitsNeeded}"
        holder.tvHospital.text = "Hospital: ${request.hospitalName}"
        holder.tvContact.text = "Contact: ${request.contactNumber}"
        holder.tvAddress.text = "Address: ${request.address}"
        holder.tvAge.text = "Age: ${request.patientAge}"
        holder.tvReason.text = "Reason: ${request.emergencyReason}"

        // Urgency color
        holder.tvUrgency.text = "Urgency: ${request.urgencyLevel}"
        when (request.urgencyLevel) {
            "Critical - Life Threatening" -> holder.tvUrgency.setTextColor(Color.parseColor("#D32F2F"))
            "Urgent" -> holder.tvUrgency.setTextColor(Color.parseColor("#E65100"))
            else -> holder.tvUrgency.setTextColor(Color.parseColor("#2E7D32"))
        }

        // Status color
        holder.tvStatus.text = "Status: ${request.status}"
        when (request.status) {
            "Approved" -> holder.tvStatus.setTextColor(Color.parseColor("#2E7D32"))
            "Denied" -> holder.tvStatus.setTextColor(Color.parseColor("#C62828"))
            "Fulfilled - Inventory" -> holder.tvStatus.setTextColor(Color.parseColor("#0D47A1"))
            "Fulfilled - Donor" -> holder.tvStatus.setTextColor(Color.parseColor("#E65100"))
            else -> holder.tvStatus.setTextColor(Color.parseColor("#FF8F00"))
        }

        // Date
        if (request.timestamp > 0) {
            val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
            holder.tvDate.text = "Date: ${sdf.format(Date(request.timestamp))}"
        }

        // Show/Hide actions based on status
        when (request.status) {
            "Pending" -> {
                holder.llActions.visibility = View.VISIBLE
                holder.tvFulfilledBy.visibility = View.GONE
            }

            "Approved" -> {
                holder.llActions.visibility = View.VISIBLE
                holder.btnApprove.visibility = View.GONE
                holder.btnDeny.visibility = View.GONE
                holder.tvFulfilledBy.visibility = View.GONE
            }

            "Fulfilled - Inventory" -> {
                holder.llActions.visibility = View.GONE
                holder.tvFulfilledBy.visibility = View.VISIBLE
                holder.tvFulfilledBy.text = "Given from Hospital Blood Inventory"
            }

            "Fulfilled - Donor" -> {
                holder.llActions.visibility = View.GONE
                holder.tvFulfilledBy.visibility = View.VISIBLE
                holder.tvFulfilledBy.text = "Fulfilled by matching Donor"
            }

            else -> {
                holder.llActions.visibility = View.GONE
                holder.tvFulfilledBy.visibility = View.GONE
            }
        }

        // Button clicks
        holder.btnApprove.setOnClickListener { onAction(request, "Approved") }
        holder.btnDeny.setOnClickListener { onAction(request, "Denied") }
        holder.btnGiveFromInventory.setOnClickListener { onGiveFromInventory(request) }
        holder.btnFindDonor.setOnClickListener { onFindDonor(request) }
    }

    override fun getItemCount(): Int = requests.size
}