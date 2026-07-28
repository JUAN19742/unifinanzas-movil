package com.unifinanzas.mobile.data.remote

import com.unifinanzas.mobile.data.auth.TokenStore
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ApiConfig {

    /**
     * 10.0.2.2 is the Android EMULATOR's alias for your computer's own
     * localhost — this is why it points at nginx's port directly, no real
     * network involved. Testing on a PHYSICAL phone instead? Replace this
     * with your computer's LAN IP (e.g. "http://192.168.1.50:8080/") and
     * add that IP to res/xml/network_security_config.xml too.
     */
    const val BACKEND_BASE_URL = "http://10.0.2.2:8080/"

    const val COGNITO_CLIENT_ID = "66g838ibtulo85t3fu4bhr4d30"

    /** The Hosted UI domain — where the login/sign-up web page and the OAuth2 token endpoint live. */
    const val COGNITO_DOMAIN = "https://us-east-1mkpxicrwd.auth.us-east-1.amazoncognito.com"

    /**
     * Must be registered in Cognito → App client → "Allowed callback URLs".
     * Also declared as an intent-filter on MainActivity in AndroidManifest.xml
     * so Android routes this scheme back into the app.
     */
    const val REDIRECT_URI = "unifinanzas://callback"

    const val OAUTH_SCOPES = "openid email"

    fun createBackendRetrofit(tokenStore: TokenStore): Retrofit {
        val client = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(tokenStore))
            .addInterceptor(loggingInterceptor())
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(BACKEND_BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    /** For the Hosted UI's OAuth2 token endpoint (code exchange). */
    fun createCognitoOAuthRetrofit(): Retrofit {
        val client = OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor())
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl("$COGNITO_DOMAIN/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    private fun loggingInterceptor() = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }
}
