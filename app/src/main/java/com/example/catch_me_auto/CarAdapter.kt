package com.example.catch_me_auto

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView


data class Car(val brand: String, val name: String, val price: String, val imageResId: Int)
class CarAdapter(private var carList: List<Car>, private val onClick: (Car) -> Unit) : RecyclerView.Adapter<CarAdapter.CarViewHolder>() {

    inner class CarViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvName: TextView = itemView.findViewById(R.id.tvCarName)
        val tvPrice: TextView = itemView.findViewById(R.id.tvCarPrice)
        val imgCar: ImageView = itemView.findViewById(R.id.imgCar)

        fun bind(car: Car) {
            tvName.text = car.name
            tvPrice.text = car.price
            imgCar.setImageResource(car.imageResId)
            itemView.setOnClickListener { onClick(car) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CarViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_car, parent, false)
        return CarViewHolder(view)
    }

    override fun onBindViewHolder(holder: CarViewHolder, position: Int) {
        holder.bind(carList[position])
    }

    override fun getItemCount(): Int = carList.size

    fun updateData(newList: List<Car>) {
        carList = newList
        notifyDataSetChanged()
    }
}