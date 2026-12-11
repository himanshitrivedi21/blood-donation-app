package com.example.blooddonationapp


import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.ListView
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class MyRequestsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_my_requests)

        val listView = findViewById<ListView>(R.id.listViewRequests)
        val auth = FirebaseAuth.getInstance()
        val donorId = auth.currentUser?.uid

        val requestList = mutableListOf<String>()

        if (donorId != null) {

            val ref = FirebaseDatabase.getInstance()
                .getReference("DonationRequests")

            ref.orderByChild("donorId")
                .equalTo(donorId)
                .get()
                .addOnSuccessListener { snapshot ->

                    for (child in snapshot.children) {

                        val status = child.child("status").value.toString()
                        val timestamp = child.child("timestamp").value.toString()

                        requestList.add("Status: $status\nTime: $timestamp")
                    }

                    val adapter = ArrayAdapter(
                        this,
                        android.R.layout.simple_list_item_1,
                        requestList
                    )

                    listView.adapter = adapter
                }
        }
    }
}
