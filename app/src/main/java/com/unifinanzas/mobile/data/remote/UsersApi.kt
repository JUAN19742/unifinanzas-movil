package com.unifinanzas.mobile.data.remote

import com.unifinanzas.mobile.data.remote.dto.UserResponse
import retrofit2.Response
import retrofit2.http.GET

interface UsersApi {
    @GET("users/me")
    suspend fun getMyProfile(): Response<UserResponse>
}
