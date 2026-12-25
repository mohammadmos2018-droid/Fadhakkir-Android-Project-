package com.fadhakkir.app

import android.app.Application
import com.fadhakkir.app.alarm.NotificationChannels

class FadhakkirApp : Application() {
    override fun onCreate() {
        super.onCreate()
        NotificationChannels.createAll(this)
    }
}
