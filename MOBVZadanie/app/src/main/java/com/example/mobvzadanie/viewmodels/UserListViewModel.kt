package com.example.mobvzadanie.viewmodels

import androidx.lifecycle.*
import com.example.mobvzadanie.data.DataRepository
import com.example.mobvzadanie.db.entities.UserEntity
import com.example.mobvzadanie.utils.Evento
import kotlinx.coroutines.launch

class UserListViewModel(private val repository: DataRepository) : ViewModel() {

    val feed_items: LiveData<List<UserEntity>?> =
        liveData {
            loading.postValue(true)
            repository.apiListGeofence()
            loading.postValue(false)
            emitSource(repository.getUsers())
        }

    val loading = MutableLiveData(false)

    private val _message = MutableLiveData<Evento<String>>()
    val message: LiveData<Evento<String>>
        get() = _message

    fun updateItems() {
        viewModelScope.launch {
            loading.postValue(true)
            _message.postValue(Evento(repository.apiListGeofence()))
            loading.postValue(false)
        }
    }
}
