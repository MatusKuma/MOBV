package com.example.mobvzadanie.db

import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.mobvzadanie.db.entities.GeofenceEntity
import com.example.mobvzadanie.db.entities.UserEntity


@Dao
interface DbDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserItems(items: List<UserEntity>)

    @Query("SELECT * FROM users WHERE uid=:uid")
    fun getUserItem(uid: String): LiveData<UserEntity?>

    @Query("select * from users")
    fun getUsers(): LiveData<List<UserEntity>?>

    @Query("DELETE FROM users")
    suspend fun deleteUserItems()
    @Query("select * from users")
    suspend fun getUsersList(): List<UserEntity>?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGeofence(item: GeofenceEntity)
}