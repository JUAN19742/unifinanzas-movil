package com.unifinanzas.mobile.data.remote.dto

data class UserResponse(
    val id: Long,
    val cognitoSub: String,
    val email: String?,
    val name: String,
    val createdAt: String,
    val active: Boolean
)
