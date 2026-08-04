package com.unifinanzas.mobile.di

import android.content.Context
import com.unifinanzas.mobile.data.auth.AuthRepository
import com.unifinanzas.mobile.data.auth.TokenStore
import com.unifinanzas.mobile.data.remote.ApiConfig
import com.unifinanzas.mobile.data.remote.CognitoOAuthApi
import com.unifinanzas.mobile.data.remote.FinanceApi
import com.unifinanzas.mobile.data.remote.UsersApi
import com.unifinanzas.mobile.data.repository.GoalRepository
import com.unifinanzas.mobile.data.repository.TransactionRepository
import com.unifinanzas.mobile.data.repository.UserRepository

/** Simple, manual dependency wiring — no DI framework, easy to follow end to end. */
class AppContainer(context: Context) {
    val tokenStore = TokenStore(context.applicationContext)

    private val cognitoOAuthApi: CognitoOAuthApi = ApiConfig.createCognitoOAuthRetrofit().create(CognitoOAuthApi::class.java)
    private val backendRetrofit = ApiConfig.createBackendRetrofit(tokenStore)
    private val usersApi: UsersApi = backendRetrofit.create(UsersApi::class.java)
    private val financeApi: FinanceApi = backendRetrofit.create(FinanceApi::class.java)

    val authRepository = AuthRepository(cognitoOAuthApi, tokenStore)
    val userRepository = UserRepository(usersApi)
    val transactionRepository = TransactionRepository(financeApi)
    val goalRepository = GoalRepository(financeApi)
}
