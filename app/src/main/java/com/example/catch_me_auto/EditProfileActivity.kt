package com.example.catch_me_auto

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity

class EditProfileActivity : AppCompatActivity() {

    private lateinit var imgProfile: ImageView
    private lateinit var etName: EditText
    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnSave: Button
    private lateinit var btnBack: ImageView

    private var selectedImageUri: Uri? = null
    private lateinit var galleryLauncher: ActivityResultLauncher<Intent>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_profile)

        imgProfile = findViewById(R.id.imgEditProfile)
        etName = findViewById(R.id.etEditName)
        etEmail = findViewById(R.id.etEditEmail)
        etPassword = findViewById(R.id.etEditPassword)
        btnSave = findViewById(R.id.btnSave)
        btnBack = findViewById(R.id.btnBack)

        val sharedPref = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)

        etName.setText(sharedPref.getString("FULLNAME", "Alex Bossman"))
        etEmail.setText(sharedPref.getString("EMAIL", "alex.boss@luxurymail.com"))

        val savedImageUriStr = sharedPref.getString("PROFILE_IMAGE_URI", null)
        if (savedImageUriStr != null) {
            selectedImageUri = Uri.parse(savedImageUriStr)
            imgProfile.setImageURI(selectedImageUri)
        } else {
            imgProfile.setImageResource(android.R.drawable.ic_menu_myplaces)
        }

        galleryLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val data: Intent? = result.data
                selectedImageUri = data?.data
                if (selectedImageUri != null) {
                    contentResolver.takePersistableUriPermission(selectedImageUri!!, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    imgProfile.setImageURI(selectedImageUri)
                }
            }
        }

        imgProfile.setOnClickListener {
            val galleryIntent = Intent(Intent.ACTION_OPEN_DOCUMENT, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
            galleryIntent.addCategory(Intent.CATEGORY_OPENABLE)
            galleryIntent.type = "image/*"
            galleryLauncher.launch(galleryIntent)
        }

        btnSave.setOnClickListener {
            val newName = etName.text.toString()
            val newEmail = etEmail.text.toString()
            val newPass = etPassword.text.toString()

            if (newName.isNotEmpty() && newEmail.isNotEmpty()) {
                val editor = sharedPref.edit()
                editor.putString("FULLNAME", newName)
                editor.putString("EMAIL", newEmail)

                if (newPass.isNotEmpty()) {
                    editor.putString("PASSWORD", newPass)
                }

                if (selectedImageUri != null) {
                    editor.putString("PROFILE_IMAGE_URI", selectedImageUri.toString())
                }

                editor.apply()

                Toast.makeText(this, "Profil Berhasil Diperbarui, Boss!", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this, "Nama dan Email tidak boleh kosong!", Toast.LENGTH_SHORT).show()
            }
        }

        btnBack.setOnClickListener { finish() }
    }
}