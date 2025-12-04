package com.example.mobvzadanie.db

import android.util.Log
import androidx.lifecycle.LiveData
import com.example.mobvzadanie.db.entities.GeofenceEntity
import com.example.mobvzadanie.db.entities.UserEntity

class LocalCache(private val dao: DbDao) {

    suspend fun logoutUser() {
        deleteUserItems()
    }

    suspend fun insertUserItems(items: List<UserEntity>) {
        dao.insertUserItems(items)
    }

    fun getUserItem(uid: String): LiveData<UserEntity?> {
        return dao.getUserItem(uid)
    }

    fun getUserByName(name: String): LiveData<UserEntity> {
        return dao.getUserByName(name)
    }

    fun getUsers(): LiveData<List<UserEntity>?> = dao.getUsers()

    suspend fun deleteUserItems() {
        dao.deleteUserItems()
    }

    suspend fun getUsersList(): List<UserEntity>? = dao.getUsersList()

    suspend fun insertGeofence(item: GeofenceEntity) {
        dao.insertGeofence(item)
        Log.d("Geofence","inserted LocalCache")
    }

}