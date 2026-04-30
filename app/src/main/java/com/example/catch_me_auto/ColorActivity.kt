package com.example.catch_me_auto

import android.content.Intent
import android.os.Bundle
import android.view.animation.AnimationUtils
import android.widget.Button
import android.widget.ImageSwitcher
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class ColorActivity : AppCompatActivity() {

    private lateinit var carSwitcher: ImageSwitcher
    private lateinit var tvSelectedColor: TextView
    private var currentImageIndex = 0

    private var carImages = listOf<Int>()
    private var colorNames = listOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_color)

        val btnBack = findViewById<ImageView>(R.id.btnBack)
        carSwitcher = findViewById<ImageSwitcher>(R.id.imgCarSwitcher)
        tvSelectedColor = findViewById<TextView>(R.id.tvSelectedColor)
        val btnBuy = findViewById<Button>(R.id.btnBuy)

        val btnColor1 = findViewById<Button>(R.id.btnColorGreen)
        val btnColor2 = findViewById<Button>(R.id.btnColorBlue)
        val btnColor3 = findViewById<Button>(R.id.btnColorRed)
        val btnColor4 = findViewById<Button>(R.id.btnColorYellow)
        val btnColor5 = findViewById<Button>(R.id.btnColorBlack)

        val carName = intent.getStringExtra("CAR_NAME") ?: "Porsche 911 GT3"
        val carPrice = intent.getStringExtra("CAR_PRICE") ?: "Rp 0"
        val carBrand = intent.getStringExtra("CAR_BRAND") ?: "Supercar"
        val carDesc = intent.getStringExtra("CAR_DESC") ?: "Performa buas!"

        if (carName == "Porsche 911 GT3") {
            carImages = listOf(
                R.drawable.porsche_side_green,
                R.drawable.porsche_side_blue,
                R.drawable.porsche_side_red,
                R.drawable.porsche_side_yellow,
                R.drawable.porsche_side_black
            )
            colorNames = listOf("Python Green", "Shark Blue", "Guards Red", "Racing Yellow", "Jet Black")
        } else if (carName == "McLaren F1") {
            carImages = listOf(
                R.drawable.side_mclaren_f1_green,
                R.drawable.side_mclaren_f1_blue,
                R.drawable.side_mclaren_f1_red,
                R.drawable.side_mclaren_f1_yellow,
                R.drawable.side_mclaren_f1_black
            )
            colorNames = listOf("Green Alligator", "Le Mans Blue", "Grand Prix Red", "Solar Yellow", "Carbon Black")
        }

        carSwitcher.setFactory {
            val imageView = ImageView(this)
            imageView.scaleType = ImageView.ScaleType.FIT_CENTER
            imageView
        }

        if (carImages.isNotEmpty()) {
            carSwitcher.setImageResource(carImages[0])
            tvSelectedColor.text = "Cat: ${colorNames[0]}"
        }

        fun animateToColor(index: Int, directionRight: Boolean) {
            if (index == currentImageIndex) return

            if (directionRight) {
                carSwitcher.inAnimation = AnimationUtils.loadAnimation(this, R.anim.slide_in_right)
                carSwitcher.outAnimation = AnimationUtils.loadAnimation(this, R.anim.slide_out_left)
            } else {
                carSwitcher.inAnimation = AnimationUtils.loadAnimation(this, R.anim.slide_in_left)
                carSwitcher.outAnimation = AnimationUtils.loadAnimation(this, R.anim.slide_out_right)
            }

            carSwitcher.setImageResource(carImages[index]) // SEKARANG SUDAH AKTIF
            tvSelectedColor.text = "Cat: ${colorNames[index]}"
            currentImageIndex = index
        }

        fun handleColorSelection(index: Int) {
            val directionRight = index > currentImageIndex
            animateToColor(index, directionRight)
        }

        btnColor1.setOnClickListener { handleColorSelection(0) }
        btnColor2.setOnClickListener { handleColorSelection(1) }
        btnColor3.setOnClickListener { handleColorSelection(2) }
        btnColor4.setOnClickListener { handleColorSelection(3) }
        btnColor5.setOnClickListener { handleColorSelection(4) }

        btnBack.setOnClickListener { finish() }

        btnBuy.setOnClickListener {
            val checkoutIntent = Intent(this, CheckoutActivity::class.java)
            checkoutIntent.putExtra("CAR_NAME", carName)
            checkoutIntent.putExtra("CAR_PRICE", carPrice)
            checkoutIntent.putExtra("CAR_BRAND", carBrand)
            checkoutIntent.putExtra("CAR_DESC", carDesc)

            if (carImages.isNotEmpty()) {
                checkoutIntent.putExtra("CAR_IMAGE", carImages[currentImageIndex])
            }

            startActivity(checkoutIntent)
        }
    }
}