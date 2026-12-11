package com.example.fourthwall

import android.app.Application
import com.example.fourthwall.data.remote.ApiConfig

class FourthWallApp : Application() {
    override fun onCreate() {
        super.onCreate()
        ApiConfig.init(this)
    }
}