package com.example.mobvzadanie.data

import android.content.Context
import android.net.Uri
import android.util.Log
import com.example.mobvzadanie.data.api.ApiService
import com.example.mobvzadanie.data.api.PhotoApi
import com.example.mobvzadanie.data.model.User
import com.example.mobvzadanie.db.AppRoomDatabase
import com.example.mobvzadanie.db.LocalCache
import com.example.mobvzadanie.db.entities.GeofenceEntity
import com.example.mobvzadanie.db.entities.UserEntity
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okio.IOException
import java.io.File

class DataRepository private constructor(
    private val service: ApiService,
    private val cache: LocalCache,
    private val context: Context,
    private val photoService: PhotoApi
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
                        ApiService.Companion.create(context),
                        LocalCache(AppRoomDatabase.Companion.getInstance(context).appDao()),context,
                        PhotoApi.Companion.create(context)
                    ).also { INSTANCE = it }
            }
    }

    suspend fun apiRegisterUser(
        username: String,
        email: String,
        password: String
    ): Pair<String, User?> {
        if (username.isEmpty()) {
            return Pair("Username can not be empty", null)
        }
        if (email.isEmpty()) {
            return Pair("Email can not be empty", null)
        }
        if (password.isEmpty()) {
            return Pair("Password can not be empty", null)
        }

        try {
            val response = service.registerUser(ApiService.UserRegistration(username, email, password))
            if (response.isSuccessful) {
                response.body()?.let { json_response ->
                    return Pair(
                        "",
                        User(
                            username,
                            email,
                            json_response.uid,
                            json_response.access,
                            json_response.refresh
                        )
                    )
                }
            }
            return Pair("Failed to create user", null)
        } catch (ex: IOException) {
            ex.printStackTrace()
            return Pair("Check internet connection. Failed to create user.", null)
        } catch (ex: Exception) {
            ex.printStackTrace()
        }
        return Pair("Fatal error. Failed to create user.", null)
    }

    suspend fun apiLoginUser(
        username: String,
        password: String
    ): Pair<String, User?> {
        if (username.isEmpty()) {
            return Pair("Username can not be empty", null)
        }
        if (password.isEmpty()) {
            return Pair("Password can not be empty", null)
        }

        try {
            val response = service.loginUser(ApiService.UserLoginRequest(username, password))
            Log.d("api", "Response code: ${response.code()}, Response body: ${response.body()}, Response message: ${response.message()}")
            if (response.isSuccessful) {
                response.body()?.let { json_response ->
                    if (json_response.uid == "-1") {
                        return Pair("Wrong password or username.", null)
                    }
                    return Pair(
                        "",
                        User(
                            username,
                            "",
                            json_response.uid,
                            json_response.access,
                            json_response.refresh
                        )
                    )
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

    suspend fun apiUpdateGeofence(lat: Double, lon: Double, radius: Double): String {
        cache.insertGeofence(GeofenceEntity(lat, lon, radius))
        try {
            val geofenceRequest = ApiService.GeofenceRequest(lat, lon, radius)
            val response = service.updateGeofence(geofenceRequest)

            return if (response.isSuccessful && response.body()?.success == true) {
                Log.d("DateRepo", response.toString() + response.body().toString())
                ""
            } else {
                Log.d("DataRepo", response.toString())
                "Failed to update geofence"
            }
        } catch (ex: IOException) {
            ex.printStackTrace()
            return "Check internet connection. Failed to update geofence."
        } catch (ex: Exception) {
            ex.printStackTrace()
            return "Fatal error. Failed to update geofence."
        }
    }

    suspend fun apiGetUser(
        uid: String
    ): Pair<String, User?> {
        try {
            val response = service.getUser(uid)

            if (response.isSuccessful) {
                response.body()?.let {
                    return Pair("", User(it.name, "", it.id, "", "", it.photo))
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

    suspend fun apiListGeofence(): String {
        try {
            val response = service.listGeofence()

            if (response.isSuccessful) {
                cache.deleteUserItems()
                Log.d("DataRepo",response.body().toString())
                response.body()?.list?.let {
                    val users = it.map {
                        UserEntity(
                            it.uid,
                            it.name,
                            it.updated,
                            response.body()!!.me.lat,
                            response.body()!!.me.lon,
                            it.radius,
                            it.photo
                        )
                    }
                    cache.insertUserItems(users)
                    return ""
                }
            }

            return "Failed to load users"
        } catch (ex: IOException) {
            ex.printStackTrace()
            return "Check internet connection. Failed to load users."
        } catch (ex: Exception) {
            ex.printStackTrace()
        }
        return "Fatal error. Failed to load users."
    }

    fun getUsers() = cache.getUsers()
    suspend fun delUsers() = cache.deleteUserItems()
    suspend fun getUsersList() = cache.getUsersList()
    suspend fun getUserByName(name: String) = cache.getUserByName(name)

    suspend fun apiRemoveGeofence(): String {
        try {
            val response = service.deleteGeofence()

            return if (response.isSuccessful && response.body()?.success == true) {
                ""
            } else {
                "Failed to remove geofence"
            }
        } catch (ex: IOException) {
            ex.printStackTrace()
            return "Check internet connection. Failed to remove geofence."
        } catch (ex: Exception) {
            ex.printStackTrace()
            return "Fatal error. Failed to remove geofence."
        }
    }

    suspend fun changePassword(oldPassword: String, newPassword: String): String {
        if (oldPassword.isEmpty()) {
            return "Old password can not be empty"
        }
        if (newPassword.isEmpty()) {
            return "New password can not be empty"
        }

        try{
            val response = service.changePassword(
                ApiService.ChangePasswordRequest(
                    oldPassword,
                    newPassword
                )
            )

            Log.d("DataRepository", response.toString())

            if (response.isSuccessful) {
                response.body()?.let {
                    return it.status
                }
            }

            return "Failed to change password"
        }catch (ex: IOException) {
            ex.printStackTrace()
            return "Check internet connection. Failed to change password."
        } catch (ex: Exception) {
            ex.printStackTrace()
        }
        return "Fatal error. Failed to change password."

    }

    suspend fun resetPassword(email: String):Pair<String, String?> {
        if (email.isEmpty()){
            return Pair("Email cannot be empty",null)
        }
        try {
            val response = service.resetPassword(ApiService.ResetPasswordRequest(email));
            if (response.isSuccessful) {
                response.body()?.let {
                    return Pair(it.status, it.message)
                }
            }

            return Pair("Failed to reset password", null)
        } catch (ex: IOException) {
            ex.printStackTrace()
            return Pair("Check internet connection. Failed to reset password.",null)
        } catch (ex: Exception) {
            ex.printStackTrace()
        }
        return Pair("Fatal error. Failed to load users.",null)
    }

    suspend fun uploadImage(imageUri: Uri): String {
        val file = File(imageUri.path ?: "")
        val requestFile = file.asRequestBody("image/jpeg".toMediaTypeOrNull())
        val body = MultipartBody.Part.createFormData("image", file.name, requestFile)

        val response = photoService.uploadImage(body)

        if (response.isSuccessful && response.body() != null) {
            val serverPhotoUrl = resolvePhotoUrl(response.body()!!.photo) // Vyrieši relatívnu URL na full URL
            // Uložíme URL zo servera
            PreferenceData.Companion.getInstance().saveProfilePhoto(context, serverPhotoUrl)
            return serverPhotoUrl
        } else {
            throw Exception("Upload failed")
        }
    }

    fun resolvePhotoUrl(relative: String): String {
        return "https://upload.mcomputing.eu/${relative.removePrefix("../")}"
    }
    suspend fun deleteUserPhoto(context: Context): Pair<String, Boolean> {
        return try {
            val response = photoService.deletePhoto()

            if (response.isSuccessful && response.body() != null) {
                // Uložíme prázdny string namiesto null
                PreferenceData.Companion.getInstance().saveProfilePhoto(context, "")
                "Fotka bola odstránená" to true
            } else {
                "Chyba pri odstraňovaní fotky" to false
            }

        } catch (e: Exception) {
            "Sieťová chyba: ${e.message}" to false
        }
    }

    suspend fun apiUploadPhoto(uri: Uri): Pair<String, User?> {
        try {
            // 1️⃣ Konvertovať URI na temp file
            val inputStream = context.contentResolver.openInputStream(uri)
                ?: return "Chyba: inputStream = null" to null

            val tempFile = File(context.cacheDir, "upload_${System.currentTimeMillis()}.jpg")
            tempFile.outputStream().use { out -> inputStream.copyTo(out) }

            // 2️⃣ Vytvoriť MultipartBody
            val requestFile = tempFile.asRequestBody("image/jpeg".toMediaTypeOrNull())
            val body = MultipartBody.Part.createFormData("image", tempFile.name, requestFile)

            // 3️⃣ Zavolať upload
            val response = service.uploadImage(body)

            return if (response.isSuccessful && response.body() != null) {
                val user = response.body()
                // uložiť URL fotky do preference
                PreferenceData.Companion.getInstance().saveProfilePhoto(context, resolvePhotoUrl(user!!.photo))
                "Fotka úspešne nahratá" to user
            } else {
                "Chyba pri nahrávaní" to null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            return "Chyba pri nahrávaní: ${e.message}" to null
        }
    }
    suspend fun apiDeletePhoto(): Pair<String, User?> {
        val response = service.deleteImage()
        return if (response.isSuccessful) {
            Pair("Fotka úspešne vymazaná", response.body())
        } else {
            Pair("Chyba pri vymazávaní", null)
        }
    }

//    private fun hashPassword(password: String): String {
//        val bytes = MessageDigest.getInstance("SHA-256").digest(password.toByteArray())
//        return bytes.joinToString("") { "%02x".format(it) }
//    }
}