package com.example.lab2app

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class ProfileActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        val name = intent.getStringExtra("EXTRA_NAME") ?: "Не указано"
        val email = intent.getStringExtra("EXTRA_EMAIL") ?: "Не указано"
        val phone = intent.getStringExtra("EXTRA_PHONE") ?: "Не указано"

        findViewById<TextView>(R.id.tvProfileName).text = "${getString(R.string.label_name)} $name"
        findViewById<TextView>(R.id.tvProfileEmail).text = "${getString(R.string.label_email)} $email"
        findViewById<TextView>(R.id.tvProfilePhone).text = "${getString(R.string.label_phone)} $phone"

        findViewById<Button>(R.id.btnBackToMenu).setOnClickListener {
            startActivity(Intent(this, MenuActivity::class.java))
            finish()
        }
    }
}