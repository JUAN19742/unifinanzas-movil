package com.unifinanzas.mobile.data.remote.dto

/**
 * The OAuth2 /oauth2/token endpoint returns snake_case fields — a different
 * shape than the AWS-specific InitiateAuth API (PascalCase). This is the
 * standard OAuth2 token response format.
 */
data class CognitoTokenResponse(
    val access_token: String,
    val id_token: String?,
    val refresh_token: String?,
    val expires_in: Int,
    val token_type: String
)
