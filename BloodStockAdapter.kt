package com.example.blooddonationapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton

class BloodStockAdapter(
    private val stockList: MutableList<BloodStock>,
    private val onGiveBlood: (BloodStock) -> Unit
) : RecyclerView.Adapter<BloodStockAdapter.ViewHolder>() {

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val cardView: CardView = itemView.findViewById(R.id.cardStock)
        val tvBloodGroup: TextView = itemView.findViewById(R.id.tvStockBloodGroup)
        val tvUnits: TextView = itemView.findViewById(R.id.tvStockUnits)
        val tvMl: TextView = itemView.findViewById(R.id.tvStockMl)
        val tvStockStatus: TextView = itemView.findViewById(R.id.tvStockStatus)
        val btnGive: MaterialButton = itemView.findViewById(R.id.btnGiveBlood)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_blood_stock, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount(): Int = stockList.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val stock = stockList[position]
        val context = holder.itemView.context

        holder.tvBloodGroup.text = stock.bloodGroup
        holder.tvUnits.text = "${stock.totalUnits} Units"
        holder.tvMl.text = "${stock.totalMl} ml"

        // Stock status and color
        when {
            stock.totalUnits <= 0 -> {
                holder.tvStockStatus.text = "Empty"
                holder.tvStockStatus.setTextColor(
                    ContextCompat.getColor(context, android.R.color.holo_red_dark)
                )
                holder.cardView.setCardBackgroundColor(0xFFFFEBEE.toInt())
                holder.btnGive.isEnabled = false
                holder.btnGive.alpha = 0.5f
            }
            stock.totalUnits <= 2 -> {
                holder.tvStockStatus.text = "Low Stock"
                holder.tvStockStatus.setTextColor(
                    ContextCompat.getColor(context, android.R.color.holo_orange_dark)
                )
                holder.cardView.setCardBackgroundColor(0xFFFFF8E1.toInt())
                holder.btnGive.isEnabled = true
                holder.btnGive.alpha = 1f
            }
            else -> {
                holder.tvStockStatus.text = "Available"
                holder.tvStockStatus.setTextColor(
                    ContextCompat.getColor(context, android.R.color.holo_green_dark)
                )
                holder.cardView.setCardBackgroundColor(0xFFE8F5E9.toInt())
                holder.btnGive.isEnabled = true
                holder.btnGive.alpha = 1f
            }
        }

        holder.btnGive.setOnClickListener {
            onGiveBlood(stock)
        }
    }
}