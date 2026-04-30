package com.example.catch_me_auto

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView

class HomeActivity : AppCompatActivity() {

    private lateinit var carAdapter: CarAdapter
    private var allCars = listOf<Car>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        allCars = listOf(
            Car("Koenigsegg", "Koenigsegg Jesko", "Rp 45.000.000.000", R.drawable.thumb_koenigsegg_jesko),
            Car("Koenigsegg", "Koenigsegg Gemera", "Rp 32.000.000.000", R.drawable.thumb_koenigsegg_gemera),
            Car("Koenigsegg", "Koenigsegg Regera", "Rp 28.000.000.000", R.drawable.thumb_koenigsegg_regera),
            Car("Koenigsegg", "Koenigsegg Agera RS", "Rp 38.000.000.000", R.drawable.thumb_koenigsegg_agera_rs),
            Car("Koenigsegg", "Koenigsegg CC850", "Rp 55.000.000.000", R.drawable.thumb_koenigsegg_cc850),
            Car("Koenigsegg", "Koenigsegg One:1", "Rp 70.000.000.000", R.drawable.thumb_koenigsegg_one_1),
            Car("Koenigsegg", "Koenigsegg CCXR", "Rp 35.000.000.000", R.drawable.thumb_koenigsegg_ccxr),

            Car("Porsche", "Porsche 911 GT3", "Rp 12.000.000.000", R.drawable.thumb_porsche_911_gt3),
            Car("Porsche", "Porsche 918 Spyder", "Rp 25.000.000.000", R.drawable.thumb_porsche_918_spyder),
            Car("Porsche", "Porsche Taycan Turbo", "Rp 8.000.000.000", R.drawable.thumb_porsche_taycan_turbo),
            Car("Porsche", "Porsche Panamera", "Rp 5.000.000.000", R.drawable.thumb_porsche_panamera),
            Car("Porsche", "Porsche Cayenne", "Rp 4.500.000.000", R.drawable.thumb_porsche_cayenne),
            Car("Porsche", "Porsche Macan", "Rp 3.000.000.000", R.drawable.thumb_porsche_macan),
            Car("Porsche", "Porsche 718 Cayman", "Rp 2.500.000.000", R.drawable.thumb_porsche_718_cayman),

            Car("McLaren", "McLaren F1", "Rp 250.000.000.000", R.drawable.thumb_mclaren_f1),
            Car("McLaren", "McLaren P1", "Rp 45.000.000.000", R.drawable.thumb_mclaren_p1),
            Car("McLaren", "McLaren 720S", "Rp 10.000.000.000", R.drawable.thumb_mclaren_720s),
            Car("McLaren", "McLaren 765LT", "Rp 15.000.000.000", R.drawable.thumb_mclaren_765lt),
            Car("McLaren", "McLaren Senna", "Rp 28.000.000.000", R.drawable.thumb_mclaren_senna),
            Car("McLaren", "McLaren Artura", "Rp 7.500.000.000", R.drawable.thumb_mclaren_artura),
            Car("McLaren", "McLaren GT", "Rp 6.000.000.000", R.drawable.thumb_mclaren_gt),

            Car("Ferrari", "Ferrari F8 Tributo", "Rp 12.500.000.000", R.drawable.thumb_ferrari_f8_tributo),
            Car("Ferrari", "Ferrari SF90 Stradale", "Rp 18.000.000.000", R.drawable.thumb_ferrari_sf90_stradale),
            Car("Ferrari", "Ferrari LaFerrari", "Rp 60.000.000.000", R.drawable.thumb_ferrari_laferrari),
            Car("Ferrari", "Ferrari Roma", "Rp 10.000.000.000", R.drawable.thumb_ferrari_roma),
            Car("Ferrari", "Ferrari 812 Superfast", "Rp 15.000.000.000", R.drawable.thumb_ferrari_812_superfast),
            Car("Ferrari", "Ferrari Portofino", "Rp 9.000.000.000", R.drawable.thumb_ferrari_portofino),
            Car("Ferrari", "Ferrari 296 GTB", "Rp 11.000.000.000", R.drawable.thumb_ferrari_296_gtb),

            Car("Audi", "Audi R8", "Rp 8.500.000.000", R.drawable.thumb_audi_r8),
            Car("Audi", "Audi RS e-tron GT", "Rp 6.500.000.000", R.drawable.thumb_audi_rs_etron_gt),
            Car("Audi", "Audi RS6 Avant", "Rp 5.500.000.000", R.drawable.thumb_audi_rs6_avant),
            Car("Audi", "Audi RS7", "Rp 5.800.000.000", R.drawable.thumb_audi_rs7),
            Car("Audi", "Audi RS5", "Rp 4.200.000.000", R.drawable.thumb_audi_rs5),
            Car("Audi", "Audi TT RS", "Rp 3.500.000.000", R.drawable.thumb_audi_ttrs),
            Car("Audi", "Audi SQ8", "Rp 4.000.000.000", R.drawable.thumb_audi_sq8)
        )

        val rvCars = findViewById<RecyclerView>(R.id.rvCars)
        rvCars.layoutManager = LinearLayoutManager(this)

        carAdapter = CarAdapter(allCars) { selectedCar ->
            val intent = Intent(this, DetailActivity::class.java)
            intent.putExtra("CAR_NAME", selectedCar.name)
            intent.putExtra("CAR_PRICE", selectedCar.price)
            intent.putExtra("CAR_IMAGE", selectedCar.imageResId)
            startActivity(intent)
        }
        rvCars.adapter = carAdapter

        findViewById<Button>(R.id.btnAll).setOnClickListener { carAdapter.updateData(allCars) }
        findViewById<Button>(R.id.btnKoenigsegg).setOnClickListener { filterByBrand("Koenigsegg") }
        findViewById<Button>(R.id.btnPorsche).setOnClickListener { filterByBrand("Porsche") }
        findViewById<Button>(R.id.btnMclaren).setOnClickListener { filterByBrand("McLaren") }
        findViewById<Button>(R.id.btnFerrari).setOnClickListener { filterByBrand("Ferrari") }
        findViewById<Button>(R.id.btnAudi).setOnClickListener { filterByBrand("Audi") }

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_nav)
        bottomNav.selectedItemId = R.id.nav_home
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_garage -> {
                    startActivity(Intent(this, GarageActivity::class.java))
                    overridePendingTransition(0, 0)
                    true
                }
                R.id.nav_account -> {
                    startActivity(Intent(this, AccountActivity::class.java))
                    true
                }
                else -> true
            }
        }
    }

    private fun filterByBrand(brand: String) {
        val filteredList = allCars.filter { it.brand == brand }
        carAdapter.updateData(filteredList)
    }
}