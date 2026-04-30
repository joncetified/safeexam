package com.example.elearning

import android.app.Application
import com.example.elearning.data.PortalRepositoryProvider

class ElearningApp : Application() {
    override fun onCreate() {
        super.onCreate()
        PortalRepositoryProvider.initialize(this)
    }
}
