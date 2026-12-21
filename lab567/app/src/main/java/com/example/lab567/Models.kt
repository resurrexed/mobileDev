package com.example.lab567

data class User(
    val id: Int = 0,
    val login: String,
    val pass: String,
    val fullName: String,
    val birthDate: String,
    val gender: String,
    val avatarPath: String? = null,
    val isAdmin: Boolean = false,
    val isDarkTheme: Boolean = false,
)

enum class Screen {
    WELCOME,
    REGISTER,
    MENU,
    PROFILE,
    SETTINGS,
    ADMIN,
    AUTH_LOGS,
    GAME
}