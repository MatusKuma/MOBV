package com.example.mobvzadanie.db

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.mobvzadanie.db.entities.GeofenceEntity
import com.example.mobvzadanie.db.entities.UserEntity

@Dao
interface DbDao {

    @Insert(onConflict = OnConflictStrategy.Companion.REPLACE)
    suspend fun insertUserItems(items: List<UserEntity>)

    @Insert(onConflict = OnConflictStrategy.Companion.REPLACE)
    suspend fun insertGeofence(item: GeofenceEntity)

    @Query("select * from users where uid=:uid")
    fun getUserItem(uid: String): LiveData<UserEntity?>

    @Query("select * from users")
    fun getUsers(): LiveData<List<UserEntity>?>
    @Query("select * from users")
    suspend fun getUsersList(): List<UserEntity>?
    @Query("delete from users")
    suspend fun deleteUserItems()

    @Query("SELECT * FROM users WHERE name = :userName")
    fun getUserByName(userName: String): LiveData<UserEntity>

}