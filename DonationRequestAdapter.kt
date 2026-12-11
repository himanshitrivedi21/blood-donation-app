package com.example.blooddonationapp

import android.content.Context
import android.net.Uri
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText

class DonationRequestAdapter(
    private val requestList: MutableList<DonationRequest>,
    private val currentHospitalId: String,
    private val currentHospitalName: String,
    private val listener: OnDonationRequestListener
) : RecyclerView.Adapter<DonationRequestAdapter.ViewHolder>() {

    interface OnDonationRequestListener {
        fun onApproveClicked(request: DonationRequest)
        fun onDenyClicked(request: DonationRequest)
        fun onReportGenerated(request: DonationRequest, reportData: HospitalReportData)
        fun onBloodDonated(request: DonationRequest)
        fun onBloodNotDonated(request: DonationRequest)
        fun onUploadPdfClicked(request: DonationRequest)
        fun onPdfSelected(request: DonationRequest, pdfUri: Uri)
        fun onInterestedClicked(request: DonationRequest)
    }

    // ============= FIXED: itemView instead of view =============
    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val cardView: CardView = itemView.findViewById(R.id.cardRequest)
        val tvName: TextView = itemView.findViewById(R.id.tvDonorName)
        val tvBloodGroup: TextView = itemView.findViewById(R.id.tvBloodGroup)
        val tvAge: TextView = itemView.findViewById(R.id.tvAge)
        val tvContact: TextView = itemView.findViewById(R.id.tvContact)
        val tvAddress: TextView = itemView.findViewById(R.id.tvAddress)
        val tvStatus: TextView = itemView.findViewById(R.id.tvStatus)
        val tvReason: TextView = itemView.findViewById(R.id.tvReason)

        val llStep1Buttons: LinearLayout = itemView.findViewById(R.id.llStep1Buttons)
        val btnApprove: MaterialButton = itemView.findViewById(R.id.btnApprove)
        val btnDeny: MaterialButton = itemView.findViewById(R.id.btnDeny)

        val btnFillReport: MaterialButton = itemView.findViewById(R.id.btnFillReport)

        val llStep3Buttons: LinearLayout = itemView.findViewById(R.id.llStep3Buttons)
        val btnDonated: MaterialButton = itemView.findViewById(R.id.btnDonated)
        val btnNotDonated: MaterialButton = itemView.findViewById(R.id.btnNotDonated)

        val llReportPreview: LinearLayout = itemView.findViewById(R.id.llReportPreview)
        val tvReportBP: TextView = itemView.findViewById(R.id.tvReportBP)
        val tvReportHemoglobin: TextView = itemView.findViewById(R.id.tvReportHemoglobin)
        val tvReportPulse: TextView = itemView.findViewById(R.id.tvReportPulse)
        val tvReportWeight: TextView = itemView.findViewById(R.id.tvReportWeight)
        val tvReportTemp: TextView = itemView.findViewById(R.id.tvReportTemp)
        val tvReportVolume: TextView = itemView.findViewById(R.id.tvReportVolume)
        val tvReportNotes: TextView = itemView.findViewById(R.id.tvReportNotes)

        val tvFinalStatus: TextView = itemView.findViewById(R.id.tvFinalStatus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_donation_request, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount(): Int = requestList.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val request = requestList[position]
        val context = holder.itemView.context

        holder.tvName.text = "Name: ${request.name}"
        holder.tvBloodGroup.text = "Blood Group: ${request.bloodGroup}"
        holder.tvAge.text = "Age: ${request.age}"
        holder.tvContact.text = "Contact: ${request.contact}"
        holder.tvAddress.text = "Address: ${request.address}"
        holder.tvReason.text = "Reason: ${request.reason}"
        holder.cardView.alpha = 1f

        holder.llStep1Buttons.visibility = View.GONE
        holder.btnFillReport.visibility = View.GONE
        holder.llStep3Buttons.visibility = View.GONE
        holder.llReportPreview.visibility = View.GONE
        holder.tvFinalStatus.visibility = View.GONE

        when {
            request.status == "Denied" -> {
                showDeniedState(holder, context)
            }

            request.status == "Pending" -> {
                showStep1(holder, request)
            }

            request.status == "Approved" && request.reportStatus == "None" -> {
                showStep2(holder, request, context)
            }

            request.status == "Approved" && request.reportStatus == "Generated"
                    && request.donationStatus == "None" -> {
                showReportPreview(holder, request)
                showStep3(holder, request)
            }

            request.donationStatus == "Donated" -> {
                showReportPreview(holder, request)
                showFinalStatus(holder, context, "Blood Donated Successfully", true)
            }

            request.donationStatus == "NotDonated" -> {
                showReportPreview(holder, request)
                showFinalStatus(holder, context, "Blood Not Donated", false)
            }
        }

        holder.tvStatus.text = getStatusText(request)
        holder.tvStatus.setTextColor(getStatusColor(request, context))
    }

    private fun showStep1(holder: ViewHolder, request: DonationRequest) {
        holder.llStep1Buttons.visibility = View.VISIBLE

        holder.btnApprove.setOnClickListener {
            listener.onApproveClicked(request)
        }

        holder.btnDeny.setOnClickListener {
            MaterialAlertDialogBuilder(holder.itemView.context)
                .setTitle("Deny Request?")
                .setMessage("Deny ${request.name}'s request?")
                .setPositiveButton("Yes, Deny") { _, _ ->
                    listener.onDenyClicked(request)
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }

    private fun showStep2(holder: ViewHolder, request: DonationRequest, context: Context) {
        holder.btnFillReport.visibility = View.VISIBLE

        holder.btnFillReport.setOnClickListener {
            showMedicalReportDialog(context, request)
        }
    }

    private fun showStep3(holder: ViewHolder, request: DonationRequest) {
        holder.llStep3Buttons.visibility = View.VISIBLE

        holder.btnDonated.setOnClickListener {
            MaterialAlertDialogBuilder(holder.itemView.context)
                .setTitle("Confirm Donation")
                .setMessage("${request.name} donated blood?")
                .setPositiveButton("Yes, Donated") { _, _ ->
                    listener.onBloodDonated(request)
                }
                .setNegativeButton("Cancel", null)
                .show()
        }

        holder.btnNotDonated.setOnClickListener {
            MaterialAlertDialogBuilder(holder.itemView.context)
                .setTitle("Not Donated?")
                .setMessage("${request.name} did NOT donate?")
                .setPositiveButton("Yes, Not Donated") { _, _ ->
                    listener.onBloodNotDonated(request)
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }

    private fun showReportPreview(holder: ViewHolder, request: DonationRequest) {
        val report = request.reportData ?: return
        holder.llReportPreview.visibility = View.VISIBLE
        holder.tvReportBP.text = "BP: ${report["bloodPressure"] ?: "N/A"}"
        holder.tvReportHemoglobin.text = "Hemoglobin: ${report["hemoglobin"] ?: "N/A"}"
        holder.tvReportPulse.text = "Pulse: ${report["pulseRate"] ?: "N/A"}"
        holder.tvReportWeight.text = "Weight: ${report["weight"] ?: "N/A"}"
        holder.tvReportTemp.text = "Temp: ${report["temperature"] ?: "N/A"}"
        holder.tvReportVolume.text = "Volume: ${report["bloodVolumeCollected"] ?: "N/A"}"
        holder.tvReportNotes.text = "Notes: ${report["notes"] ?: "N/A"}"
    }

    private fun showDeniedState(holder: ViewHolder, context: Context) {
        holder.tvStatus.text = "Denied"
        holder.tvStatus.setTextColor(
            ContextCompat.getColor(context, android.R.color.holo_red_dark)
        )
        holder.cardView.alpha = 0.6f
    }

    private fun showFinalStatus(
        holder: ViewHolder,
        context: Context,
        text: String,
        isSuccess: Boolean
    ) {
        holder.tvFinalStatus.visibility = View.VISIBLE
        holder.tvFinalStatus.text = text
        holder.tvFinalStatus.setTextColor(
            if (isSuccess)
                ContextCompat.getColor(context, android.R.color.holo_green_dark)
            else
                ContextCompat.getColor(context, android.R.color.holo_red_dark)
        )
    }

    private fun getStatusText(request: DonationRequest): String {
        return when {
            request.donationStatus == "Donated" -> "Donated"
            request.donationStatus == "NotDonated" -> "Not Donated"
            request.reportStatus == "Generated" -> "Report Done"
            request.status == "Approved" -> "Approved"
            request.status == "Denied" -> "Denied"
            else -> "Pending"
        }
    }

    private fun getStatusColor(request: DonationRequest, context: Context): Int {
        return when {
            request.donationStatus == "Donated" ->
                ContextCompat.getColor(context, android.R.color.holo_green_dark)
            request.donationStatus == "NotDonated" ->
                ContextCompat.getColor(context, android.R.color.holo_red_dark)
            request.status == "Approved" ->
                ContextCompat.getColor(context, android.R.color.holo_blue_dark)
            request.status == "Denied" ->
                ContextCompat.getColor(context, android.R.color.holo_red_dark)
            else ->
                ContextCompat.getColor(context, android.R.color.holo_orange_dark)
        }
    }

    private fun showMedicalReportDialog(context: Context, request: DonationRequest) {
        val dialogView = LayoutInflater.from(context)
            .inflate(R.layout.dialog_medical_report, null)

        val etBP = dialogView.findViewById<TextInputEditText>(R.id.etBloodPressure)
        val etHemoglobin = dialogView.findViewById<TextInputEditText>(R.id.etHemoglobin)
        val etPulse = dialogView.findViewById<TextInputEditText>(R.id.etPulseRate)
        val etWeight = dialogView.findViewById<TextInputEditText>(R.id.etWeight)
        val etTemp = dialogView.findViewById<TextInputEditText>(R.id.etTemperature)
        val etVolume = dialogView.findViewById<TextInputEditText>(R.id.etBloodVolume)
        val etNotes = dialogView.findViewById<TextInputEditText>(R.id.etNotes)

        val tvDonorInfo = dialogView.findViewById<TextView>(R.id.tvDonorInfo)
        tvDonorInfo?.text = "${request.name} | ${request.bloodGroup} | Age: ${request.age}"

        MaterialAlertDialogBuilder(context)
            .setTitle("Medical Report - ${request.name}")
            .setView(dialogView)
            .setCancelable(false)
            .setPositiveButton("Generate Report") { _, _ ->
                val bp = etBP.text.toString().trim()
                val hemoglobin = etHemoglobin.text.toString().trim()
                val pulse = etPulse.text.toString().trim()
                val weight = etWeight.text.toString().trim()
                val temp = etTemp.text.toString().trim()
                val volume = etVolume.text.toString().trim()
                val notes = etNotes.text.toString().trim()

                if (bp.isEmpty() || hemoglobin.isEmpty() || pulse.isEmpty()
                    || weight.isEmpty() || temp.isEmpty()
                ) {
                    Toast.makeText(
                        context, "Fill all required fields!",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setPositiveButton
                }

                val reportData = HospitalReportData(
                    bloodPressure = bp,
                    hemoglobin = hemoglobin,
                    pulseRate = pulse,
                    weight = weight,
                    temperature = temp,
                    bloodVolumeCollected = volume,
                    notes = notes,
                    reason = request.reason,
                    patientName = request.name,
                    patientAge = request.age,
                    patientBloodGroup = request.bloodGroup,
                    patientContact = request.contact,
                    patientAddress = request.address,
                    hospitalName = currentHospitalName,
                    hospitalId = currentHospitalId
                )

                listener.onReportGenerated(request, reportData)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}