package com.example.pizzashop.utils

import android.content.Context
import android.content.SharedPreferences

class AuthManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("auth", Context.MODE_PRIVATE)

    fun register(email: String, password: String, name: String, phone: String): Boolean {
        // Проверяем, не зарегистрирован ли уже email
        if (prefs.contains(email)) return false
        prefs.edit()
            .putString("${email}_password", password)
            .putString("${email}_name", name)
            .putString("${email}_phone", phone)
            .putBoolean("${email}_logged", false)
            .apply()
        return true
    }

    fun login(email: String, password: String): Boolean {
        val savedPassword = prefs.getString("${email}_password", null)
        return savedPassword != null && savedPassword == password
    }

    fun saveLoggedInUser(email: String) {
        prefs.edit().putString("logged_in_user", email).apply()
    }

    fun getLoggedInUser(): String? = prefs.getString("logged_in_user", null)

    fun logout() {
        prefs.edit().remove("logged_in_user").apply()
    }

    fun getUserData(email: String): Triple<String?, String?, String?> {
        val name = prefs.getString("${email}_name", null)
        val phone = prefs.getString("${email}_phone", null)
        return Triple(name, phone, email)
    }
}