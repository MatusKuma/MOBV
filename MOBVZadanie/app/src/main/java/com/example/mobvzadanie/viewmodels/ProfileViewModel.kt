package com.example.mobvzadanie.viewmodels

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mobvzadanie.data.DataRepository
import com.example.mobvzadanie.data.model.User
import kotlinx.coroutines.launch

class ProfileViewModel(private val dataRepository: DataRepository) : ViewModel() {

    private val _profileResult = MutableLiveData<String>()
    val profileResult: LiveData<String> get() = _profileResult

    private val _userResult = MutableLiveData<User?>()
    val userResult: LiveData<User?> get() = _userResult

    val sharingLocation = MutableLiveData<Boolean?>(null)

    val userName = MutableLiveData<String>()
    val userEmail = MutableLiveData<String>()
    val userId = MutableLiveData<String>()

    fun updateUserInfo(user: User?) {
        userName.postValue(user?.username ?: "")
        userId.postValue(user?.id ?: "")
    }


    fun loadUser(uid: String) {
        viewModelScope.launch {
            Log.d("UPLOAD_VM", "loadUser → requesting user $uid")

            val result = dataRepository.apiGetUser(uid)

            Log.d("UPLOAD_VM", "loadUser response → msg=${result.first}, user=${result.second}")

            _profileResult.postValue(result.first ?: "")
            _userResult.postValue(result.second)
        }
    }

    fun updateGeofence(lat: Double, lon: Double, radius: Double) {
        viewModelScope.launch {
            Log.d("UPLOAD_VM", "updateGeofence → lat=$lat lon=$lon radius=$radius")
            val ok = dataRepository.apiUpdateGeofence(lat, lon, radius)
            Log.d("UPLOAD_VM", "updateGeofence result: $ok")
        }
    }

    fun resetUserResult() {
        Log.d("UPLOAD_VM", "resetUserResult() called")
        _userResult.value = null
    }

    suspend fun deleteGeofence(): Boolean {
        Log.d("UPLOAD_VM", "deleteGeofence() called")
        val resp = dataRepository.apiRemoveGeofence()
        Log.d("UPLOAD_VM", "deleteGeofence response: $resp")
        return resp.contains("success", true)
    }

    fun getPhotoUrl(): String {
        val name = userResult.value?.photo
        val url = if (!name.isNullOrEmpty()) "https://upload.mcomputing.eu/$name" else ""
        Log.d("UPLOAD_VM", "getPhotoUrl → $url")
        return url
    }


    fun updateUserPhotoFromFragment(fullUrl: String) {
        val oldUser = _userResult.value
        if (oldUser != null) {
            // Ukladáme relatívnu cestu vrátane 'photos/'
            val path = fullUrl.substringAfter("https://upload.mcomputing.eu/")
            val updated = oldUser.copy(photo = path)
            _userResult.postValue(updated)
            Log.d("UPLOAD_VM", "updateUserPhotoFromFragment: updated user → $updated")
        }
    }


    fun deletePhoto() {
        Log.d("UPLOAD_VM", "deletePhoto() called")

        viewModelScope.launch {
            val result = dataRepository.apiDeletePhoto()

            Log.d("UPLOAD_VM", "apiDeletePhoto returned → msg=${result.first}, user=${result.second}")

            _profileResult.postValue(result.first)
            _userResult.postValue(result.second)

            Log.d("UPLOAD_VM", "User after delete → ${_userResult.value}")
        }
    }


}