package com.example.mobvzadanie.viewmodels

import android.location.Location
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mobvzadanie.data.DataRepository
import com.example.mobvzadanie.db.entities.UserEntity
import kotlinx.coroutines.launch

class MapViewModel(private val dataRepository: DataRepository) : ViewModel() {

    val lat = MutableLiveData<Double>()
    val lon = MutableLiveData<Double>()
    val radius = MutableLiveData<Double>()

    init {
        radius.value = 100.0
    }

    private val _updateResult = MutableLiveData<String>()
    val updateResult: LiveData<String> get() = _updateResult

    private val _users = MutableLiveData<List<UserEntity>>()
    val users: LiveData<List<UserEntity>> get() = _users

    fun setLatLon(newLat: Double, newLon: Double) {
        Log.d("MapViewModel", "setLatLon called: $newLat, $newLon")
        if (hasMovedEnough(lat.value, lon.value, newLat, newLon)) {
            lat.value = newLat
            lon.value = newLon
            updateGeofence()
        }
    }

    private fun hasMovedEnough(oldLat: Double?, oldLon: Double?, newLat: Double, newLon: Double): Boolean {
        if (oldLat == null || oldLon == null) return true

        val result = FloatArray(1)
        Location.distanceBetween(oldLat, oldLon, newLat, newLon, result)

        return result[0] > 5   // aktualizuj iba pri zmene >5m
    }

    fun updateGeofence() {
        val latValue = lat.value ?: return
        val lonValue = lon.value ?: return
        val radiusValue = radius.value ?: return

        viewModelScope.launch {
            Log.d("MapViewModel", "Updating geofence at $latValue, $lonValue, radius=$radiusValue")
            val result = dataRepository.apiUpdateGeofence(latValue, lonValue, radiusValue)
            _updateResult.postValue(result)

            fetchUsersInGeofence()
        }
    }

    private fun fetchUsersInGeofence() {
        viewModelScope.launch {
            try {
                val latValue = lat.value ?: return@launch
                val lonValue = lon.value ?: return@launch
                val radiusValue = radius.value ?: return@launch

                Log.d("MapViewModel", "Fetching users in geofence...")
                val error = dataRepository.apiListGeofence()
                if (error.isNotEmpty()) {
                    Log.e("MapViewModel", "Error fetching users: $error")
                    _updateResult.postValue(error)
                }

                // Získame zoznam používateľov z cache
                val usersList = dataRepository.getUsersList()
                Log.d("MapViewModel", "Fetched ${usersList?.size ?: 0} users")

                _users.postValue(usersList ?: emptyList())

            } catch (e: Exception) {
                Log.e("MapViewModel", "Failed to fetch users: ${e.message}", e)
            }
        }
    }

    fun removeGeofence() {
        viewModelScope.launch {
            try {
                Log.d("MapViewModel", "Removing geofence...")
                val result = dataRepository.apiRemoveGeofence()
                _updateResult.postValue(result)

                // Po odstránení geofence vyčistíme používateľov
                _users.postValue(emptyList())
            } catch (e: Exception) {
                Log.e("MapViewModel", "Failed to remove geofence: ${e.message}", e)
            }
        }
    }
}