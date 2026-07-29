package com.unifinanzas.mobile.ui.screens.login

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.unifinanzas.mobile.data.auth.AuthRepository
import com.unifinanzas.mobile.util.ApiResult
import kotlinx.coroutines.launch

class LoginViewModel(private val authRepository: AuthRepository) : ViewModel() {

    var isLoading by mutableStateOf(false)
        private set
    var errorMessage by mutableStateOf<String?>(null)
        private set

    /** Kept in memory only for the short trip out to the browser and back — never persisted. */
    private var pendingCodeVerifier: String? = null

    /** Returns the Cognito Hosted UI URL to open in a Custom Tab. */
    fun startLogin(): String {
        errorMessage = null
        val (url, verifier) = authRepository.buildHostedUiLoginUrl()
        pendingCodeVerifier = verifier
        return url
    }

    /** Called once Cognito redirects back into the app with an authorization code. */
    fun completeLogin(code: String, onSuccess: () -> Unit) {
        val verifier = pendingCodeVerifier
        if (verifier == null) {
            errorMessage = "La sesión de inicio de sesión expiró. Intenta de nuevo."
            return
        }
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            when (val result = authRepository.handleAuthorizationCode(code, verifier)) {
                is ApiResult.Success -> {
                    pendingCodeVerifier = null
                    onSuccess()
                }
                is ApiResult.Error -> errorMessage = result.message
            }
            isLoading = false
        }
    }
}
