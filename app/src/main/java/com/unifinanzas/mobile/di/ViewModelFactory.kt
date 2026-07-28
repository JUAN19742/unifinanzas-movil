package com.unifinanzas.mobile.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

/** Small generic factory so screens can create ViewModels that need repositories from AppContainer. */
class GenericViewModelFactory<T : ViewModel>(private val creator: () -> T) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <VM : ViewModel> create(modelClass: Class<VM>): VM = creator() as VM
}
