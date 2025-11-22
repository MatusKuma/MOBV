package com.example.mobvzadanie.data.api


import retrofit2.http.GET
import com.example.mobvzadanie.model.MarsPhoto
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

interface MarsApiService {

    @GET("photos")
    suspend fun getMarsPhotos(): List<MarsPhoto>

    companion object{
        fun create(): MarsApiService{
            val retrofit = Retrofit.Builder()
                .baseUrl("https://android-kotlin-fun-mars-server.appspot.com/")
                .addConverterFactory(GsonConverterFactory.create())
                .build()
            return retrofit.create(MarsApiService::class.java)
        }
    }
}