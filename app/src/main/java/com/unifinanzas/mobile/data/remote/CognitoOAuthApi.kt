package com.unifinanzas.mobile.data.remote

import com.unifinanzas.mobile.data.remote.dto.CognitoTokenResponse
import retrofit2.Response
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.POST

/** Talks to Cognito's Hosted UI OAuth2 token endpoint — exchanges an authorization code for tokens. */
interface CognitoOAuthApi {
    @FormUrlEncoded
    @POST("oauth2/token")
    suspend fun exchangeCodeForToken(
        @Field("grant_type") grantType: String = "authorization_code",
        @Field("client_id") clientId: String,
        @Field("code") code: String,
        @Field("redirect_uri") redirectUri: String,
        @Field("code_verifier") codeVerifier: String
    ): Response<CognitoTokenResponse>
}
