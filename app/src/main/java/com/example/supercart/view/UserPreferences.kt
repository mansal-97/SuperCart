package com.example.supercart.view

import android.content.Context
import android.content.SharedPreferences

class UserPreferences(context: Context) {
    private val sharedPreferences: SharedPreferences =
        context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE)

    fun saveUser(
        userId: String,
        email: String,
        password: String,
        fullName: String = "",
        mobileNo: String = ""
    ) {
        val editor = sharedPreferences.edit()
        editor.putString("userId", userId)
        editor.putString("email", email)
        editor.putString("password", password)
        editor.putString("fullName", fullName)
        editor.putString("mobileNo", mobileNo)
        editor.putBoolean("isLoggedIn", true)
        editor.apply()
    }

    fun getUserEmail(): String? {
        return sharedPreferences.getString("email", "User")
    }
    fun getUserPassword(): String? {
        return sharedPreferences.getString("password", "User")
    }
    fun getUserId(): String? {
        return sharedPreferences.getString("userId", "1")
    }


    fun setLoggedIn(value: Boolean) {
        sharedPreferences.edit().putBoolean("isLoggedIn", value).apply()
    }

    fun isLoggedIn(): Boolean {
        return sharedPreferences.getBoolean("isLoggedIn", false)
    }

    fun logoutUser() {
        sharedPreferences.edit()
            .putBoolean("isLoggedIn", false)
            .remove("fullName")
            .remove("mobileNo")
            .apply()
    }

    fun getUserFullName(): String? {
        return sharedPreferences.getString("fullName", null)
    }

    fun getUserMobile(): String? {
        return sharedPreferences.getString("mobileNo", null)
    }

}
