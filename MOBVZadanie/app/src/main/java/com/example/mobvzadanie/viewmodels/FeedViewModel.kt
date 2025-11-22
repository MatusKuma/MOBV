package com.example.mobvzadanie.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.mobvzadanie.R
import com.example.mobvzadanie.model.MyItem

class FeedViewModel : ViewModel() {
    private val _feedItems = MutableLiveData<List<MyItem>>()
    val feedItems: LiveData<List<MyItem>> get() = _feedItems

    fun updateItems(items: List<MyItem>) {
        _feedItems.value = items
    }

    fun addItem(item: MyItem){
        val currentList = _feedItems.value ?:emptyList()
        val updatedList = currentList + item
        _feedItems.value = updatedList
    }

    init {
        // Predvypĺňame testovacími dátami
        updateItems(
            listOf(
                MyItem(0, "Prvá položka"),
                MyItem(1, "Druhá položka"),
                MyItem(2,"Tretia položka")
            )
        )
    }
}
