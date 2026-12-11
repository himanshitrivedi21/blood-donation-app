package com.example.blooddonationapp

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.database.*

class ManageHospitalsActivity : AppCompatActivity() {

    private lateinit var rvHospitals: RecyclerView
    private lateinit var hospitalAdapter: HospitalAdapter
    private val hospitalList = mutableListOf<Hospital>()
    private lateinit var database: DatabaseReference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_manage_hospitals)

        rvHospitals = findViewById(R.id.rvHospitals)
        rvHospitals.layoutManager = LinearLayoutManager(this)

        database = FirebaseDatabase.getInstance().getReference("Users")

        hospitalAdapter = HospitalAdapter(
            hospitalList,
            { hospital -> approveHospital(hospital) },
            { hospital -> denyHospital(hospital) }
        )

        rvHospitals.adapter = hospitalAdapter

        fetchPendingHospitals()
    }

    private fun fetchPendingHospitals() {
        database.orderByChild("status").equalTo("pending")
            .addValueEventListener(object : ValueEventListener {

                override fun onDataChange(snapshot: DataSnapshot) {
                    hospitalList.clear()

                    for (hospitalSnapshot in snapshot.children) {
                        val hospital =
                            hospitalSnapshot.getValue(Hospital::class.java)

                        hospital?.let {
                            val hospitalWithId =
                                it.copy(id = hospitalSnapshot.key ?: "")
                            hospitalList.add(hospitalWithId)
                        }
                    }

                    hospitalAdapter.notifyDataSetChanged()
                }

                override fun onCancelled(error: DatabaseError) {
                    Toast.makeText(
                        this@ManageHospitalsActivity,
                        "Failed: ${error.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }

    private fun approveHospital(hospital: Hospital) {
        database.child(hospital.id)
            .child("status")
            .setValue("approved")
            .addOnSuccessListener {
                Toast.makeText(
                    this,
                    "${hospital.hospitalName} approved",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }

    private fun denyHospital(hospital: Hospital) {
        database.child(hospital.id)
            .child("status")
            .setValue("denied")
            .addOnSuccessListener {
                Toast.makeText(
                    this,
                    "${hospital.hospitalName} denied",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }
}
