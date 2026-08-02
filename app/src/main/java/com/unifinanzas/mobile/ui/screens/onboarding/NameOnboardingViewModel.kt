package com.unifinanzas.mobile.ui.screens.onboarding

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.unifinanzas.mobile.data.auth.TokenStore
import kotlinx.coroutines.launch

class NameOnboardingViewModel(private val tokenStore: TokenStore) : ViewModel() {

    var name by mutableStateOf("")
        private set
    var isSaving by mutableStateOf(false)
        private set

    fun onNameChange(value: String) {
        name = value
    }

    fun saveName(onDone: () -> Unit) {
        if (name.isBlank()) return
        viewModelScope.launch {
            isSaving = true
            tokenStore.saveDisplayName(name.trim())
            isSaving = false
            onDone()
        }
    }
}
