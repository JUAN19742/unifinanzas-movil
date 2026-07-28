package com.unifinanzas.mobile.data.remote.dto

/** Matches the ErrorResponse shape both backend microservices return. */
data class ErrorResponse(
    val timestamp: String? = null,
    val status: Int? = null,
    val error: String? = null,
    val message: String? = null,
    val details: List<String>? = null
)
