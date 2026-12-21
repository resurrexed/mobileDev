package com.example.lab3app

import android.app.DatePickerDialog
import android.os.Bundle
import android.util.Log
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import java.util.Calendar

class RegistrationActivity : AppCompatActivity() {
    private val TAG = "RegistrationActivity"

    // Набор встроенных системных картинок для аватара
    private val avatars = intArrayOf(
        android.R.drawable.sym_def_app_icon,
        android.R.drawable.ic_dialog_info,
        android.R.drawable.ic_dialog_alert,
        android.R.drawable.ic_menu_camera,
        android.R.drawable.star_on
    )
    private var avatarIndex = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_registration)

        val ivAvatar = findViewById<ImageView>(R.id.ivAvatar)
        val etLogin = findViewById<EditText>(R.id.etLogin)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val etFio = findViewById<EditText>(R.id.etFio)
        val etBirthDate = findViewById<EditText>(R.id.etBirthDate)
        val rgGender = findViewById<RadioGroup>(R.id.rgGender)

        // Смена аватара по клику на картинку
        ivAvatar.setOnClickListener {
            avatarIndex = (avatarIndex + 1) % avatars.size
            ivAvatar.setImageResource(avatars[avatarIndex])
            Log.d(TAG, "Клик по аватару: выбран вариант №${avatarIndex + 1}")
        }

        // Смена аватара по кнопке
        findViewById<Button>(R.id.btnChooseAvatar).setOnClickListener {
            avatarIndex = (avatarIndex + 1) % avatars.size
            ivAvatar.setImageResource(avatars[avatarIndex])
            Log.d(TAG, "Кнопка 'Выбрать аватар': выбран вариант №${avatarIndex + 1}")
        }

        // Выбор даты рождения через DatePickerDialog
        etBirthDate.setOnClickListener {
            val c = Calendar.getInstance()
            DatePickerDialog(this, { _, year, month, day ->
                val date = String.format("%02d.%02d.%04d", day, month + 1, year)
                etBirthDate.setText(date)
                Log.d(TAG, "Выбрана дата рождения: $date")
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show()
            Log.d(TAG, "Открыт диалог выбора даты")
        }

        // Лог выбора пола
        rgGender.setOnCheckedChangeListener { _, checkedId ->
            val gender = when (checkedId) {
                R.id.rbMale -> getString(R.string.gender_male)
                R.id.rbFemale -> getString(R.string.gender_female)
                else -> "не выбран"
            }
            Log.d(TAG, "Выбран пол: $gender")
        }

        // Кнопка регистрации — собирает все поля и пишет в лог
        findViewById<Button>(R.id.btnRegister).setOnClickListener {
            val gender = when (rgGender.checkedRadioButtonId) {
                R.id.rbMale -> getString(R.string.gender_male)
                R.id.rbFemale -> getString(R.string.gender_female)
                else -> "не выбран"
            }
            Log.d(TAG, "Нажата кнопка 'Зарегистрироваться'")
            Log.d(TAG, "Логин: ${etLogin.text}")
            Log.d(TAG, "Пароль: ${etPassword.text}")
            Log.d(TAG, "ФИО: ${etFio.text}")
            Log.d(TAG, "Дата рождения: ${etBirthDate.text}")
            Log.d(TAG, "Пол: $gender")
            Log.d(TAG, "Аватар: вариант №${avatarIndex + 1}")
            Toast.makeText(this, "Данные выведены в лог", Toast.LENGTH_SHORT).show()
        }
    }
}