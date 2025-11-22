package com.example.mobvzadanie.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mobvzadanie.data.MarsRepository
import com.example.mobvzadanie.model.MarsPhoto
import kotlinx.coroutines.launch

class MarsViewModel(private val repository: MarsRepository) : ViewModel(){
    private val _photos = MutableLiveData<List<MarsPhoto>>()
    val photos: LiveData<List<MarsPhoto>> get() = _photos

    fun loadMarsPhotos(){
        viewModelScope.launch {
            val result = repository.getDataFromMars()
            _photos.postValue(result)
        }
    }

    fun clearPhotos(){
        _photos.value = emptyList()
    }
 }