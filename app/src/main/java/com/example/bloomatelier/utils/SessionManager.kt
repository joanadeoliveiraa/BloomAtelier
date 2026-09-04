package com.example.bloomatelier.utils

import android.content.Context

class SessionManager(context: Context) {

    private val prefs = context.getSharedPreferences("BloomAtelierSession", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_LOGGED_IN = "logged_in"
        private const val KEY_USERNAME = "username"
    }

    fun login(username: String) {
        prefs.edit()
            .putBoolean(KEY_LOGGED_IN, true)
            .putString(KEY_USERNAME, username)
            .apply()
    }


    fun isLoggedIn(): Boolean {
        return prefs.getBoolean(KEY_LOGGED_IN, false)
    }


    fun getUsername(): String {
        return prefs.getString(KEY_USERNAME, "") ?: ""
    }


    fun logout() {
        prefs.edit().clear().apply()
    }
}