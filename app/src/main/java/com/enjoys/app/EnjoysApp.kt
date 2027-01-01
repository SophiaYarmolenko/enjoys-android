package com.enjoys.app

import android.app.Application
import com.enjoys.app.data.auth.AuthManager

class EnjoysApp : Application() {
    override fun onCreate() {
        super.onCreate()
        AuthManager.init(this)
    }
}
