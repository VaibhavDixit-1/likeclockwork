package com.likeclockwork.app

import android.app.Application
import com.likeclockwork.shared.initKmpAndroid

class App : Application() {

    companion object {

        lateinit var instance: App
            private set
    }

    override fun onCreate() {
        instance = this
        super.onCreate()
        initKmpAndroid(
            application = this,
            build = BuildConfig.VERSION_CODE,
            version = BuildConfig.VERSION_NAME,
        )
    }
}
