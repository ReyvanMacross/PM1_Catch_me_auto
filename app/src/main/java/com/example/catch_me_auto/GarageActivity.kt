package com.example.catch_me_auto

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView
import org.json.JSONArray
import org.json.JSONObject

class GarageActivity : AppCompatActivity() {

    private val handler = Handler(Looper.getMainLooper())
    private var shippingRunnable: Runnable? = null
    private var isShippingActive = false
    private var shippingAdapter: ShippingAdapter? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_garage)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 101)
            }
        }

        val btnKoleksi = findViewById<Button>(R.id.btnKoleksi)
        val btnPengiriman = findViewById<Button>(R.id.btnPengiriman)
        val rvCollection = findViewById<RecyclerView>(R.id.rvCollection)
        val rvShipping = findViewById<RecyclerView>(R.id.rvShipping)
        val tvEmpty = findViewById<TextView>(R.id.tvEmptyCollection)
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_nav)

        rvCollection.layoutManager = GridLayoutManager(this, 2)
        rvShipping.layoutManager = LinearLayoutManager(this)

        rvCollection.visibility = View.GONE
        checkDeliveryStatus(rvShipping, tvEmpty)
        updateTabColors(btnKoleksi, btnPengiriman, isKoleksiActive = false)

        btnKoleksi.setOnClickListener {
            rvShipping.visibility = View.GONE
            rvCollection.visibility = View.VISIBLE
            tvEmpty.text = "Belum ada mobil di garasi, Bos."
            loadCollectionData(rvCollection, tvEmpty)
            updateTabColors(btnKoleksi, btnPengiriman, isKoleksiActive = true)
        }

        btnPengiriman.setOnClickListener {
            rvCollection.visibility = View.GONE
            tvEmpty.text = "Tidak ada mobil yang sedang dikirim, Bos."
            checkDeliveryStatus(rvShipping, tvEmpty)
            updateTabColors(btnKoleksi, btnPengiriman, isKoleksiActive = false)
        }

        bottomNav.selectedItemId = R.id.nav_garage
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> { startActivity(Intent(this, HomeActivity::class.java)); true }
                R.id.nav_account -> { startActivity(Intent(this, AccountActivity::class.java)); true }
                else -> false
            }
        }
    }

    override fun onResume() {
        super.onResume()
        val rvCollection = findViewById<RecyclerView>(R.id.rvCollection)
        val tvEmpty = findViewById<TextView>(R.id.tvEmptyCollection)
        if (rvCollection.visibility == View.VISIBLE) {
            loadCollectionData(rvCollection, tvEmpty)
        }
    }

    private fun updateTabColors(btnKoleksi: Button, btnPengiriman: Button, isKoleksiActive: Boolean) {
        val colorGold = Color.parseColor("#FFD700")
        val colorNormal = Color.parseColor("#333333")
        if (isKoleksiActive) {
            btnKoleksi.backgroundTintList = ColorStateList.valueOf(colorGold)
            btnKoleksi.setTextColor(Color.BLACK)
            btnPengiriman.backgroundTintList = ColorStateList.valueOf(colorNormal)
            btnPengiriman.setTextColor(Color.WHITE)
        } else {
            btnPengiriman.backgroundTintList = ColorStateList.valueOf(colorGold)
            btnPengiriman.setTextColor(Color.BLACK)
            btnKoleksi.backgroundTintList = ColorStateList.valueOf(colorNormal)
            btnKoleksi.setTextColor(Color.WHITE)
        }
    }

    private fun checkDeliveryStatus(rvShipping: RecyclerView, tvEmpty: TextView) {
        try {
            val sharedPref = getSharedPreferences("GaragePrefs", Context.MODE_PRIVATE)
            val jsonArray = JSONArray(sharedPref.getString("OWNED_CARS", "[]"))
            val shippingList = mutableListOf<OwnedCar>()

            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                if (obj.optString("status") == "SHIPPING") {
                    shippingList.add(OwnedCar(
                        obj.optString("name", "Mobil Rahasia"),
                        obj.optString("brand", "Unknown"),
                        obj.optInt("image", R.drawable.ic_launcher_background),
                        obj.optString("description", "Detail"),
                        obj.optString("price", "Rp 0"),
                        obj.optString("orderId", "ORD-00000"),
                        obj.optLong("arrivalTime", 0L)
                    ))
                }
            }

            if (shippingList.isNotEmpty()) {
                tvEmpty.visibility = View.GONE
                rvShipping.visibility = View.VISIBLE
                shippingAdapter = ShippingAdapter(shippingList.reversed())
                rvShipping.adapter = shippingAdapter
                isShippingActive = true
                startRealtimeTracking(rvShipping, tvEmpty)
            } else {
                tvEmpty.visibility = View.VISIBLE
                rvShipping.visibility = View.GONE
                isShippingActive = false
                stopRealtimeTracking()
            }
        } catch (e: Exception) { e.printStackTrace() }
    }

    private fun startRealtimeTracking(rvShipping: RecyclerView, tvEmpty: TextView) {
        if (shippingRunnable != null) return
        shippingRunnable = object : Runnable {
            override fun run() {
                if (isShippingActive) {
                    shippingAdapter?.notifyDataSetChanged()
                    checkIfAnyCarArrived(rvShipping, tvEmpty)
                    handler.postDelayed(this, 1000)
                }
            }
        }
        handler.post(shippingRunnable!!)
    }

    private fun stopRealtimeTracking() {
        shippingRunnable?.let { handler.removeCallbacks(it) }
        shippingRunnable = null
    }

    private fun checkIfAnyCarArrived(rvShipping: RecyclerView, tvEmpty: TextView) {
        try {
            val sharedPref = getSharedPreferences("GaragePrefs", Context.MODE_PRIVATE)
            val jsonArray = JSONArray(sharedPref.getString("OWNED_CARS", "[]"))
            var anyArrived = false
            val currentTime = System.currentTimeMillis()

            for (i in 0 until jsonArray.length()) {
                val carObj = jsonArray.getJSONObject(i)
                if (carObj.optString("status") == "SHIPPING") {
                    val arrivalTime = carObj.optLong("arrivalTime", 0L)
                    if (currentTime >= arrivalTime) {
                        carObj.put("status", "OWNED")
                        jsonArray.put(i, carObj)
                        anyArrived = true
                    }
                }
            }

            if (anyArrived) {
                sharedPref.edit().putString("OWNED_CARS", jsonArray.toString()).apply()
                checkDeliveryStatus(rvShipping, tvEmpty)
                try {
                    showArrivalNotification()
                } catch (e: Exception) {
                    Toast.makeText(this, "Pesanan Tiba di Garasi VIP!", Toast.LENGTH_LONG).show()
                }
            }
        } catch (e: Exception) { e.printStackTrace() }
    }

    private fun loadCollectionData(rv: RecyclerView, tvEmpty: TextView) {
        try {
            val sharedPref = getSharedPreferences("GaragePrefs", Context.MODE_PRIVATE)
            val jsonArray = JSONArray(sharedPref.getString("OWNED_CARS", "[]"))
            val carList = mutableListOf<OwnedCar>()

            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                if (obj.optString("status") == "OWNED") {
                    carList.add(OwnedCar(
                        obj.optString("name", "Mobil Rahasia"),
                        obj.optString("brand", "Unknown"),
                        obj.optInt("image", R.drawable.ic_launcher_background),
                        obj.optString("description", "Detail tidak tersedia."),
                        obj.optString("price", "Rp 0"),
                        obj.optString("orderId", "ORD-00000"),
                        obj.optLong("arrivalTime", 0L)
                    ))
                }
            }

            if (carList.isEmpty()) {
                tvEmpty.visibility = View.VISIBLE
                rv.visibility = View.GONE
            } else {
                tvEmpty.visibility = View.GONE
                rv.visibility = View.VISIBLE
                rv.adapter = CollectionAdapter(carList.reversed()) { car ->
                    val intent = Intent(this, OwnedDetailActivity::class.java)
                    intent.putExtra("CAR_NAME", car.name)
                    intent.putExtra("CAR_IMAGE", car.imageResId)
                    intent.putExtra("CAR_BRAND", car.brand)
                    intent.putExtra("CAR_DESC", car.description)
                    intent.putExtra("CAR_PRICE", car.price)
                    startActivity(intent)
                }
            }
        } catch (e: Exception) {
            tvEmpty.visibility = View.VISIBLE
            rv.visibility = View.GONE
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        stopRealtimeTracking()
    }

    private fun showArrivalNotification() {
        val channelId = "GARAGE_VIP_CHANNEL"
        val notificationId = 88

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Pengiriman Supercar"
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(channelId, name, importance)
            val notificationManager: NotificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }

        val intent = Intent(this, GarageActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent: PendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_IMMUTABLE)

        val builder = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Pesanan Tiba! 🏎️💨")
            .setContentText("Supercar pesananmu sudah berhasil diparkir di Garasi VIP.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
                NotificationManagerCompat.from(this).notify(notificationId, builder.build())
            } else {
                Toast.makeText(this, "Pesanan Tiba! Supercar di Garasi VIP.", Toast.LENGTH_LONG).show()
            }
        } else {
            NotificationManagerCompat.from(this).notify(notificationId, builder.build())
        }
    }
}