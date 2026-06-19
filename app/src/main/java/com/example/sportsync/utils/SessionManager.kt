package com.example.sportsync.utils

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("SportSyncPrefs", Context.MODE_PRIVATE)

    companion object {
        private const val IS_LOGGED_IN = "is_logged_in"
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_USER_EMAIL = "user_email"
        private const val KEY_LOGIN_TYPE = "login_type"
        private const val KEY_USER_TYPE = "user_type" // "ATHLETE" or "ADMIN"
    }

    fun createLoginSession(name: String, email: String, loginType: String, userType: String) {
        val editor = prefs.edit()
        editor.putBoolean(IS_LOGGED_IN, true)
        editor.putString(KEY_USER_NAME, name)
        editor.putString(KEY_USER_EMAIL, email)
        editor.putString(KEY_LOGIN_TYPE, loginType)
        editor.putString(KEY_USER_TYPE, userType)
        editor.apply()
    }

    fun isLoggedIn(): Boolean = prefs.getBoolean(IS_LOGGED_IN, false)

    fun getUserName(): String? = prefs.getString(KEY_USER_NAME, null)

    fun getUserEmail(): String? = prefs.getString(KEY_USER_EMAIL, null)

    fun getLoginType(): String? = prefs.getString(KEY_LOGIN_TYPE, null)

    fun getUserType(): String? = prefs.getString(KEY_USER_TYPE, null)

    fun logoutUser() {
        val editor = prefs.edit()
        editor.clear()
        editor.apply()
    }
}
