package com.example.catch_me_auto

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

data class OwnedCar(
    val name: String,
    val brand: String,
    val imageResId: Int,
    val description: String,
    val price: String,
    val orderId: String = "ORD-00000",
    val arrivalTime: Long = 0L
)

class CollectionAdapter(
    private val carList: List<OwnedCar>,
    private val onItemClick: (OwnedCar) -> Unit
) : RecyclerView.Adapter<CollectionAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imgCar: ImageView = view.findViewById(R.id.imgCollection)
        val tvBrand: TextView = view.findViewById(R.id.tvCollectionBrand)
        val tvName: TextView = view.findViewById(R.id.tvCollectionName)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_collection_car, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val car = carList[position]
        holder.tvName.text = car.name
        holder.tvBrand.text = car.brand

        if (car.imageResId != 0) {
            holder.imgCar.setImageResource(car.imageResId)
        }

            holder.itemView.setOnClickListener {
            onItemClick(car)
        }
    }

    override fun getItemCount() = carList.size
}