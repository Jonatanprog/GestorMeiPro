package com.gestormei.pro

import android.app.Application
import com.google.firebase.FirebaseApp

class GestorMeiApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(this)
    }
}