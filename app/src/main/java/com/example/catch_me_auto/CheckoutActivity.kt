package com.example.catch_me_auto

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONArray
import org.json.JSONObject

class CheckoutActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_checkout)

        val imgCheckoutCar = findViewById<ImageView>(R.id.imgCheckoutCar)
        val tvCheckoutName = findViewById<TextView>(R.id.tvCheckoutName)
        val tvCheckoutPrice = findViewById<TextView>(R.id.tvCheckoutPrice)
        val btnBayar = findViewById<Button>(R.id.btnBayar)
        val rgPayment = findViewById<RadioGroup>(R.id.rgPayment)

        val carName = intent.getStringExtra("CAR_NAME") ?: "Supercar"
        val carPrice = intent.getStringExtra("CAR_PRICE") ?: "Rp 0"
        val carImage = intent.getIntExtra("CAR_IMAGE", 0)

        tvCheckoutName.text = carName
        tvCheckoutPrice.text = carPrice
        if (carImage != 0) {
            imgCheckoutCar.setImageResource(carImage)
        }

        btnBayar.setOnClickListener {
            if (rgPayment.checkedRadioButtonId == -1) {
                Toast.makeText(this, "Pilih metode pembayaran dulu, Bos!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            try {
                val sharedPref = getSharedPreferences("GaragePrefs", Context.MODE_PRIVATE)
                val existingCarsStr = sharedPref.getString("OWNED_CARS", "[]")
                val jsonArray = JSONArray(existingCarsStr)
                val arrivalTime = System.currentTimeMillis() + 30000L


                val newCar = JSONObject()
                newCar.put("name", carName)

                val carBrand = intent.getStringExtra("CAR_BRAND") ?: "Supercar"
                val carDesc = intent.getStringExtra("CAR_DESC") ?: "Performa buas!"


                val randomOrderNumber = (10000..99999).random()
                val orderId = "ORD-${(10000..99999).random()}"

                newCar.put("orderId", orderId)
                newCar.put("arrivalTime", arrivalTime)
                newCar.put("brand", carBrand)
                newCar.put("description", carDesc)
                newCar.put("price", carPrice)
                newCar.put("image", carImage)
                newCar.put("status", "SHIPPING")

                jsonArray.put(newCar)

                sharedPref.edit().putString("OWNED_CARS", jsonArray.toString()).apply()

                Toast.makeText(this, "Pembayaran Berhasil! Memproses pengiriman...", Toast.LENGTH_SHORT).show()

                val intentToGarage = Intent(this, GarageActivity::class.java)
                intentToGarage.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intentToGarage)
                finish()

            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(this, "Gagal memproses pesanan.", Toast.LENGTH_SHORT).show()
            }
        }
    }
}