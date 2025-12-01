package com.example.mobvzadanie.data

import android.content.Context
import android.content.SharedPreferences
import com.example.mobvzadanie.config.AppConfig
import com.example.mobvzadanie.data.model.User

class PreferenceData private constructor() {

    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    // --- VŠETKO CLEAR ---
    fun clearData(context: Context) {
        getPrefs(context).edit().clear().apply()
    }

    // --- USER ---
    fun putUser(context: Context, user: User?) {
        val editor = getPrefs(context).edit()
        if (user != null) editor.putString(KEY_USER, user.toJson())
        else editor.remove(KEY_USER)
        editor.apply()
    }

    fun getUser(context: Context): User? {
        val json = getPrefs(context).getString(KEY_USER, null) ?: return null
        return User.fromJson(json)
    }

    // --- SHARING ---
    fun putSharing(context: Context, sharing: Boolean) {
        getPrefs(context).edit().putBoolean(KEY_SHARING, sharing).apply()
    }

    fun getSharing(context: Context): Boolean {
        return getPrefs(context).getBoolean(KEY_SHARING, false)
    }

    // --- PASSWORD RESET FLAG ---
    fun setPasswordResetRequested(context: Context, requested: Boolean) {
        getPrefs(context).edit().putBoolean(KEY_PASSWORD_RESET, requested).apply()
    }

    fun isPasswordResetRequested(context: Context): Boolean {
        return getPrefs(context).getBoolean(KEY_PASSWORD_RESET, false)
    }

    // --- PROFILE PHOTO ---
    fun saveProfilePhoto(context: Context, url: String) {
        val prefs = context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
        prefs.edit().putString("profile_photo", url).apply()
    }

    fun getProfilePhoto(context: Context): String? {
        val prefs = context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
        return prefs.getString("profile_photo", null)
    }


    // --- TOKENS ---
    fun saveAccessToken(context: Context, token: String) {
        getPrefs(context).edit().putString(KEY_ACCESS_TOKEN, token).apply()
    }

    fun getAccessToken(context: Context): String? {
        return getPrefs(context).getString(KEY_ACCESS_TOKEN, null)
    }

    fun saveRefreshToken(context: Context, token: String) {
        getPrefs(context).edit().putString(KEY_REFRESH_TOKEN, token).apply()
    }

    fun getRefreshToken(context: Context): String? {
        return getPrefs(context).getString(KEY_REFRESH_TOKEN, null)
    }

    companion object {
        @Volatile
        private var INSTANCE: PreferenceData? = null
        private val lock = Any()

        fun getInstance(): PreferenceData =
            INSTANCE ?: synchronized(lock) {
                INSTANCE ?: PreferenceData().also { INSTANCE = it }
            }

        private const val PREFS_NAME = "APP_PREFS"  // jednotné meno pre všetky preferencie
        private const val KEY_USER = "userKey"
        private const val KEY_SHARING = "sharingKey"
        private const val KEY_PASSWORD_RESET = "password_reset_requested"
        private const val KEY_PROFILE_PHOTO = "profile_photo"
        private const val KEY_ACCESS_TOKEN = "access_token"
        private const val KEY_REFRESH_TOKEN = "refresh_token"
    }
}
