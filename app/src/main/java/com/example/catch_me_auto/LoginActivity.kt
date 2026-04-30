package com.example.catch_me_auto

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class LoginActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val etUsername = findViewById<EditText>(R.id.etLoginUsername)
        val etPassword = findViewById<EditText>(R.id.etLoginPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)

        val sharedPref = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
        if (!sharedPref.contains("USERNAME")) {
            val editor = sharedPref.edit()
            editor.putString("USERNAME", "bossman")
            editor.putString("PASSWORD", "12345")
            editor.putString("EMAIL", "alex.boss@luxurymail.com")
            editor.putString("FULLNAME", "Alex Bossman")
            editor.apply()
        }

        btnLogin.setOnClickListener {
            val inputUser = etUsername.text.toString()
            val inputPass = etPassword.text.toString()

            val savedUser = sharedPref.getString("USERNAME", "")
            val savedPass = sharedPref.getString("PASSWORD", "")

            if (inputUser == savedUser && inputPass == savedPass) {
                Toast.makeText(this, "Welcome back, $savedUser!", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, HomeActivity::class.java))
                finish()
            } else {
                Toast.makeText(this, "Username atau Password salah!", Toast.LENGTH_SHORT).show()
            }
        }
    }
}