package com.example.mobvzadanie.data

import com.example.mobvzadanie.data.api.MarsApiService
import com.example.mobvzadanie.model.MarsPhoto

class MarsRepository private constructor(private val service: MarsApiService) {
    companion object {
        @Volatile
        private var INSTANCE: MarsRepository? = null
        private val lock = Any()

        fun getInstance(): MarsRepository = INSTANCE ?: synchronized(lock) {
            INSTANCE ?: MarsRepository(MarsApiService.Companion.create()).also { INSTANCE = it }
        }
    }
    suspend fun getDataFromMars(): List<MarsPhoto>{
        return try {
            service.getMarsPhotos()
        } catch (e: Exception){
            e.printStackTrace()
            emptyList()
        }
    }

}