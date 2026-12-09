package com.example.pocketscan

import android.app.Application

class PocketScanApp : Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}