package com.example.blooddonationapp


import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class RequestStatusActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_request_status)

        val tvStatus = findViewById<TextView>(R.id.tvStatus)

        val donorId = FirebaseAuth.getInstance().currentUser?.uid

        if (donorId != null) {

            val ref = FirebaseDatabase.getInstance()
                .getReference("DonationRequests")

            ref.orderByChild("donorId")
                .equalTo(donorId)
                .get()
                .addOnSuccessListener { snapshot ->

                    var latestStatus = "No Request Found"

                    for (child in snapshot.children) {
                        latestStatus = child.child("status").value.toString()
                    }

                    tvStatus.text = "📩 Current Status: $latestStatus"
                }
        }
    }
}
