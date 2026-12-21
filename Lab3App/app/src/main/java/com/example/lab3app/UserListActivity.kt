package com.example.lab3app

import android.os.Bundle
import android.util.Log
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ListView
import androidx.appcompat.app.AppCompatActivity

class UserListActivity : AppCompatActivity() {
    private val TAG = "UserListActivity"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user_list)

        val textList = findViewById<ListView>(R.id.textList)
        val users = ArrayList<String>()
        users.add("Иванов Иван")
        users.add("Петров Петр")
        users.add("Сидорова Анна")

        val textAdapter = ArrayAdapter(this, R.layout.item, R.id.itemContent, users)
        textList.adapter = textAdapter
        Log.d(TAG, "Адаптер установлен, элементов: ${users.size}")

        findViewById<Button>(R.id.buttonAdd).setOnClickListener {
            val newUser = "Пользователь ${users.size + 1}"
            users.add(newUser)
            textAdapter.notifyDataSetChanged()
            Log.d(TAG, "Кнопка 'Добавить': добавлен '$newUser', всего: ${users.size}")
        }

        textList.setOnItemClickListener { _, _, position, _ ->
            Log.d(TAG, "Выбран пользователь: ${users[position]} (позиция $position)")
        }
    }
}