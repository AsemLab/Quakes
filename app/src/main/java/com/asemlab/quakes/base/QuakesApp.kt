package com.asemlab.quakes.base

import android.app.Application
import com.asemlab.quakes.utils.RemoteConfigUtils
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class QuakesApp : Application() {

    override fun onCreate() {
        super.onCreate()
        RemoteConfigUtils.initialize()
    }
}