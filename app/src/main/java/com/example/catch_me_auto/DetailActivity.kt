package com.example.catch_me_auto

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class DetailActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail)

        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val btnCustomize = findViewById<Button>(R.id.btnCustomize)
        val imgDetailCar = findViewById<ImageView>(R.id.imgDetailCar)
        val tvName = findViewById<TextView>(R.id.tvDetailName)
        val tvPrice = findViewById<TextView>(R.id.tvDetailPrice)

        val carName = intent.getStringExtra("CAR_NAME") ?: "Supercar"
        val carPrice = intent.getStringExtra("CAR_PRICE") ?: "Rp 0"
        val carImage = intent.getIntExtra("CAR_IMAGE", 0)

        val carBrand = intent.getStringExtra("CAR_BRAND") ?: "Supercar"
        val carDesc = intent.getStringExtra("CAR_DESC") ?: "Performa buas!"

        tvName.text = carName
        tvPrice.text = carPrice
        if (carImage != 0) {
            imgDetailCar.setImageResource(carImage)
        }

        btnBack.setOnClickListener { finish() }

        if (carName == "Porsche 911 GT3" || carName == "McLaren F1") {
            btnCustomize.text = "KUSTOMISASI WARNA"
            btnCustomize.setOnClickListener {
                val colorIntent = Intent(this, ColorActivity::class.java)
                colorIntent.putExtra("CAR_NAME", carName)

                colorIntent.putExtra("CAR_PRICE", carPrice)
                colorIntent.putExtra("CAR_BRAND", carBrand)
                colorIntent.putExtra("CAR_DESC", carDesc)

                startActivity(colorIntent)
            }
        } else {
            btnCustomize.text = "BELI WARNA PABRIKAN"
            btnCustomize.setOnClickListener {
                Toast.makeText(this, "Warna kustom belum tersedia untuk tipe ini", Toast.LENGTH_SHORT).show()

                val checkoutIntent = Intent(this, CheckoutActivity::class.java)
                checkoutIntent.putExtra("CAR_NAME", carName)
                checkoutIntent.putExtra("CAR_PRICE", carPrice)
                checkoutIntent.putExtra("CAR_IMAGE", carImage)
                checkoutIntent.putExtra("CAR_BRAND", carBrand)
                checkoutIntent.putExtra("CAR_DESC", carDesc)
                startActivity(checkoutIntent)
            }
        }
    }
}