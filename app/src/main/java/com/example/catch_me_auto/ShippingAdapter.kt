package com.example.catch_me_auto

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ShippingAdapter(private val carList: List<OwnedCar>) : RecyclerView.Adapter<ShippingAdapter.ShippingViewHolder>() {

    class ShippingViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvOrderId: TextView = view.findViewById(R.id.tvOrderId)
        val imgCar: ImageView = view.findViewById(R.id.imgShipCar)
        val tvName: TextView = view.findViewById(R.id.tvShipName)
        val pb: ProgressBar = view.findViewById(R.id.pbShipping)
        val tvStatus1: TextView = view.findViewById(R.id.tvStatus1)
        val tvStatus2: TextView = view.findViewById(R.id.tvStatus2)
        val tvStatus3: TextView = view.findViewById(R.id.tvStatus3)
        val tvShipStatus: TextView = view.findViewById(R.id.tvShipStatus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ShippingViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_shipping, parent, false)
        return ShippingViewHolder(view)
    }

    override fun onBindViewHolder(holder: ShippingViewHolder, position: Int) {
        val car = carList[position]

        holder.tvOrderId.text = car.orderId
        holder.tvName.text = car.name
        holder.imgCar.setImageResource(car.imageResId)

        val currentTime = System.currentTimeMillis()
        val timeDiff = car.arrivalTime - currentTime

        val colorActive = Color.parseColor("#FFD700")
        val colorInactive = Color.parseColor("#888888")

        if (timeDiff > 0) {
            val secondsLeft = (timeDiff / 1000).toInt()
            val progress = ((30 - secondsLeft) * 100 / 30).coerceIn(0, 100)

            holder.pb.progress = progress
            holder.tvShipStatus.text = "Estimasi Tiba: $secondsLeft detik"

            when {
                progress < 30 -> {
                    holder.tvStatus1.setTextColor(colorActive)
                    holder.tvStatus2.setTextColor(colorInactive)
                    holder.tvStatus3.setTextColor(colorInactive)
                }
                progress < 85 -> {
                    holder.tvStatus1.setTextColor(colorInactive)
                    holder.tvStatus2.setTextColor(colorActive)
                    holder.tvStatus3.setTextColor(colorInactive)
                }
                else -> {
                    holder.tvStatus1.setTextColor(colorInactive)
                    holder.tvStatus2.setTextColor(colorInactive)
                    holder.tvStatus3.setTextColor(colorActive)
                }
            }
        } else {
            holder.pb.progress = 100
            holder.tvShipStatus.text = "Pesanan Tiba!"
            holder.tvStatus1.setTextColor(colorInactive)
            holder.tvStatus2.setTextColor(colorInactive)
            holder.tvStatus3.setTextColor(colorActive)
        }
    }

    override fun getItemCount() = carList.size
}