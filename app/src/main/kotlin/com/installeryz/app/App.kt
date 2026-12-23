package com.installeryz.app

import android.app.Application
import com.installeryz.app.di.AppDIModule
import org.koin.android.ext.android.inject
import org.koin.android.ext.android.koinApplication
import org.koin.core.context.startKoin

class App : Application() {

    override fun onCreate() {
        super.onCreate()
        startKoin {
            modules(listOf(AppDIModule))
        }
    }

    val koin by inject()
}
