package com.example.mobvzadanie.data.api.helpers

import android.content.Context
import android.util.Log
import com.example.mobvzadanie.data.PreferenceData
import com.example.mobvzadanie.data.api.ApiService
import com.example.mobvzadanie.data.model.User
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route

class TokenAuthenticator(val context: Context) : Authenticator {
    override fun authenticate(route: Route?, response: Response): Request? {
        if (response.code == 401) {
            Log.d("Token", "401 Unauthorized, trying to refresh token")

            val userItem = PreferenceData.getInstance().getUser(context)
            userItem?.let { user ->
                // Make the refresh token API call synchronously
                val tokenResponse = ApiService.create(context).refreshTokenBlocking(
                    ApiService.RefreshTokenRequest(user.refresh)
                ).execute()

                Log.d("Token", "Refresh token response: ${tokenResponse.body()?.toString()}")

                if (tokenResponse.isSuccessful) {
                    tokenResponse.body()?.let { newTokens ->
                        // Save the new tokens
                        val newUser = User(
                            user.username,
                            user.email,
                            user.id,
                            newTokens.access, // New access token
                            newTokens.refresh, // New refresh token
                            user.photo
                        )
                        PreferenceData.getInstance().putUser(context, newUser)

                        // Retry the original request with the new access token
                        return response.request.newBuilder()
                            .header("Authorization", "Bearer ${newTokens.access}")
                            .build()
                    }
                } else {
                    Log.d("Token", "Token refresh failed, logging out the user.")
                }
            }

            // Clear user data if refresh fails
            PreferenceData.getInstance().clearData(context)
            return null // Returning null will trigger a logout or a final error response
        }
        return null
    }
}