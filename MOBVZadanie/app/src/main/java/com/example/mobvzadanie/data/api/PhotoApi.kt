package com.example.mobvzadanie.data.api

import android.content.Context
import com.example.mobvzadanie.data.api.helpers.AuthInterceptor
import com.example.mobvzadanie.data.api.helpers.TokenAuthenticator
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.DELETE
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
data class PhotoResponse(
    val id: Int,
    val name: String,
    val photo: String
)
interface PhotoApi {

    @Multipart
    @POST("user/photo.php")
    suspend fun uploadImage(
        @Part image: MultipartBody.Part
    ): Response<PhotoResponse>

    @DELETE("photo.php")
    suspend fun deletePhoto(
    ): Response<PhotoResponse>


    companion object {
        fun create(context: Context): PhotoApi {

            val client = OkHttpClient.Builder()
                .addInterceptor(AuthInterceptor(context))
                .authenticator(TokenAuthenticator(context))
                .build()

            val retrofit = Retrofit.Builder()
                .baseUrl("https://upload.mcomputing.eu/")   // POZOR!
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()

            return retrofit.create(PhotoApi::class.java)
        }
    }
}