package com.example.mobvzadanie.data

import android.content.Context
import android.content.SharedPreferences
import com.example.mobvzadanie.data.model.User

class PreferenceData private constructor() {

    private fun getSharedPreferences(context: Context?): SharedPreferences? {
        return context?.getSharedPreferences(
            shpKey, Context.MODE_PRIVATE
        )
    }

    fun clearData(context: Context?) {
        val sharedPref = getSharedPreferences(context) ?: return
        val editor = sharedPref.edit()
        editor.clear()
        editor.apply()
    }

    fun putUser(context: Context?, user: User?) {
        val sharedPref = getSharedPreferences(context) ?: return
        val editor = sharedPref.edit()
        user?.toJson()?.let {
            editor.putString(userKey, it)
        } ?: editor.remove(userKey)

        editor.apply()
    }

    fun getUser(context: Context?): User? {
        val sharedPref = getSharedPreferences(context) ?: return null
        val json = sharedPref.getString(userKey, null) ?: return null

        return User.Companion.fromJson(json)
    }
    fun putSharing(context: Context?, sharing: Boolean) {
        val sharedPref = getSharedPreferences(context) ?: return
        val editor = sharedPref.edit()
        editor.putBoolean(sharingKey, sharing)
        editor.apply()
    }

    fun getSharing(context: Context?): Boolean {
        val sharedPref = getSharedPreferences(context) ?: return false
        val sharing = sharedPref.getBoolean(sharingKey, false)

        return sharing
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

    fun putAccessToken(context: Context?, token: String?) {
        val sharedPref = getSharedPreferences(context) ?: return
        val editor = sharedPref.edit()
        token?.let {
            editor.putString("access_token", it)
        } ?: editor.remove("access_token")
        editor.apply()
    }

    fun getAccessToken(context: Context?): String? {
        val sharedPref = getSharedPreferences(context) ?: return null
        return sharedPref.getString("access_token", null)
    }

    fun putRefreshToken(context: Context?, token: String?) {
        val sharedPref = getSharedPreferences(context) ?: return
        val editor = sharedPref.edit()
        token?.let {
            editor.putString("refresh_token", it)
        } ?: editor.remove("refresh_token")
        editor.apply()
    }

    fun getRefreshToken(context: Context?): String? {
        val sharedPref = getSharedPreferences(context) ?: return null
        return sharedPref.getString("refresh_token", null)
    }
    companion object {
        @Volatile
        private var INSTANCE: PreferenceData? = null

        private val lock = Any()

        fun getInstance(): PreferenceData =
            INSTANCE ?: synchronized(lock) {
                INSTANCE
                    ?: PreferenceData().also { INSTANCE = it }
            }

        private const val shpKey = "com.example.mobvzadanie"
        private const val userKey = "userKey"
        private const val sharingKey = "sharingKey"
        private const val sharingKeyAuto = "sharingKeyAuto"
    }

}