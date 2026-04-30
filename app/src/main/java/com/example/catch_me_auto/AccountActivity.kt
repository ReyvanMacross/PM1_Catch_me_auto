package com.example.catch_me_auto

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView
import org.json.JSONArray
import java.text.NumberFormat
import java.util.Locale
import android.util.Log


class AccountActivity : AppCompatActivity() {

    private lateinit var tvAccountName: TextView
    private lateinit var tvAccountEmail: TextView
    private lateinit var imgAccountProfile: ImageView

    private lateinit var tvTotalUnits: TextView
    private lateinit var tvCollectionValue: TextView
    private lateinit var tvTotalSellValue: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_account)

        tvAccountName = findViewById(R.id.tvAccountName)
        tvAccountEmail = findViewById(R.id.tvAccountEmail)
        imgAccountProfile = findViewById(R.id.imgAccountProfile)

        tvTotalUnits = findViewById(R.id.tvTotalUnits)
        tvCollectionValue = findViewById(R.id.tvCollectionValue)
        tvTotalSellValue = findViewById(R.id.tvTotalSellValue)

        val btnGoToEditProfile = findViewById<Button>(R.id.btnGoToEditProfile)
        val btnLogout = findViewById<Button>(R.id.btnLogout)

        refreshProfileData()
        loadPortfolioData()

        val sellArea = tvTotalSellValue.parent as View
        sellArea.setOnClickListener {
            showTransactionDetails()
        }

        btnGoToEditProfile.setOnClickListener {
            startActivity(Intent(this, EditProfileActivity::class.java))
        }

        btnLogout.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_nav)
        bottomNav.selectedItemId = R.id.nav_account
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> { startActivity(Intent(this, HomeActivity::class.java)); finish(); true }
                R.id.nav_garage -> { startActivity(Intent(this, GarageActivity::class.java)); finish(); true }
                else -> true
            }
        }
    }

    override fun onResume() {
        super.onResume()
        refreshProfileData()
        loadPortfolioData()
    }


    private fun loadPortfolioData() {
        try {
            val sharedPref = getSharedPreferences("GaragePrefs", Context.MODE_PRIVATE)
            val formatter = NumberFormat.getCurrencyInstance(Locale("in", "ID"))

            val ownedCarsStr = sharedPref.getString("OWNED_CARS", "[]")
            val ownedArray = JSONArray(ownedCarsStr)
            val totalUnits = ownedArray.length()
            var totalCollectionValue = 0L

            for (i in 0 until totalUnits) {
                val car = ownedArray.getJSONObject(i)
                var rawPriceString = ""
                if (car.has("price")) rawPriceString = car.getString("price")
                else if (car.has("CAR_PRICE")) rawPriceString = car.getString("CAR_PRICE")

                val cleanPriceString = rawPriceString.replace("[^0-9]".toRegex(), "")
                totalCollectionValue += cleanPriceString.toLongOrNull() ?: 0L
            }

            val soldCarsStr = sharedPref.getString("SOLD_CARS", "[]")
            Log.d("DEBUG_SOLD", "Isi SOLD_CARS: $soldCarsStr")

            val soldArray = JSONArray(soldCarsStr)
            var totalSoldValue = 0L

            for (i in 0 until soldArray.length()) {
                val car = soldArray.getJSONObject(i)
                var rawPriceString = ""

                if (car.has("price_sold")) {
                    rawPriceString = car.getString("price_sold")
                    Log.d("DEBUG_SOLD", "Harga dari price_sold: $rawPriceString")
                } else if (car.has("price")) {
                    rawPriceString = car.getString("price")
                    Log.d("DEBUG_SOLD", "Harga dari price: $rawPriceString")
                }

                val cleanPriceString = rawPriceString.replace("[^0-9]".toRegex(), "")
                val hargaLong = cleanPriceString.toLongOrNull() ?: 0L
                Log.d("DEBUG_SOLD", "Harga jadi angka: $hargaLong")

                totalSoldValue += hargaLong
            }

            Log.d("DEBUG_SOLD", "Total Akhir: $totalSoldValue")

            tvTotalUnits.text = "$totalUnits Unit"

            val formatKoleksi = formatter.format(totalCollectionValue).replace("Rp", "Rp ").replace(",00", "")
            tvCollectionValue.text = formatKoleksi

            val formatJual = formatter.format(totalSoldValue).replace("Rp", "Rp ").replace(",00", "")
            tvTotalSellValue.text = formatJual

        } catch (e: Exception) {
            e.printStackTrace()
            tvTotalUnits.text = "0 Unit"
            tvCollectionValue.text = "Rp 0"
            tvTotalSellValue.text = "Rp 0"
        }
    }

       private fun showTransactionDetails() {
        val sharedPref = getSharedPreferences("GaragePrefs", Context.MODE_PRIVATE)
        val soldCarsStr = sharedPref.getString("SOLD_CARS", "[]")

        try {
            val soldArray = JSONArray(soldCarsStr)

            if (soldArray.length() == 0) {
                AlertDialog.Builder(this)
                    .setTitle("History Penjualan")
                    .setMessage("Belum ada unit yang terjual nih, Bos!")
                    .setPositiveButton("OKE", null)
                    .show()
                return
            }

            val detailBuilder = StringBuilder()
            detailBuilder.append("Total Unit Terjual: ${soldArray.length()} Unit\n")
            detailBuilder.append("-----------------------------------\n\n")

            for (i in 0 until soldArray.length()) {
                val item = soldArray.getJSONObject(i)

                val name = if (item.has("car_name")) item.getString("car_name") else "Supercar"
                val price = if (item.has("price_sold")) item.getString("price_sold") else item.optString("price", "Rp 0")
                val method = if (item.has("payment_method")) item.getString("payment_method") else "Cash"

                detailBuilder.append("${i + 1}. $name\n")
                detailBuilder.append("   Terjual: $price\n")
                detailBuilder.append("   Pembayaran: $method\n\n")
            }

            AlertDialog.Builder(this)
                .setTitle("Log Transaksi Penjualan")
                .setMessage(detailBuilder.toString())
                .setPositiveButton("TUTUP", null)
                .show()

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

     private fun refreshProfileData() {
        val sharedPref = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)

        tvAccountName.text = sharedPref.getString("FULLNAME", "Alex Bossman")
        tvAccountEmail.text = sharedPref.getString("EMAIL", "alex.boss@luxurymail.com")

        val savedImageUriStr = sharedPref.getString("PROFILE_IMAGE_URI", null)
        if (savedImageUriStr != null) {
            try {
                val uri = Uri.parse(savedImageUriStr)
                imgAccountProfile.imageTintList = null
                imgAccountProfile.setPadding(0, 0, 0, 0)
                imgAccountProfile.setImageURI(uri)
            } catch (e: Exception) {
                showFallbackIcon()
            }
        } else {
            showFallbackIcon()
        }
    }

    private fun showFallbackIcon() {
        imgAccountProfile.setImageResource(android.R.drawable.ic_menu_myplaces)
        val goldColor = androidx.core.content.ContextCompat.getColor(this, R.color.gold_accent)
        imgAccountProfile.imageTintList = android.content.res.ColorStateList.valueOf(goldColor)
        val paddingDp = 20
        val paddingPx = (paddingDp * resources.displayMetrics.density).toInt()
        imgAccountProfile.setPadding(paddingPx, paddingPx, paddingPx, paddingPx)
    }
}