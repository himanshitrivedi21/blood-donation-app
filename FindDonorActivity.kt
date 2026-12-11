package com.example.blooddonationapp

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.database.*

class FindDonorActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var tvTitle: TextView
    private lateinit var tvNoMatch: TextView
    private val donorList = mutableListOf<Donor>()
    private var bloodGroup = ""
    private var requestId = ""
    private var patientName = ""
    private var unitsNeeded = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_find_donor)

        bloodGroup = intent.getStringExtra("bloodGroup") ?: ""
        requestId = intent.getStringExtra("requestId") ?: ""
        patientName = intent.getStringExtra("patientName") ?: ""
        unitsNeeded = intent.getStringExtra("unitsNeeded") ?: "1"

        tvTitle = findViewById(R.id.tvFindDonorTitle)
        tvNoMatch = findViewById(R.id.tvNoMatchingDonors)
        recyclerView = findViewById(R.id.rvMatchingDonors)
        recyclerView.layoutManager = LinearLayoutManager(this)

        tvTitle.text = "Matching Donors for $bloodGroup"

        findMatchingDonors()
    }

    private fun findMatchingDonors() {
        FirebaseDatabase.getInstance()
            .getReference("Users")
            .orderByChild("role")
            .equalTo("donor")
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    donorList.clear()

                    for (data in snapshot.children) {
                        val donorBlood = data.child("bloodGroup").value?.toString() ?: ""
                        val eligible = data.child("eligibleForDonation").value as? Boolean ?: false

                        // Match blood group
                        if (donorBlood.equals(bloodGroup, ignoreCase = true)) {
                            val donor = Donor(
                                id = data.key ?: "",
                                fullName = data.child("fullName").value?.toString() ?: "",
                                username = data.child("username").value?.toString() ?: "",
                                bloodGroup = donorBlood,
                                age = data.child("age").value,
                                gender = data.child("gender").value?.toString() ?: "",
                                emergencyContact = data.child("emergencyContact").value?.toString() ?: "",
                                address = data.child("address").value?.toString() ?: "",
                                eligibleForDonation = eligible,
                                lastDonationDate = data.child("lastDonationDate").value?.toString() ?: ""
                            )
                            donorList.add(donor)
                        }
                    }

                    if (donorList.isEmpty()) {
                        tvNoMatch.visibility = View.VISIBLE
                        tvNoMatch.text = "No matching donors found for $bloodGroup"
                        recyclerView.visibility = View.GONE
                    } else {
                        tvNoMatch.visibility = View.GONE
                        recyclerView.visibility = View.VISIBLE
                    }

                    recyclerView.adapter = MatchingDonorAdapter(donorList) { donor ->
                        assignDonor(donor)
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    Toast.makeText(this@FindDonorActivity, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
                }
            })
    }

    private fun assignDonor(donor: Donor) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Assign Donor")
            .setMessage(
                "Assign ${donor.getDisplayName()} to donate for patient $patientName?\n\n" +
                        "Blood Group: ${donor.bloodGroup}\n" +
                        "Contact: ${donor.emergencyContact}\n" +
                        "Units Needed: $unitsNeeded"
            )
            .setPositiveButton("Assign") { _, _ ->
                val updates = hashMapOf<String, Any>(
                    "status" to "Fulfilled - Donor",
                    "fulfilledBy" to "Donor: ${donor.getDisplayName()}",
                    "assignedDonorId" to donor.id,
                    "assignedDonorName" to donor.getDisplayName(),
                    "assignedDonorContact" to donor.emergencyContact,
                    "fulfilledAt" to ServerValue.TIMESTAMP
                )

                FirebaseDatabase.getInstance()
                    .getReference("BloodRequests")
                    .child(requestId)
                    .updateChildren(updates)
                    .addOnSuccessListener {
                        Toast.makeText(this, "Donor assigned!", Toast.LENGTH_SHORT).show()
                        finish()
                    }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}

// Adapter for matching donors
class MatchingDonorAdapter(
    private val donors: List<Donor>,
    private val onAssign: (Donor) -> Unit
) : RecyclerView.Adapter<MatchingDonorAdapter.ViewHolder>() {

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvName: TextView = itemView.findViewById(R.id.tvMatchDonorName)
        val tvBlood: TextView = itemView.findViewById(R.id.tvMatchDonorBlood)
        val tvContact: TextView = itemView.findViewById(R.id.tvMatchDonorContact)
        val tvEligible: TextView = itemView.findViewById(R.id.tvMatchDonorEligible)
        val tvLastDonation: TextView = itemView.findViewById(R.id.tvMatchLastDonation)
        val btnAssign: MaterialButton = itemView.findViewById(R.id.btnAssignDonor)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_matching_donor, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val donor = donors[position]

        holder.tvName.text = donor.getDisplayName()
        holder.tvBlood.text = "Blood: ${donor.bloodGroup}"
        holder.tvContact.text = "Contact: ${donor.emergencyContact}"
        holder.tvLastDonation.text = "Last Donation: ${if (donor.lastDonationDate.isEmpty()) "Never" else donor.lastDonationDate}"

        if (donor.eligibleForDonation) {
            holder.tvEligible.text = "Eligible"
            holder.tvEligible.setTextColor(0xFF2E7D32.toInt())
        } else {
            holder.tvEligible.text = "Not Eligible"
            holder.tvEligible.setTextColor(0xFFC62828.toInt())
        }

        holder.btnAssign.setOnClickListener { onAssign(donor) }
    }

    override fun getItemCount(): Int = donors.size
}