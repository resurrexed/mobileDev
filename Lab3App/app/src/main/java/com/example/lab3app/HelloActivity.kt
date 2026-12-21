package com.example.lab3app

import android.os.Bundle
import android.util.Log
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class HelloActivity : AppCompatActivity() {
    private val TAG = "HelloActivity"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_helloact)

        val button1 = findViewById<Button>(R.id.button1)
        button1.setOnClickListener {
            button1.text = getString(R.string.btn_pressed)
            Log.d(TAG, "Кнопка нажата: текст изменен на НАЖАТО!")
        }
    }
}