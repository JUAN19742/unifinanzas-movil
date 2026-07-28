package com.unifinanzas.mobile.data.repository

import com.unifinanzas.mobile.data.remote.UsersApi
import com.unifinanzas.mobile.data.remote.dto.UserResponse
import com.unifinanzas.mobile.util.ApiResult
import com.unifinanzas.mobile.util.safeCall

class UserRepository(private val api: UsersApi) {
    suspend fun getMyProfile(): ApiResult<UserResponse> = safeCall { api.getMyProfile() }
}
