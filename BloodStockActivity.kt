package com.example.blooddonationapp

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class BloodStockActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var tvTotalUnits: TextView
    private lateinit var tvTotalMl: TextView
    private lateinit var adapter: BloodStockAdapter
    private val stockList = mutableListOf<BloodStock>()
    private lateinit var stockRef: DatabaseReference
    private var currentHospitalId = ""

    private val bloodGroups = listOf(
        "A+", "A-", "B+", "B-",
        "AB+", "AB-", "O+", "O-"
    )

    companion object {
        const val ML_PER_UNIT = 450 // 1 blood unit = 450ml
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_blood_stock)

        initViews()
        initFirebase()
        initializeStockIfNeeded()
        fetchStock()
    }

    private fun initViews() {
        recyclerView = findViewById(R.id.rvBloodStock)
        tvTotalUnits = findViewById(R.id.tvTotalUnits)
        tvTotalMl = findViewById(R.id.tvTotalMl)

        recyclerView.layoutManager = GridLayoutManager(this, 2)

        adapter = BloodStockAdapter(
            stockList,
            onGiveBlood = { stock -> showGiveBloodDialog(stock) }
        )
        recyclerView.adapter = adapter
    }

    private fun initFirebase() {
        val user = FirebaseAuth.getInstance().currentUser
        if (user == null) {
            Toast.makeText(this, "Not authenticated", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        currentHospitalId = user.uid
        stockRef = FirebaseDatabase.getInstance()
            .reference
            .child("BloodStock")
            .child(currentHospitalId)
    }

    // Create all blood groups with 0 if not exists
    private fun initializeStockIfNeeded() {
        stockRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                for (bg in bloodGroups) {
                    if (!snapshot.hasChild(bg)) {
                        val data = mapOf(
                            "bloodGroup" to bg,
                            "totalUnits" to 0,
                            "totalMl" to 0,
                            "lastUpdated" to ServerValue.TIMESTAMP
                        )
                        stockRef.child(bg).setValue(data)
                    }
                }
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun fetchStock() {
        stockRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                stockList.clear()
                var totalUnits = 0
                var totalMl = 0

                for (bg in bloodGroups) {
                    val bgSnap = snapshot.child(bg)
                    val units = bgSnap.child("totalUnits")
                        .value?.toString()?.toIntOrNull() ?: 0
                    val ml = bgSnap.child("totalMl")
                        .value?.toString()?.toIntOrNull() ?: 0
                    val lastUpdated = bgSnap.child("lastUpdated")
                        .value as? Long ?: 0

                    stockList.add(
                        BloodStock(
                            bloodGroup = bg,
                            totalUnits = units,
                            totalMl = ml,
                            lastUpdated = lastUpdated
                        )
                    )

                    totalUnits += units
                    totalMl += ml
                }

                adapter.notifyDataSetChanged()
                tvTotalUnits.text = "Total Units: $totalUnits"
                tvTotalMl.text = "Total Volume: ${totalMl} ml"
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(
                    this@BloodStockActivity,
                    "Error: ${error.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }

    // Called when blood is donated (ADD stock)
    fun addBloodToStock(bloodGroup: String, volumeMl: Int) {
        stockRef.child(bloodGroup)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val currentMl = snapshot.child("totalMl")
                        .value?.toString()?.toIntOrNull() ?: 0

                    val newMl = currentMl + volumeMl
                    val newUnits = newMl / ML_PER_UNIT

                    val updates = mapOf<String, Any>(
                        "totalMl" to newMl,
                        "totalUnits" to newUnits,
                        "lastUpdated" to ServerValue.TIMESTAMP
                    )

                    stockRef.child(bloodGroup).updateChildren(updates)
                        .addOnSuccessListener {
                            Log.d("BloodStock", "Added ${volumeMl}ml of $bloodGroup")

                            // Save transaction log
                            saveTransaction(
                                bloodGroup, volumeMl,
                                "ADD", "Blood Donated"
                            )
                        }
                }

                override fun onCancelled(error: DatabaseError) {}
            })
    }

    // Give blood to patient (MINUS stock)
    private fun showGiveBloodDialog(stock: BloodStock) {
        if (stock.totalMl <= 0) {
            Toast.makeText(
                this,
                "No ${stock.bloodGroup} blood available!",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(50, 30, 50, 10)
        }

        val tvInfo = TextView(this).apply {
            text = "Available: ${stock.totalUnits} units (${stock.totalMl} ml)"
            textSize = 16f
            setPadding(0, 0, 0, 20)
        }
        layout.addView(tvInfo)

        val etUnits = EditText(this).apply {
            hint = "Enter units to give"
            inputType = android.text.InputType.TYPE_CLASS_NUMBER
        }
        layout.addView(etUnits)

        val tvNote = TextView(this).apply {
            text = "1 unit = ${ML_PER_UNIT} ml"
            textSize = 12f
            setPadding(0, 10, 0, 0)
            setTextColor(0xFF888888.toInt())
        }
        layout.addView(tvNote)

        val etPatientName = EditText(this).apply {
            hint = "Patient Name"
        }
        layout.addView(etPatientName)

        val etReason = EditText(this).apply {
            hint = "Reason"
        }
        layout.addView(etReason)

        MaterialAlertDialogBuilder(this)
            .setTitle("Give ${stock.bloodGroup} Blood")
            .setView(layout)
            .setPositiveButton("Give Blood") { _, _ ->
                val units = etUnits.text.toString().trim().toIntOrNull()
                val patientName = etPatientName.text.toString().trim()
                val reason = etReason.text.toString().trim()

                if (units == null || units <= 0) {
                    Toast.makeText(this, "Enter valid units", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val mlToGive = units * ML_PER_UNIT

                if (mlToGive > stock.totalMl) {
                    Toast.makeText(
                        this,
                        "Not enough stock! Available: ${stock.totalUnits} units",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setPositiveButton
                }

                removeBloodFromStock(
                    stock.bloodGroup, mlToGive,
                    patientName, reason
                )
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun removeBloodFromStock(
        bloodGroup: String,
        volumeMl: Int,
        patientName: String,
        reason: String
    ) {
        stockRef.child(bloodGroup)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val currentMl = snapshot.child("totalMl")
                        .value?.toString()?.toIntOrNull() ?: 0

                    val newMl = (currentMl - volumeMl).coerceAtLeast(0)
                    val newUnits = newMl / ML_PER_UNIT

                    val updates = mapOf<String, Any>(
                        "totalMl" to newMl,
                        "totalUnits" to newUnits,
                        "lastUpdated" to ServerValue.TIMESTAMP
                    )

                    stockRef.child(bloodGroup).updateChildren(updates)
                        .addOnSuccessListener {
                            Toast.makeText(
                                this@BloodStockActivity,
                                "Given ${volumeMl / ML_PER_UNIT} units of $bloodGroup",
                                Toast.LENGTH_SHORT
                            ).show()

                            saveTransaction(
                                bloodGroup, volumeMl,
                                "GIVE",
                                "Patient: $patientName | $reason"
                            )
                        }
                        .addOnFailureListener { e ->
                            Toast.makeText(
                                this@BloodStockActivity,
                                "Error: ${e.message}",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                }

                override fun onCancelled(error: DatabaseError) {}
            })
    }

    // Save transaction log
    private fun saveTransaction(
        bloodGroup: String,
        volumeMl: Int,
        type: String, // ADD or GIVE
        notes: String
    ) {
        val transRef = FirebaseDatabase.getInstance()
            .reference
            .child("BloodStockTransactions")
            .child(currentHospitalId)

        val transaction = mapOf<String, Any>(
            "bloodGroup" to bloodGroup,
            "volumeMl" to volumeMl,
            "units" to (volumeMl / ML_PER_UNIT),
            "type" to type,
            "notes" to notes,
            "timestamp" to ServerValue.TIMESTAMP,
            "hospitalId" to currentHospitalId
        )

        transRef.push().setValue(transaction)
    }
}