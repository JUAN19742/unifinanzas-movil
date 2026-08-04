package com.unifinanzas.mobile

import android.app.Application
import com.unifinanzas.mobile.di.AppContainer

class UniFinanzasApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
