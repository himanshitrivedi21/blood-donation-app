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
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PatientRequestsActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var tvNoRequests: TextView
    private val requestList = mutableListOf<BloodRequest>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_patient_requests)

        recyclerView = findViewById(R.id.rvPatientRequests)
        tvNoRequests = findViewById(R.id.tvNoPatientRequests)
        recyclerView.layoutManager = LinearLayoutManager(this)

        loadMyRequests()
    }

    private fun loadMyRequests() {
        val currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: return

        FirebaseDatabase.getInstance()
            .getReference("BloodRequests")
            .orderByChild("patientId")
            .equalTo(currentUserId)
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    requestList.clear()

                    for (data in snapshot.children) {
                        val request = BloodRequest(
                            id = data.key ?: "",
                            patientName = data.child("patientName").value?.toString() ?: "",
                            bloodGroupNeeded = data.child("bloodGroupNeeded").value?.toString() ?: "",
                            unitsNeeded = data.child("unitsNeeded").value?.toString() ?: "",
                            hospitalName = data.child("hospitalName").value?.toString() ?: "",
                            emergencyReason = data.child("emergencyReason").value?.toString() ?: "",
                            urgencyLevel = data.child("urgencyLevel").value?.toString() ?: "",
                            status = data.child("status").value?.toString() ?: "Pending",
                            timestamp = data.child("timestamp").value as? Long ?: 0L
                        )
                        requestList.add(request)
                    }

                    if (requestList.isEmpty()) {
                        tvNoRequests.visibility = View.VISIBLE
                        recyclerView.visibility = View.GONE
                    } else {
                        tvNoRequests.visibility = View.GONE
                        recyclerView.visibility = View.VISIBLE
                    }

                    recyclerView.adapter = PatientRequestAdapter(requestList)
                }

                override fun onCancelled(error: DatabaseError) {
                    Toast.makeText(this@PatientRequestsActivity, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
                }
            })
    }
}

// Adapter inside same file
class PatientRequestAdapter(
    private val requests: List<BloodRequest>
) : RecyclerView.Adapter<PatientRequestAdapter.ViewHolder>() {

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvBlood: TextView = itemView.findViewById(R.id.tvRequestBlood)
        val tvUnits: TextView = itemView.findViewById(R.id.tvRequestUnits)
        val tvHospital: TextView = itemView.findViewById(R.id.tvRequestHospital)
        val tvReason: TextView = itemView.findViewById(R.id.tvRequestReason)
        val tvUrgency: TextView = itemView.findViewById(R.id.tvRequestUrgency)
        val tvStatus: TextView = itemView.findViewById(R.id.tvRequestStatus)
        val tvDate: TextView = itemView.findViewById(R.id.tvRequestDate)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_patient_request, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val request = requests[position]

        holder.tvBlood.text = "Blood Needed: ${request.bloodGroupNeeded}"
        holder.tvUnits.text = "Units: ${request.unitsNeeded}"
        holder.tvHospital.text = "Hospital: ${request.hospitalName}"
        holder.tvReason.text = "Reason: ${request.emergencyReason}"
        holder.tvUrgency.text = "Urgency: ${request.urgencyLevel}"
        holder.tvStatus.text = "Status: ${request.status}"

        // Status color
        when (request.status) {
            "Approved" -> holder.tvStatus.setTextColor(0xFF2E7D32.toInt())
            "Denied" -> holder.tvStatus.setTextColor(0xFFC62828.toInt())
            else -> holder.tvStatus.setTextColor(0xFFFF8F00.toInt())
        }

        if (request.timestamp > 0) {
            val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
            holder.tvDate.text = "Date: ${sdf.format(Date(request.timestamp))}"
        } else {
            holder.tvDate.text = ""
        }
    }

    override fun getItemCount(): Int = requests.size
}