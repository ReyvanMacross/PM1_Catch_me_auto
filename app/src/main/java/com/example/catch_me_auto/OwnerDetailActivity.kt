package com.example.catch_me_auto

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONArray
import org.json.JSONObject

class OwnedDetailActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_owned_detail)

        val imgCar = findViewById<ImageView>(R.id.imgCar)
        val tvName = findViewById<TextView>(R.id.tvName)
        val tvHistory = findViewById<TextView>(R.id.tvHistory)
        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val btnDrive = findViewById<Button>(R.id.btnDrive)
        val btnSell = findViewById<Button>(R.id.btnSell)

        val carName = intent.getStringExtra("CAR_NAME") ?: "Supercar"
        val carImage = intent.getIntExtra("CAR_IMAGE", R.drawable.ic_launcher_background)
        val carPrice = intent.getStringExtra("CAR_PRICE") ?: "Rp 0"

        tvName.text = carName
        imgCar.setImageResource(carImage)
        tvHistory.text = "Dibeli dengan harga: $carPrice\nStatus: Terparkir di Garasi VIP\nLokasi: Bandung, Jawa Barat"

        btnBack.setOnClickListener { finish() }

        btnDrive.setOnClickListener {
            Toast.makeText(this, "Mesin $carName dinyalakan! Vrooom! 🏎💨", Toast.LENGTH_LONG).show()
        }

        btnSell.setOnClickListener {
            showSellConfirmation(carName, carPrice)
        }
    }

    private fun showSellConfirmation(carName: String, carPrice: String) {
        AlertDialog.Builder(this)
            .setTitle("Konfirmasi Jual")
            .setMessage("Apakah Anda yakin ingin menjual $carName Anda seharga $carPrice?")
            .setPositiveButton("Ya, Jual") { _, _ ->
                showPaymentMethodDialog(carName, carPrice)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun showPaymentMethodDialog(carName: String, carPrice: String) {
        val methods = arrayOf("Debit Bank", "E-Wallet")
        AlertDialog.Builder(this)
            .setTitle("Pilih Metode Penerimaan Dana")
            .setItems(methods) { _, which ->
                if (which == 0) {
                    processSale(carName, carPrice, "Debit Bank")
                } else {
                    showEWalletOptions(carName, carPrice)
                }
            }
            .show()
    }

    private fun showEWalletOptions(carName: String, carPrice: String) {
        val wallets = arrayOf("GoPay", "Dana", "PayPal")
        AlertDialog.Builder(this)
            .setTitle("Pilih Provider E-Wallet")
            .setItems(wallets) { _, which ->
                processSale(carName, carPrice, wallets[which])
            }
            .show()
    }

    private fun processSale(carName: String, carPrice: String, method: String) {
        try {
            val sharedPref = getSharedPreferences("GaragePrefs", Context.MODE_PRIVATE)

            val ownedString = sharedPref.getString("OWNED_CARS", "[]")
            val soldString = sharedPref.getString("SOLD_CARS", "[]")

            val ownedArray = JSONArray(ownedString)
            val soldArray = JSONArray(soldString)
            val newOwnedArray = JSONArray()

            var found = false
            for (i in 0 until ownedArray.length()) {
                val obj = ownedArray.getJSONObject(i)

                if (obj.optString("name") == carName && !found) {
                    found = true

                    val dataLaku = JSONObject()
                    dataLaku.put("car_name", carName)
                    dataLaku.put("price_sold", carPrice)
                    dataLaku.put("payment_method", method)

                    soldArray.put(dataLaku)
                } else {
                    newOwnedArray.put(obj)
                }
            }

            if (found) {
                sharedPref.edit()
                    .putString("OWNED_CARS", newOwnedArray.toString())
                    .putString("SOLD_CARS", soldArray.toString())
                    .apply()

                AlertDialog.Builder(this)
                    .setTitle("Mobil Terjual!")
                    .setMessage("Selamat Bos! $carName Anda telah terjual seharga $carPrice.\nDana telah dikirim ke $method Anda.")
                    .setCancelable(false)
                    .setPositiveButton("Kembali ke Garasi") { _, _ ->
                        val intent = Intent(this, GarageActivity::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
                        startActivity(intent)
                        finish()
                    }
                    .show()
            } else {
                Toast.makeText(this, "Gagal. Data mobil tidak ditemukan.", Toast.LENGTH_SHORT).show()
            }

        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Terjadi kesalahan saat menjual.", Toast.LENGTH_SHORT).show()
        }
    }
}