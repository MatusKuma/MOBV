package com.example.mobvzadanie.data

import android.content.Context
import android.net.Uri
import com.example.mobvzadanie.config.AppConfig
import com.example.mobvzadanie.data.api.ApiService
import com.example.mobvzadanie.data.api.PhotoApi
import com.example.mobvzadanie.data.api.model.ChangePasswordRequest
import com.example.mobvzadanie.data.api.model.UserLoginRequest
import com.example.mobvzadanie.data.api.model.UserRegistrationRequest
import com.example.mobvzadanie.data.model.User
import com.example.mobvzadanie.db.AppRoomDatabase
import com.example.mobvzadanie.db.LocalCache
import com.example.mobvzadanie.db.entities.UserEntity
import com.google.gson.Gson
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.Request
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import org.json.JSONObject
import java.io.File
import java.io.IOException
import kotlin.jvm.java

class DataRepository private constructor(
    private val service: ApiService,
    private val cache: LocalCache,
    private val context: Context,
    private val PhotoService: PhotoApi
) {
    companion object {
        const val TAG = "DataRepository"

        @Volatile
        private var INSTANCE: DataRepository? = null
        private val lock = Any()

        fun getInstance(context: Context): DataRepository =
            INSTANCE ?: synchronized(lock) {
                INSTANCE
                    ?: DataRepository(
                        ApiService.create(context),
                        LocalCache(AppRoomDatabase.getInstance(context).appDao()),context,
                        PhotoApi.create(context)
                    ).also { INSTANCE = it }
            }
    }

    suspend fun apiRegisterUser(
        username: String,
        email: String,
        password: String
    ): Pair<String, User?> {
        if (username.isEmpty()) {
            return "Username can not be empty" to null
        }
        if (email.isEmpty()) {
            return "Email can not be empty" to null
        }
        if (password.isEmpty()) {
            return "Password can not be empty" to null
        }

        try {
            val response = service.registerUser(UserRegistrationRequest(username, email, password))
            if (response.isSuccessful) {
                response.body()?.let { json_response ->
                    // --- kontrola existencie username/email ---
                    when (json_response.uid) {
                        "-1" -> return "Username already exists, choose another" to null
                        "-2" -> return "Email already exists, choose another" to null
                    }

                    // --- všetko OK, vytvoríme používateľa ---
                    val user = User(
                        username,
                        email,
                        json_response.uid,
                        json_response.access,
                        json_response.refresh
                    )

                    PreferenceData.getInstance().putUser(context, user)
                    return "" to user
                }
            }
            return "Failed to create user" to null
        } catch (ex: IOException) {
            ex.printStackTrace()
            return "Check internet connection. Failed to create user." to null
        } catch (ex: Exception) {
            ex.printStackTrace()
        }
        return "Fatal error. Failed to create user." to null
    }


    suspend fun apiLoginUser(
        username: String,
        password: String
    ): Pair<String, User?> {
        if (username.isEmpty()) return Pair("Username can not be empty", null)
        if (password.isEmpty()) return Pair("Password can not be empty", null)

        try {
            val response = service.loginUser(UserLoginRequest(username, password))
            if (response.isSuccessful) {
                response.body()?.let { json_response ->
                    if (json_response.uid == "-1") {
                        return Pair("Wrong password or username.", null)
                    }

                    // uložiť access a refresh token samostatne
                    PreferenceData.getInstance().saveAccessToken(context, json_response.access)
                    PreferenceData.getInstance().saveRefreshToken(context, json_response.refresh)

                    // vytvoríme a uložíme používateľa (bez tokenov)
                    val user = User(
                        username,
                        email = "",
                        json_response.uid,
                        json_response.access,   // tokeny už máme uložené zvlášť
                        json_response.refresh
                    )
                    PreferenceData.getInstance().putUser(context, user)

                    return Pair("", user)
                }
            }
            return Pair("Failed to login user", null)
        } catch (ex: IOException) {
            ex.printStackTrace()
            return Pair("Check internet connection. Failed to login user.", null)
        } catch (ex: Exception) {
            ex.printStackTrace()
        }
        return Pair("Fatal error. Failed to login user.", null)
    }

    suspend fun apiChangePassword(oldPassword: String, newPassword: String): Pair<String, Boolean> {
        return try {
            val response = service.changePassword(ChangePasswordRequest(oldPassword, newPassword))
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null && body.status == "success") {
                    "" to true
                } else {
                    "Nepodarilo sa zmeniť heslo" to false
                }
            } else {
                "Chyba servera: HTTP ${response.code()}" to false
            }
        } catch (ex: Exception) {
            ex.printStackTrace()
            "Fatal error. Skontrolujte pripojenie." to false
        }
    }

    suspend fun apiResetPassword(email: String): Pair<String, Boolean> {
        return try {
            val response = service.resetPassword(mapOf("email" to email))
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null && body["status"] == "success") {
                    Pair("", true)
                } else {
                    Pair(body?.get("message") ?: "Failed to reset password", false)
                }
            } else {
                Pair("HTTP ${response.code()}", false)
            }
        } catch (ex: Exception) {
            ex.printStackTrace()
            Pair("Fatal error. Failed to reset password.", false)
        }
    }

    suspend fun uploadImage(imageUri: Uri) {

        val file = File(imageUri.path ?: "")
        val requestFile = RequestBody.create("image/jpg".toMediaTypeOrNull(), file)

        val body = MultipartBody.Part.createFormData("image", file.name, requestFile)

        // Call the uploadImage method
        PhotoService.uploadImage(body)

    }

    suspend fun deleteUserPhoto(context: Context): Pair<String, Boolean> {
        return try {
            val token = PreferenceData.getInstance().getAccessToken(context)?.let { "Bearer $it" }
                ?: return Pair("Chýba access token", false)

            val response = PhotoApi.create(context).deletePhoto(token, AppConfig.API_KEY)

            if (response.isSuccessful && response.body() != null) {
                PreferenceData.getInstance().saveProfilePhoto(context, "")
                Pair("Fotka bola odstránená", true)
            } else {
                Pair("Chyba pri odstraňovaní fotky", false)
            }

        } catch (e: Exception) {
            Pair("Sieťová chyba: ${e.message}", false)
        }
    }






    suspend fun apiGetUser(
        uid: String
    ): Pair<String, User?> {
        try {
            val response = service.getUser(uid)

            if (response.isSuccessful) {
                response.body()?.let {
                    val user = User(it.name, "", it.id, "", "", it.photo)
                    cache.insertUserItems(
                        listOf(
                            UserEntity(
                                user.id, user.username, "", 0.0, 0.0, 0.0, ""
                            )
                        )
                    )
                    return Pair("", user)
                }
            }

            return Pair("Failed to load user", null)
        } catch (ex: IOException) {
            ex.printStackTrace()
            return Pair("Check internet connection. Failed to load user.", null)
        } catch (ex: Exception) {
            ex.printStackTrace()
        }
        return Pair("Fatal error. Failed to load user.", null)
    }

    suspend fun apiGeofenceUsers(): String {
        try {
            val response = service.listGeofence()

            if (response.isSuccessful) {
                response.body()?.let { resp ->
                    val users = resp.list.map {
                        UserEntity(
                            it.uid, it.name, it.updated,
                            resp.me.lat, resp.me.lon, it.radius,
                            it.photo
                        )
                    }

                    cache.insertUserItems(users)

                    return ""
                }
            }

            return "Failed to load user"
        } catch (ex: IOException) {
            ex.printStackTrace()
            return "Check internet connection. Failed to load user."
        } catch (ex: Exception) {
            ex.printStackTrace()
        }
        return "Fatal error. Failed to load user."
    }

    fun getUsers() = cache.getUsers()
}