package com.unifinanzas.mobile.data.auth

import com.unifinanzas.mobile.data.remote.ApiConfig
import com.unifinanzas.mobile.data.remote.CognitoOAuthApi
import com.unifinanzas.mobile.util.ApiResult
import java.net.URLEncoder

class AuthRepository(
    private val cognitoOAuthApi: CognitoOAuthApi,
    private val tokenStore: TokenStore
) {

    /**
     * Builds the URL for Cognito's Hosted UI (its own login/sign-up web page)
     * plus the PKCE verifier that must be kept until the code comes back.
     * The app never sees a password — Cognito's own page collects it.
     */
    fun buildHostedUiLoginUrl(): Pair<String, String> {
        val verifier = PkceUtil.generateCodeVerifier()
        val challenge = PkceUtil.generateCodeChallenge(verifier)

        val url = "${ApiConfig.COGNITO_DOMAIN}/login" +
            "?client_id=${ApiConfig.COGNITO_CLIENT_ID}" +
            "&response_type=code" +
            "&scope=${URLEncoder.encode(ApiConfig.OAUTH_SCOPES, "UTF-8")}" +
            "&redirect_uri=${URLEncoder.encode(ApiConfig.REDIRECT_URI, "UTF-8")}" +
            "&code_challenge=$challenge" +
            "&code_challenge_method=S256"

        return url to verifier
    }

    /** Called once the Hosted UI redirects back into the app with an authorization code. */
    suspend fun handleAuthorizationCode(code: String, codeVerifier: String): ApiResult<Unit> {
        return try {
            val response = cognitoOAuthApi.exchangeCodeForToken(
                clientId = ApiConfig.COGNITO_CLIENT_ID,
                code = code,
                redirectUri = ApiConfig.REDIRECT_URI,
                codeVerifier = codeVerifier
            )

            if (response.isSuccessful) {
                val accessToken = response.body()?.access_token
                if (accessToken != null) {
                    tokenStore.saveAccessToken(accessToken)
                    ApiResult.Success(Unit)
                } else {
                    ApiResult.Error("No se recibió un token válido de Cognito.")
                }
            } else {
                ApiResult.Error("No se pudo completar el inicio de sesión (${response.code()}).")
            }
        } catch (e: Exception) {
            ApiResult.Error("No se pudo conectar. Revisa tu conexión a internet.")
        }
    }

    suspend fun logout() {
        tokenStore.clear()
    }

    suspend fun isLoggedIn(): Boolean = tokenStore.getAccessTokenOnce() != null
}
