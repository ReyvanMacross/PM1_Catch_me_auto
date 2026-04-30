package com.example.catch_me_auto

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity


class CarDetailActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_car_detail)

        val name = intent.getStringExtra("NAME")
        val brand = intent.getStringExtra("BRAND") ?: "Supercar"
        val desc = intent.getStringExtra("DESC")
        val price = intent.getStringExtra("PRICE")
        val image = intent.getIntExtra("IMAGE", R.drawable.ic_launcher_background)

        findViewById<TextView>(R.id.tvDetailName).text = name
        findViewById<TextView>(R.id.tvDetailDesc).text = desc
        findViewById<TextView>(R.id.tvDetailPrice).text = "Harga Beli: $price"
        findViewById<ImageView>(R.id.imgDetailCar).setImageResource(image)

        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }

        val btnBeli = findViewById<Button>(R.id.btnCustomize)

        btnBeli.setOnClickListener {
            val intentToCheckout = Intent(this, CheckoutActivity::class.java)

            intentToCheckout.putExtra("CAR_NAME", name)
            intentToCheckout.putExtra("CAR_BRAND", brand)
            intentToCheckout.putExtra("CAR_PRICE", price)
            intentToCheckout.putExtra("CAR_DESC", desc)

            intentToCheckout.putExtra("CAR_IMAGE", image)

            startActivity(intentToCheckout)
        }
    }
}