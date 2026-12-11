package com.example.blooddonationapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class InstructionsActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_instructions)

        auth = FirebaseAuth.getInstance()

        val btnAgree = findViewById<Button>(R.id.btnAgree)

        btnAgree.setOnClickListener {

            val donorId = auth.currentUser?.uid

            if (donorId != null) {

                val ref = FirebaseDatabase.getInstance()
                    .getReference("DonationRequests")

                // 🔎 Check if donor already has pending request
                ref.orderByChild("donorId")
                    .equalTo(donorId)
                    .get()
                    .addOnSuccessListener { snapshot ->

                        var alreadyPending = false

                        for (child in snapshot.children) {
                            val status = child.child("status").value.toString()
                            if (status == "Pending") {
                                alreadyPending = true
                                break
                            }
                        }

                        if (alreadyPending) {

                            // 🚫 Open status page instead of sending again
                            startActivity(
                                Intent(this, RequestStatusActivity::class.java)
                            )

                        } else {

                            // ✅ Send new request
                            val requestId = ref.push().key

                            if (requestId != null) {
                                val donationRequest = DonationRequest(
                                    id = requestId,
                                    donorId = donorId,
                                    status = "Pending",
                                    timestamp = System.currentTimeMillis()
                                )

                                ref.child(requestId)
                                    .setValue(donationRequest)
                                    .addOnSuccessListener {

                                        Toast.makeText(
                                            this,
                                            "🩸 Request Sent Successfully!",
                                            Toast.LENGTH_SHORT
                                        ).show()

                                        finish()
                                    }
                                    .addOnFailureListener { exception ->

                                        Toast.makeText(
                                            this,
                                            "Send Error: ${exception.message}",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }
                            }
                        }
                    }
                    .addOnFailureListener { exception ->

                        Toast.makeText(
                            this,
                            "Check Error: ${exception.message}",
                            Toast.LENGTH_LONG
                        ).show()

                        exception.printStackTrace()
                    }

            } else {
                Toast.makeText(
                    this,
                    "User not logged in",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
}
