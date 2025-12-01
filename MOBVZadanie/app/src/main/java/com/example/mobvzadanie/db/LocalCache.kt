package venaka.bioapp.data.db

import androidx.lifecycle.LiveData
import com.example.mobvzadanie.db.DbDao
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

    suspend fun getUsersList(): List<UserEntity>? = dao.getUsersList()

    suspend fun deleteUserItems() {
        dao.deleteUserItems()
    }
    suspend fun insertGeofence(item: GeofenceEntity) {
        dao.insertGeofence(item)
    }

    fun getUsers(): LiveData<List<UserEntity>?> = dao.getUsers()

}