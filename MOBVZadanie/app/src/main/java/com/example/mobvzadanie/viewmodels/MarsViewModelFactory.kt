package com.example.mobvzadanie.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.mobvzadanie.data.MarsRepository

class MarsViewModelFactory(private val repository: MarsRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MarsViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MarsViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
