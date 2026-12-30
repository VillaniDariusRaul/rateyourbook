package com.example.rateyourbook.data.local

import android.content.Context

class TokenManager(context: Context) {

    private val preferences = context.getSharedPreferences(
        "rate_your_book_auth",
        Context.MODE_PRIVATE
    )

    fun saveToken(token: String) {
        preferences.edit()
            .putString("jwt_token", token)
            .apply()
    }

    fun getToken(): String? {
        return preferences.getString("jwt_token", null)
    }

    fun saveRefreshToken(token: String) {
        preferences.edit()
            .putString("refresh_token", token)
            .apply()
    }

    fun getRefreshToken(): String? {
        return preferences.getString("refresh_token", null)
    }

    fun saveUsername(username: String) {
        preferences.edit()
            .putString("username", username)
            .apply()
    }

    fun getUsername(): String? {
        return preferences.getString("username", null)
    }

    fun clearToken() {
        preferences.edit()
            .remove("jwt_token")
            .remove("refresh_token")
            .remove("username")
            .apply()
    }
}